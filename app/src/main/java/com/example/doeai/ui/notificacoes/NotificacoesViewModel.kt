package com.example.doeai.ui.notificacoes

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.doeai.data.AppDatabase
import com.example.doeai.data.Doacao
import com.example.doeai.data.PerfilRepository
import com.example.doeai.data.StatusDoacao
import com.example.doeai.mapa.data.repository.MapaRepository
import com.example.doeai.nuvem.Conta
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** Uma notificação = uma doação feita para um ponto de coleta do instituto logado. */
data class Notificacao(
    val doacao: Doacao,
    val pontoNome: String
) {
    val pendente: Boolean get() = doacao.status == StatusDoacao.AGUARDANDO
}

/**
 * Doações AGUARDANDO confirmação nos pontos que o instituto logado valida (ponto.institutoUid == meu uid).
 * Depois de confirmada, a doação sai das notificações (e aparece "Confirmado" no Perfil de quem doou).
 * A mais nova vem primeiro.
 * Usada pela tela de notificações e pelo número em cima do sino, no Início.
 */
fun notificacoesDoInstituto(perfil: PerfilRepository, mapa: MapaRepository): Flow<List<Notificacao>> =
    combine(perfil.todasDoacoes, mapa.observarPontos()) { doacoes, pontos ->
        val uid = Conta.uidAtual
        if (uid == null) {
            emptyList()
        } else {
            // Pontos deste instituto, por id: id -> ponto
            val meusPontos = pontos.filter { it.institutoUid == uid }.associateBy { it.id }
            doacoes
                .filter { it.pontoId in meusPontos && it.status == StatusDoacao.AGUARDANDO }
                .map { Notificacao(it, meusPontos.getValue(it.pontoId).nome) }
                .sortedByDescending { it.doacao.criadoEm }
        }
    }

/** ViewModel da tela de notificações (só para contas de instituto, com CNPJ). */
class NotificacoesViewModel(application: Application) : AndroidViewModel(application) {

    private val perfil = PerfilRepository(AppDatabase.getDatabase(application))
    private val mapa = MapaRepository.criar(application)

    val notificacoes: Flow<List<Notificacao>> = notificacoesDoInstituto(perfil, mapa)

    // Mensagem embaixo da tela (snackbar): sucesso ou o motivo do erro
    var mensagem by mutableStateOf<String?>(null)
        private set

    /** O instituto recebeu a doação: o status vira "Confirmado" (no Room e no Firestore). */
    fun confirmar(doacaoId: String) {
        viewModelScope.launch {
            val erro = perfil.confirmarDoacao(doacaoId)
            mensagem = erro ?: "Doação confirmada! Quem doou já vê \"Confirmado\" no perfil."
        }
    }

    fun mensagemExibida() {
        mensagem = null
    }
}
