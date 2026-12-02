package com.example.doeai.explorar.explorar

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.doeai.explorar.dados.BancoDeDados
import com.example.doeai.explorar.dados.Organizacao
import com.example.doeai.explorar.dados.organizacoesIniciais
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// Filtros que aparecem nos chips da tela Explorar.
val filtros = listOf("Todos", "Alimentos", "Roupas", "Móveis")

// VIEWMODEL da tela Explorar: guarda o estado e a lógica, separados da tela (MVVM).
// Ele sobrevive quando o celular gira, então a busca digitada não se perde.
class ExplorarViewModel(aplicacao: Application) : AndroidViewModel(aplicacao) {

    private val dao = BancoDeDados.pegar(aplicacao).organizacaoDao()

    // Estado que a TELA muda
    private val _busca = MutableStateFlow("")
    val busca: StateFlow<String> = _busca.asStateFlow()

    private val _filtro = MutableStateFlow("Todos")
    val filtro: StateFlow<String> = _filtro.asStateFlow()

    // Lista já filtrada: junta (combine) as organizações do banco com a busca e o filtro.
    // Sempre que um dos três mudar, a lista é recalculada.
    val encontradas: StateFlow<List<Organizacao>> =
        combine(dao.listarTodas(), _busca, _filtro) { organizacoes, busca, filtro ->
            organizacoes.filter { org ->
                val texto = "${org.nome} ${org.causa} ${org.aceita}"
                val passaBusca = texto.contains(busca.trim(), ignoreCase = true)
                val passaFiltro = filtro == "Todos" || filtro in org.listaAceita()
                passaBusca && passaFiltro
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        // Na primeira vez que o app abre, o banco está vazio: gravamos as organizações.
        viewModelScope.launch {
            if (dao.contar() == 0) {
                dao.inserirTodas(organizacoesIniciais)
            }
        }
    }

    fun mudarBusca(texto: String) {
        _busca.value = texto
    }

    fun mudarFiltro(novoFiltro: String) {
        _filtro.value = novoFiltro
    }
}
