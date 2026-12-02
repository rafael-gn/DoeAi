package com.example.doeai.mapa.ui.mapa

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.doeai.mapa.data.repository.MapaRepository
import com.example.doeai.mapa.domain.CalculadoraDeRota
import com.example.doeai.mapa.domain.Coordenada
import com.example.doeai.mapa.domain.Limites
import com.example.doeai.mapa.domain.Localizacao
import com.example.doeai.mapa.domain.PontoColeta
import com.example.doeai.mapa.domain.ResultadoBusca
import com.example.doeai.mapa.domain.Rota
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Um ponto de coleta já preparado para ser desenhado na tela. */
data class PontoNoMapa(
    val ponto: PontoColeta,
    val numero: Int,            // 1 = mais próximo
    val rota: Rota,
    val lesteMetros: Double,    // posição relativa ao usuário
    val norteMetros: Double,
)

/**
 * Calcula distância, número e posição de cada ponto em relação ao usuário.
 * Usada pela tela de mapa e pelo mini mapa da tela de detalhe.
 * @param cidade limites da cidade buscada: entram TODOS os pontos dentro dela.
 *        Se for null (cidade desconhecida), entram os pontos até [MapaViewModel.RAIO_BUSCA_KM].
 * @param incluirSempre id de um ponto que deve aparecer mesmo fora da cidade
 */
fun prepararPontosNoMapa(
    pontos: List<PontoColeta>,
    origem: Coordenada,
    cidade: Limites? = null,
    incluirSempre: Long? = null,
    maxPontos: Int = 9,
): List<PontoNoMapa> =
    pontos
        .map { it to CalculadoraDeRota.calcular(origem, it.coordenada) }
        .filter { (ponto, rota) ->
            val naCidade = if (cidade != null) cidade.contem(ponto.coordenada)
                           else rota.distanciaKm <= MapaViewModel.RAIO_BUSCA_KM
            naCidade || ponto.id == incluirSempre
        }
        .sortedBy { (_, rota) -> rota.distanciaKm }
        .take(maxPontos)
        .mapIndexed { indice, (ponto, rota) ->
            val (leste, norte) = CalculadoraDeRota.deslocamentoEmMetros(origem, ponto.coordenada)
            PontoNoMapa(ponto, indice + 1, rota, leste, norte)
        }

/** Tudo o que a tela precisa para se desenhar. A tela não guarda estado próprio. */
data class MapaUiState(
    val textoBusca: String = "",
    val localizacao: Localizacao = Localizacao.PADRAO,
    val pontos: List<PontoNoMapa> = emptyList(),
    val pontoSelecionadoId: Long? = null,
    val carregando: Boolean = false,
    val mensagem: String? = null,
) {
    /** Se o usuário não tocou em nenhum pino, mostramos o mais próximo. */
    val pontoSelecionado: PontoNoMapa?
        get() = pontos.firstOrNull { it.ponto.id == pontoSelecionadoId } ?: pontos.firstOrNull()
}

class MapaViewModel(private val repositorio: MapaRepository) : ViewModel() {

    // A mesma localização do Início: se o usuário digitou o CEP lá, o mapa já abre nele
    private val localizacao = repositorio.observarLocalizacaoDoUsuario()

    private val _uiState = MutableStateFlow(MapaUiState())
    val uiState: StateFlow<MapaUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repositorio.popularPontosIniciais()
            // Em segundo plano: corrige a posição dos pontos com a localização real da rua.
            repositorio.confirmarCoordenadas()
        }
        // Sempre que mudar a lista do banco OU a localização, recalcula os pontos.
        viewModelScope.launch {
            combine(repositorio.observarPontos(), localizacao) { pontos, local ->
                local to prepararPontos(pontos, local)
            }.collect { (local, pontosNoMapa) ->
                _uiState.update { it.copy(localizacao = local, pontos = pontosNoMapa) }
            }
        }
    }

    fun aoMudarTexto(texto: String) {
        _uiState.update { it.copy(textoBusca = texto) }
    }

    fun buscar() {
        val texto = _uiState.value.textoBusca
        // Validação de entrada antes de gastar uma chamada de rede.
        if (texto.isBlank()) {
            _uiState.update { it.copy(mensagem = "Digite um CEP, bairro, cidade ou endereço para buscar.") }
            return
        }
        if (_uiState.value.carregando) return

        viewModelScope.launch {
            _uiState.update { it.copy(carregando = true) }
            when (val resultado = repositorio.buscarLocalizacao(texto)) {
                is ResultadoBusca.Sucesso -> {
                    // O repositório já salvou no Room: o Flow da localização avisa todas as telas
                    _uiState.update {
                        it.copy(
                            pontoSelecionadoId = null,
                            mensagem = if (resultado.vindoDoCache) "Sem internet: usando a última busca salva." else null,
                        )
                    }
                }
                ResultadoBusca.NaoEncontrado ->
                    _uiState.update { it.copy(mensagem = "Local não encontrado. Tente um CEP (01310-100), um bairro (Vila Mariana), uma cidade (Campinas) ou rua com número.") }
                is ResultadoBusca.Falha ->
                    _uiState.update { it.copy(mensagem = resultado.mensagem) }
            }
            _uiState.update { it.copy(carregando = false) }
        }
    }

    fun selecionarPonto(id: Long) {
        _uiState.update { it.copy(pontoSelecionadoId = id) }
    }

    fun mostrarMensagem(texto: String) {
        _uiState.update { it.copy(mensagem = texto) }
    }

    /** A tela chama isto depois de exibir a mensagem, para ela não aparecer de novo. */
    fun mensagemExibida() {
        _uiState.update { it.copy(mensagem = null) }
    }

    // Mapa principal: todos os pontos da cidade buscada (até 50, do mais perto ao mais longe)
    private fun prepararPontos(pontos: List<PontoColeta>, local: Localizacao): List<PontoNoMapa> =
        prepararPontosNoMapa(pontos, local.coordenada, cidade = local.cidade, maxPontos = MAX_PONTOS_CIDADE)

    companion object {
        /** Raio usado só quando não deu para descobrir os limites da cidade (ex.: sem internet). */
        const val RAIO_BUSCA_KM = 20.0
        const val MAX_PONTOS_CIDADE = 50

        /** Ensina o Android a criar este ViewModel, que depende de um repositório. */
        val Factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                MapaViewModel(MapaRepository.criar(app))
            }
        }
    }
}
