package com.example.doeai.nuvem

import android.content.Context
import com.example.doeai.data.AppDatabase
import com.example.doeai.explorar.dados.BancoDeDados
import com.example.doeai.mapa.data.local.DoeAiDatabase
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.QuerySnapshot
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * SINCRONIZADOR: mantém o Room (banco do celular) igual ao Firestore (banco na nuvem).
 *
 * Como funciona:
 * 1. Para cada coleção, registramos um "ouvinte" (addSnapshotListener) no Firestore.
 * 2. Sempre que alguém muda algo na nuvem — inclusive outro usuário, em outro celular —
 *    o Firestore chama o ouvinte com a lista nova.
 * 3. O ouvinte grava a lista no Room. Como as telas observam o Room por Flow,
 *    elas se atualizam sozinhas.
 * Sem internet, as telas continuam mostrando a última cópia salva no Room.
 */
object Sincronizador {

    // limitedParallelism(1): as gravações rodam UMA de cada vez, na ordem em que chegaram
    // (assim uma lista antiga nunca sobrescreve uma mais nova).
    @OptIn(ExperimentalCoroutinesApi::class)
    private val escopo = CoroutineScope(SupervisorJob() + Dispatchers.IO.limitedParallelism(1))

    private val ouvintes = mutableListOf<ListenerRegistration>()
    private var uidSincronizado: String? = null

    /** Começa a sincronizar. Chamado ao abrir o app logado e logo depois do login. */
    fun iniciar(contexto: Context, uid: String) {
        if (uidSincronizado == uid) return // já está sincronizando esta conta
        parar()
        uidSincronizado = uid

        val nuvem = FirebaseFirestore.getInstance()
        val app = AppDatabase.getDatabase(contexto)
        val explorar = BancoDeDados.pegar(contexto)
        val mapa = DoeAiDatabase.obter(contexto)

        // Primeira vez com um projeto Firebase novo: envia os dados iniciais
        escopo.launch { DadosIniciais.enviarSeNecessario(nuvem) }

        // Perfil do usuário logado
        ouvintes.add(nuvem.collection(Colecoes.USUARIOS).document(uid).addSnapshotListener { doc, _ ->
            if (doc != null && doc.exists()) {
                val usuario = doc.paraUsuario()
                escopo.launch { app.usuarioDao().salvar(usuario) }
            }
        })

        // Favoritos do usuário logado (cada pessoa tem os seus)
        ouvintes.add(nuvem.collection(Colecoes.USUARIOS).document(uid).collection(Colecoes.FAVORITOS)
            .addSnapshotListener { lista, _ ->
                if (lista != null && !vazioDoCache(lista)) {
                    val ids = lista.documents.map { it.id }
                    escopo.launch { app.favoritoDao().substituirTodos(ids) }
                }
            })

        // Doações de todos os usuários
        ouvintes.add(nuvem.collection(Colecoes.DOACOES).addSnapshotListener { lista, _ ->
            if (lista != null && !vazioDoCache(lista)) {
                // Ignora as doações de exemplo de versões antigas (doador "exemplo")
                val doacoes = lista.documents.map { it.paraDoacao() }.filter { it.doadorUid != "exemplo" }
                escopo.launch { app.doacaoDao().substituirTodas(doacoes) }
            }
        })

        // Organizações do Explorar
        ouvintes.add(nuvem.collection(Colecoes.ORGANIZACOES).addSnapshotListener { lista, _ ->
            if (lista != null && !vazioDoCache(lista)) {
                val organizacoes = lista.documents.map { it.paraOrganizacao() }
                escopo.launch {
                    explorar.organizacaoDao().inserirTodas(organizacoes)
                    explorar.organizacaoDao().removerForaDe(organizacoes.map { it.id })
                }
            }
        })

        // Pontos de coleta do Mapa
        ouvintes.add(nuvem.collection(Colecoes.PONTOS).addSnapshotListener { lista, _ ->
            if (lista != null && !vazioDoCache(lista)) {
                val pontos = lista.documents.map { it.paraPonto(uid) }
                escopo.launch {
                    mapa.pontoColetaDao().salvarTodos(pontos)
                    mapa.pontoColetaDao().removerForaDe(pontos.map { it.id })
                }
            }
        })

        // Doações registradas nos pontos do Mapa
        ouvintes.add(nuvem.collection(Colecoes.DOACOES_PONTOS).addSnapshotListener { lista, _ ->
            if (lista != null && !vazioDoCache(lista)) {
                val registros = lista.documents.map { it.paraRegistroDoPonto() }
                escopo.launch {
                    mapa.doacaoDao().salvarTodas(registros)
                    mapa.doacaoDao().removerForaDe(registros.map { it.id })
                }
            }
        })
    }

    /** Para de ouvir a nuvem (ao sair da conta). */
    fun parar() {
        ouvintes.forEach { it.remove() }
        ouvintes.clear()
        uidSincronizado = null
    }

    /** Ao sair da conta: apaga do celular os dados pessoais (perfil e favoritos). */
    fun limparDadosDaConta(contexto: Context) {
        val app = AppDatabase.getDatabase(contexto)
        escopo.launch {
            app.usuarioDao().limpar()
            app.favoritoDao().limpar()
        }
    }

    // Uma lista vazia que veio só do cache (sem confirmar com o servidor) pode ser "ainda não carregou".
    // Nesse caso não apagamos o que já está no Room.
    private fun vazioDoCache(lista: QuerySnapshot) = lista.isEmpty && lista.metadata.isFromCache
}
