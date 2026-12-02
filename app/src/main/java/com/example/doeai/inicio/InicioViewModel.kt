package com.example.doeai.inicio

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.doeai.data.AppDatabase
import com.example.doeai.data.PerfilRepository
import com.example.doeai.data.Usuario
import com.example.doeai.mapa.data.repository.MapaRepository
import com.example.doeai.mapa.domain.CalculadoraDeRota
import com.example.doeai.mapa.domain.Coordenada
import com.example.doeai.mapa.domain.Localizacao
import com.example.doeai.mapa.domain.ResultadoBusca
import com.example.doeai.mapa.ui.formatarKm
import com.example.doeai.ui.mascaras.soNumeros
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import com.example.doeai.ui.notificacoes.notificacoesDoInstituto
import kotlinx.coroutines.launch

/**
 * ViewModel do Início e da aba Favoritos.
 * As doações vêm do banco (de todos os usuários, sincronizadas pelo Firestore).
 * As distâncias são calculadas a partir do CEP que o usuário digitou.
 */
class InicioViewModel(application: Application) : AndroidViewModel(application) {

    private val repositorio = PerfilRepository(AppDatabase.getDatabase(application))
    private val mapa = MapaRepository.criar(application)

    // Usuário logado: o Início mostra "Olá, Rafael!" e as iniciais no avatar
    val usuario: Flow<Usuario?> = repositorio.usuario

    // Número em cima do sino (só para instituto): doações para os seus pontos ainda "Aguardando"
    val notificacoesPendentes: Flow<Int> =
        notificacoesDoInstituto(repositorio, mapa).map { lista -> lista.count { it.pendente } }

    // Localização do usuário (salva no Room). A mesma usada no Mapa e no Explorar.
    val localizacao: Flow<Localizacao> = mapa.observarLocalizacaoDoUsuario()

    // "Perto de você": doações disponíveis até RAIO_PERTO_KM do CEP, da mais perto para a mais longe.
    // combine: recalcula quando chega doação nova OU quando o usuário troca o CEP.
    val pertoDeVoce: Flow<List<Donation>> =
        combine(repositorio.disponiveis, localizacao) { doacoes, local ->
            doacoesPertoDe(local.coordenada, doacoes)
        }

    // Só os ids, para saber se o coração de cada card está marcado
    val favoritosIds: Flow<List<String>> = repositorio.favoritosIds

    // Aba Favoritos: também mostra a distância até o CEP do usuário
    val favoritos: Flow<List<Donation>> =
        combine(repositorio.favoritas, localizacao) { lista, local ->
            lista.map { d ->
                val km = CalculadoraDeRota.distanciaKm(local.coordenada, Coordenada(d.latitude, d.longitude))
                d.paraDonation(distancia = formatarKm(km))
            }
        }

    // ---------- Campo de CEP ----------

    var cep by mutableStateOf("")
        private set

    var buscandoCep by mutableStateOf(false)
        private set

    // Mensagem em vermelho embaixo do campo (null = sem erro)
    var erroCep by mutableStateOf<String?>(null)
        private set

    fun alterarCep(texto: String) {
        // Guarda só os 8 números; a máscara da tela mostra "00000-000"
        cep = soNumeros(texto, 8)
        erroCep = null
    }

    /** Procura o endereço do CEP e, se achar, ele vira a localização do usuário no app todo. */
    fun buscarCep() {
        val numeros = cep.filter { it.isDigit() }
        if (numeros.length != 8) {
            erroCep = "O CEP tem 8 números. Ex.: 04016-001"
            return
        }
        if (buscandoCep) return

        viewModelScope.launch {
            buscandoCep = true
            // Mesmo serviço da busca do Mapa (ViaCEP + Nominatim, com Ktor).
            // Se der certo, o repositório salva no Room e o Flow "localizacao" avisa todas as telas.
            when (val resultado = mapa.buscarLocalizacao(numeros)) {
                is ResultadoBusca.Sucesso -> cep = ""
                ResultadoBusca.NaoEncontrado -> erroCep = "CEP não encontrado. Confira os números."
                is ResultadoBusca.Falha -> erroCep = resultado.mensagem
            }
            buscandoCep = false
        }
    }

    /** Marca ou desmarca o coração de uma doação. */
    fun alternarFavorito(doacao: Donation, jaEraFavorito: Boolean) {
        viewModelScope.launch {
            repositorio.alternarFavorito(doacao.id, jaEraFavorito)
        }
    }
}
