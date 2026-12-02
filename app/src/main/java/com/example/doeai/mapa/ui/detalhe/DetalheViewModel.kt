package com.example.doeai.mapa.ui.detalhe

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.doeai.mapa.data.repository.MapaRepository
import com.example.doeai.mapa.domain.CalculadoraDeRota
import com.example.doeai.mapa.domain.Doacao
import com.example.doeai.mapa.domain.Funcionamento
import com.example.doeai.mapa.domain.Localizacao
import com.example.doeai.mapa.domain.PontoColeta
import com.example.doeai.mapa.domain.Rota
import com.example.doeai.mapa.domain.StatusHorario
import com.example.doeai.mapa.ui.mapa.PontoNoMapa
import com.example.doeai.mapa.ui.mapa.prepararPontosNoMapa
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException

data class DetalheUiState(
    val carregando: Boolean = true,
    val ponto: PontoColeta? = null,
    val naoEncontrado: Boolean = false,
    val rota: Rota? = null,
    val horario: StatusHorario? = null,
    val pontosNoMapa: List<PontoNoMapa> = emptyList(),
    val mapaVisivel: Boolean = true,
    val doacoesRegistradas: Int = 0,
    val dialogoDoacaoAberto: Boolean = false,
    val salvandoDoacao: Boolean = false,
    val confirmandoExclusao: Boolean = false,
    val excluido: Boolean = false,           // a tela observa e volta para o mapa
    val mensagem: String? = null,
)

class DetalheViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositorio: MapaRepository,
) : ViewModel() {

    /** O id chega pela rota de navegação "detalhe/{pontoId}". */
    private val pontoId: Long = checkNotNull(savedStateHandle["pontoId"])

    private val _uiState = MutableStateFlow(DetalheUiState())
    val uiState: StateFlow<DetalheUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            // A mesma localização usada na tela de mapa (última busca ou padrão).
            val origem = (repositorio.ultimaLocalizacao() ?: Localizacao.PADRAO).coordenada

            combine(
                repositorio.observarPontos(),
                repositorio.observarQuantidadeDeDoacoes(pontoId),
            ) { pontos, quantidade -> pontos to quantidade }
                .collect { (pontos, quantidade) ->
                    val ponto = pontos.firstOrNull { it.id == pontoId }
                    _uiState.update {
                        it.copy(
                            carregando = false,
                            ponto = ponto,
                            naoEncontrado = ponto == null && !it.excluido,
                            rota = ponto?.let { p -> CalculadoraDeRota.calcular(origem, p.coordenada) },
                            horario = ponto?.let { p -> Funcionamento.status(p.horario) },
                            pontosNoMapa = prepararPontosNoMapa(pontos, origem, incluirSempre = pontoId),
                            doacoesRegistradas = quantidade,
                        )
                    }
                }
        }
    }

    fun alternarMapa() {
        _uiState.update { it.copy(mapaVisivel = !it.mapaVisivel) }
    }

    fun abrirDialogoDoacao() {
        _uiState.update { it.copy(dialogoDoacaoAberto = true) }
    }

    fun fecharDialogoDoacao() {
        _uiState.update { it.copy(dialogoDoacaoAberto = false) }
    }

    fun registrarDoacao(itens: Set<String>, observacao: String) {
        // Regra de negócio: precisa escolher ao menos um item que o ponto aceita.
        val aceitos = _uiState.value.ponto?.itensAceitos.orEmpty()
        val validos = itens.filter { it in aceitos }
        if (validos.isEmpty()) {
            _uiState.update { it.copy(mensagem = "Escolha pelo menos um item para doar.") }
            return
        }
        if (_uiState.value.salvandoDoacao) return

        viewModelScope.launch {
            _uiState.update { it.copy(salvandoDoacao = true) }
            try {
                repositorio.registrarDoacao(Doacao(pontoId, validos, observacao))
                _uiState.update {
                    it.copy(
                        dialogoDoacaoAberto = false,
                        mensagem = "Doação registrada! Leve os itens até ${it.ponto?.nome}.",
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(mensagem = "Não foi possível salvar a doação. Tente de novo.") }
            } finally {
                _uiState.update { it.copy(salvandoDoacao = false) }
            }
        }
    }

    fun pedirExclusao() {
        _uiState.update { it.copy(confirmandoExclusao = true) }
    }

    fun cancelarExclusao() {
        _uiState.update { it.copy(confirmandoExclusao = false) }
    }

    fun excluirPonto() {
        // Regra: só pontos cadastrados pelo usuário podem ser excluídos.
        if (_uiState.value.ponto?.criadoPeloUsuario != true) return
        viewModelScope.launch {
            try {
                repositorio.excluirPonto(pontoId)
                _uiState.update { it.copy(confirmandoExclusao = false, excluido = true) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(confirmandoExclusao = false, mensagem = "Não foi possível excluir o ponto.") }
            }
        }
    }

    fun mostrarMensagem(texto: String) {
        _uiState.update { it.copy(mensagem = texto) }
    }

    fun mensagemExibida() {
        _uiState.update { it.copy(mensagem = null) }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                DetalheViewModel(createSavedStateHandle(), MapaRepository.criar(app))
            }
        }
    }
}
