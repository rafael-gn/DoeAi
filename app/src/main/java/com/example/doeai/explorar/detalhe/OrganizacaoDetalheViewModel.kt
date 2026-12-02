package com.example.doeai.explorar.detalhe

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.example.doeai.explorar.dados.BancoDeDados
import com.example.doeai.explorar.dados.Organizacao
import com.example.doeai.explorar.dados.organizacoesIniciais
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** O que a tela de detalhes mostra: carregando, a organização, ou "não encontrada". */
sealed interface EstadoDetalhe {
    data object Carregando : EstadoDetalhe
    data class Pronto(val organizacao: Organizacao) : EstadoDetalhe
    data object NaoEncontrada : EstadoDetalhe
}

/**
 * ViewModel dos detalhes de uma organização.
 * O id vem da rota "organizacao/{id}" pelo SavedStateHandle.
 */
class OrganizacaoDetalheViewModel(
    aplicacao: Application,
    estadoSalvo: SavedStateHandle
) : AndroidViewModel(aplicacao) {

    private val dao = BancoDeDados.pegar(aplicacao).organizacaoDao()
    private val id: Int = estadoSalvo["id"] ?: -1

    private val _estado = MutableStateFlow<EstadoDetalhe>(EstadoDetalhe.Carregando)
    val estado: StateFlow<EstadoDetalhe> = _estado.asStateFlow()

    init {
        viewModelScope.launch {
            // Garante as organizações de exemplo no banco (caso a tela seja aberta antes do Explorar)
            if (dao.contar() == 0) dao.inserirTodas(organizacoesIniciais)
            val organizacao = dao.buscarPorId(id)
            _estado.value = if (organizacao != null) EstadoDetalhe.Pronto(organizacao) else EstadoDetalhe.NaoEncontrada
        }
    }
}
