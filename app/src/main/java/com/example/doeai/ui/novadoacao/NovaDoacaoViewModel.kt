package com.example.doeai.ui.novadoacao

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.doeai.data.AppDatabase
import com.example.doeai.data.Doacao
import com.example.doeai.data.PerfilRepository
import com.example.doeai.mapa.data.repository.MapaRepository
import com.example.doeai.mapa.domain.PontoColeta
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import com.example.doeai.ui.mascaras.limitar
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Opções do campo "Material doado". */
val TIPOS_DE_MATERIAL = listOf(
    "Roupas",
    "Calçados",
    "Alimentos",
    "Brinquedos",
    "Livros e material escolar",
    "Móveis",
    "Eletrônicos",
    "Outros"
)

/** Um item que está sendo preenchido na tela (ainda não foi salvo no banco). */
data class ItemDoacao(
    val id: Int,
    val material: String = "",
    val descricao: String = "",
    val fotoUri: String? = null
) {
    // Material e descrição são obrigatórios. A foto é opcional.
    fun estaCompleto(): Boolean = material.isNotBlank() && descricao.isNotBlank()
}

/**
 * ViewModel da tela "Nova doação": guarda os itens e salva no banco.
 * AndroidViewModel recebe o Application, que usamos para abrir o banco Room.
 */
class NovaDoacaoViewModel(application: Application) : AndroidViewModel(application) {

    private val repositorio = PerfilRepository(AppDatabase.getDatabase(application))

    // Repositório do Mapa: de lá vem a lista de pontos de coleta cadastrados (os mesmos do Mapa)
    private val mapa = MapaRepository.criar(application)

    /** Pontos de coleta cadastrados, em ordem alfabética, para a lista "Ponto de coleta". */
    val pontos: StateFlow<List<PontoColeta>> = mapa.observarPontos()
        .map { lista -> lista.sortedBy { it.nome } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    // Começa com 1 item vazio. "private set": só o ViewModel altera; a tela só lê.
    var itens by mutableStateOf(listOf(ItemDoacao(id = 1)))
        private set

    // Só mostramos os erros depois que o usuário tenta continuar
    var mostrarErros by mutableStateOf(false)
        private set

    // Evita salvar duas vezes se a pessoa tocar duas vezes rápido no botão
    var salvando by mutableStateOf(false)
        private set

    // Ponto de coleta onde a pessoa vai entregar (null = ainda não escolheu)
    var pontoEscolhido by mutableStateOf<PontoColeta?>(null)
        private set

    private var proximoId = 2

    init {
        // Primeira vez no celular: garante que a lista já tenha os pontos iniciais
        viewModelScope.launch { mapa.popularPontosIniciais() }
    }

    fun escolherPonto(ponto: PontoColeta) {
        pontoEscolhido = ponto
    }

    fun adicionarItem() {
        itens = itens + ItemDoacao(id = proximoId)
        proximoId++
    }

    fun removerItem(id: Int) {
        itens = itens.filter { it.id != id }
    }

    fun alterarMaterial(id: Int, material: String) {
        atualizarItem(id) { item -> item.copy(material = material) }
    }

    fun alterarDescricao(id: Int, descricao: String) {
        // Até 60 letras: é o título que aparece nos cards
        atualizarItem(id) { item -> item.copy(descricao = limitar(descricao, 60)) }
    }

    fun alterarFoto(id: Int, fotoUri: String) {
        atualizarItem(id) { item -> item.copy(fotoUri = fotoUri) }
    }

    /** Confere os itens. Se estiver tudo certo, salva no banco e depois chama aoTerminar. */
    fun salvar(aoTerminar: () -> Unit) {
        mostrarErros = true
        val ponto = pontoEscolhido
        if (!itens.all { it.estaCompleto() } || ponto == null || salvando) return

        salvando = true
        val hoje = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()) // ex.: "2026-11-23"

        viewModelScope.launch {
            // Nome de quem está doando, para aparecer no card das outras pessoas
            val meuNome = repositorio.usuario.first()?.nome.orEmpty()
            val agora = System.currentTimeMillis()

            // Cada item da tela vira uma doação (o repositório gera o id e grava no Room e no Firestore)
            val doacoes = itens.mapIndexed { i, item ->
                Doacao(
                    titulo = item.descricao.trim(),
                    descricao = item.material,
                    instituicao = ponto.nome,       // ponto de coleta escolhido na lista
                    pontoId = ponto.id,             // o instituto deste ponto recebe a notificação
                    data = hoje,
                    status = "Aguardando",
                    categoria = categoriaDoMaterial(item.material),
                    pessoasImpactadas = 0,          // só conta depois de entregue
                    doadorNome = meuNome,
                    // "Rua França Pinto, 218 · Vila Mariana" -> "Vila Mariana"
                    localNome = MapaRepository.separarEndereco(ponto.endereco).second.ifBlank { ponto.endereco },
                    latitude = ponto.coordenada.latitude,
                    longitude = ponto.coordenada.longitude,
                    criadoEm = agora + i
                )
            }
            repositorio.adicionarDoacoes(doacoes)
            aoTerminar()
        }
    }

    /** O Perfil só conhece 4 categorias: "Roupas", "Alimentos", "Móveis" ou "Outros". */
    private fun categoriaDoMaterial(material: String): String = when (material) {
        "Roupas", "Calçados" -> "Roupas"
        "Alimentos" -> "Alimentos"
        "Móveis" -> "Móveis"
        else -> "Outros"
    }

    // Cria uma NOVA lista trocando só o item com esse id.
    // (Criar uma lista nova é o que faz o Compose perceber a mudança e redesenhar.)
    private fun atualizarItem(id: Int, mudanca: (ItemDoacao) -> ItemDoacao) {
        itens = itens.map { item -> if (item.id == id) mudanca(item) else item }
    }
}
