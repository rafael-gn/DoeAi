package com.example.doeai.data

import com.example.doeai.nuvem.Colecoes
import com.example.doeai.nuvem.Conta
import com.example.doeai.nuvem.paraFirestore
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

/**
 * Repositório: é por aqui que os ViewModels pegam e salvam os dados.
 *
 * LER  -> sempre do Room (rápido e funciona sem internet).
 *         O Sincronizador mantém o Room igual ao Firestore.
 * SALVAR -> grava no Room (a tela muda na hora) e manda para o Firestore.
 *         Sem internet, o próprio Firestore guarda numa fila e envia quando a conexão voltar.
 */
class PerfilRepository(banco: AppDatabase) {

    private val usuarioDao = banco.usuarioDao()
    private val doacaoDao = banco.doacaoDao()
    private val favoritoDao = banco.favoritoDao()
    private val nuvem get() = FirebaseFirestore.getInstance()

    // uid = identificador da conta logada (vem do Firebase Authentication)
    private val uid: String get() = Conta.uidAtual ?: ""

    val usuario: Flow<Usuario?> get() = if (uid.isEmpty()) flowOf(null) else usuarioDao.observar(uid)
    val doacoes: Flow<List<Doacao>> get() = doacaoDao.doUsuario(uid)      // só as minhas (Perfil)
    val disponiveis: Flow<List<Doacao>> = doacaoDao.disponiveis()           // de todo mundo (Início)
    val favoritas: Flow<List<Doacao>> = doacaoDao.favoritas()
    val favoritosIds: Flow<List<String>> = favoritoDao.ids()
    val todasDoacoes: Flow<List<Doacao>> = doacaoDao.todas()              // notificações do instituto

    suspend fun atualizarUsuario(usuario: Usuario) {
        val comUid = usuario.copy(uid = uid)
        usuarioDao.salvar(comUid)
        nuvem.collection(Colecoes.USUARIOS).document(uid).set(comUid.paraFirestore())
    }

    // Chamado pela tela "Nova doação" ao tocar em Continuar
    suspend fun adicionarDoacoes(doacoes: List<Doacao>) {
        val colecao = nuvem.collection(Colecoes.DOACOES)
        // document() sem nome: o Firestore gera um id único para cada doação
        val comId = doacoes.map { it.copy(id = colecao.document().id, doadorUid = uid) }
        doacaoDao.salvarTodas(comId)
        comId.forEach { colecao.document(it.id).set(it.paraFirestore()) }
    }

    /**
     * O instituto confirmou que recebeu a doação: "Aguardando" -> "Confirmado".
     * O doador vê a mudança no Perfil dele (o Sincronizador traz a alteração da nuvem).
     * As regras do Firestore só deixam fazer isso o instituto dono do ponto da doação.
     */
    suspend fun confirmarDoacao(doacaoId: String) {
        doacaoDao.atualizarStatus(doacaoId, StatusDoacao.CONFIRMADO)
        nuvem.collection(Colecoes.DOACOES).document(doacaoId).update("status", StatusDoacao.CONFIRMADO)
    }

    // Coração do Início e da aba Favoritos: marca ou desmarca (cada conta tem os seus)
    suspend fun alternarFavorito(doacaoId: String, jaEraFavorito: Boolean) {
        val doc = nuvem.collection(Colecoes.USUARIOS).document(uid)
            .collection(Colecoes.FAVORITOS).document(doacaoId)
        if (jaEraFavorito) {
            favoritoDao.remover(doacaoId)
            doc.delete()
        } else {
            favoritoDao.salvar(Favorito(doacaoId))
            doc.set(mapOf("criadoEm" to System.currentTimeMillis()))
        }
    }
}
