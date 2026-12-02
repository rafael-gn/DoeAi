package com.example.doeai.nuvem

import com.example.doeai.explorar.dados.organizacoesIniciais
import com.example.doeai.mapa.data.repository.MapaRepository
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await

/**
 * DADOS INICIAIS DA NUVEM.
 * Na primeira vez que o app roda com um projeto Firebase novo, as coleções estão vazias.
 * Aqui enviamos as organizações e os pontos de coleta,
 * sempre com ids fixos: se dois celulares enviarem ao mesmo tempo, um só sobrescreve o outro.
 */
object DadosIniciais {

    suspend fun enviarSeNecessario(nuvem: FirebaseFirestore) {
        try {
            if (vazia(nuvem, Colecoes.ORGANIZACOES)) {
                val lote = nuvem.batch()
                organizacoesIniciais.forEach { org ->
                    lote.set(nuvem.collection(Colecoes.ORGANIZACOES).document(org.id.toString()), org.paraFirestore())
                }
                lote.commit().await()
            }
            if (vazia(nuvem, Colecoes.PONTOS)) {
                val lote = nuvem.batch()
                MapaRepository.pontosIniciais.forEach { ponto ->
                    lote.set(nuvem.collection(Colecoes.PONTOS).document(ponto.id.toString()), ponto.paraFirestore())
                }
                lote.commit().await()
            }
            // Versões antigas do app enviavam doações de exemplo (ids "exemplo-1", "exemplo-2"...).
            // Agora o Início mostra só doações de verdade, então apagamos as de exemplo da nuvem.
            val exemplos = nuvem.collection(Colecoes.DOACOES).whereEqualTo("doadorUid", "exemplo").get().await()
            exemplos.documents.forEach { it.reference.delete() }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // Sem internet ou sem permissão: tenta de novo na próxima vez que o app abrir
        }
    }

    // Pergunta ao SERVIDOR (não ao cache) se a coleção não tem nenhum documento
    private suspend fun vazia(nuvem: FirebaseFirestore, colecao: String): Boolean =
        nuvem.collection(colecao).limit(1).get(Source.SERVER).await().isEmpty
}
