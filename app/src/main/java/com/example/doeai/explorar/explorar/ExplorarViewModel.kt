package com.example.doeai.explorar.explorar

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.doeai.mapa.data.repository.MapaRepository
import com.example.doeai.mapa.domain.CalculadoraDeRota
import com.example.doeai.mapa.domain.Funcionamento
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import com.example.doeai.mapa.ui.formatarKm
import com.example.doeai.ui.mascaras.limitar

// Filtros que aparecem nos chips da tela Explorar.
val filtros = listOf("Todos", "Alimentos", "Roupas", "Móveis")

/**
 * O que cada card do Explorar mostra.
 * Vem de um ponto de coleta cadastrado no Mapa (botão "Novo ponto").
 */
data class ItemExplorar(
    val id: Long,              // id do ponto: abre a mesma tela de detalhe do Mapa
    val categoria: String,
    val nome: String,
    val endereco: String,
    val distancia: String,     // calculada a partir do CEP do usuário
    val horario: String,       // ex.: "Aberto agora, até 18h"
    val aberto: Boolean
)

// VIEWMODEL da tela Explorar: guarda o estado e a lógica, separados da tela (MVVM).
// Ele sobrevive quando o celular gira, então a busca digitada não se perde.
class ExplorarViewModel(aplicacao: Application) : AndroidViewModel(aplicacao) {

    // Os pontos de coleta ficam no repositório do Mapa (Room + Firestore):
    // é a mesma lista do Mapa e da Nova doação.
    private val mapa = MapaRepository.criar(aplicacao)

    // Estado que a TELA muda
    private val _busca = MutableStateFlow("")
    val busca: StateFlow<String> = _busca.asStateFlow()

    private val _filtro = MutableStateFlow("Todos")
    val filtro: StateFlow<String> = _filtro.asStateFlow()

    // Lista já filtrada: junta (combine) os pontos do banco, a busca, o filtro e o CEP do usuário.
    // Sempre que um dos quatro mudar, a lista é recalculada.
    val encontradas: StateFlow<List<ItemExplorar>> =
        combine(mapa.observarPontos(), _busca, _filtro, mapa.observarLocalizacaoDoUsuario()) { pontos, busca, filtro, local ->
            pontos
                .filter { ponto ->
                    val texto = "${ponto.nome} ${ponto.categoria} ${ponto.itensAceitos.joinToString(" ")}"
                    val passaBusca = texto.contains(busca.trim(), ignoreCase = true)
                    // "Alimentos" também encontra "Alimentos não perecíveis"
                    val passaFiltro = filtro == "Todos" ||
                        ponto.itensAceitos.any { it.contains(filtro, ignoreCase = true) }
                    passaBusca && passaFiltro
                }
                // Os cadastrados mais recentemente aparecem primeiro
                // (o id de um ponto novo é a hora do cadastro, então quanto maior, mais novo)
                .sortedByDescending { it.id }
                .map { ponto ->
                    val km = CalculadoraDeRota.distanciaKm(local.coordenada, ponto.coordenada)
                    val status = Funcionamento.status(ponto.horario)
                    ItemExplorar(
                        id = ponto.id,
                        categoria = ponto.categoria,
                        nome = ponto.nome,
                        endereco = ponto.endereco,
                        distancia = formatarKm(km),
                        horario = status.texto,
                        aberto = status.aberto
                    )
                }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        // Primeira vez no celular: garante os pontos iniciais na lista
        viewModelScope.launch { mapa.popularPontosIniciais() }
    }

    fun mudarBusca(texto: String) {
        _busca.value = limitar(texto, 50)
    }

    fun mudarFiltro(novoFiltro: String) {
        _filtro.value = novoFiltro
    }
}
