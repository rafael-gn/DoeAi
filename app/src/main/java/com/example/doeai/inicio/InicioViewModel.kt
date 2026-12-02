package com.example.doeai.inicio

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.doeai.data.AppDatabase
import com.example.doeai.data.Doacao
import com.example.doeai.data.PerfilRepository
import com.example.doeai.data.Usuario
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/**
 * ViewModel do Início e da aba Favoritos.
 * As doações vêm do banco (de todos os usuários, sincronizadas pelo Firestore).
 * Os favoritos são de cada conta: o coração marcado aqui aparece marcado em outro celular
 * em que a mesma pessoa entrar.
 */
class InicioViewModel(application: Application) : AndroidViewModel(application) {

    private val repositorio = PerfilRepository(AppDatabase.getDatabase(application))

    // Usuário logado: o Início mostra "Olá, Luiza!" e as iniciais no avatar
    val usuario: Flow<Usuario?> = repositorio.usuario

    // Doações com status "Aguardando" de todo mundo; o "Perto de você" filtra pela distância
    val disponiveis: Flow<List<Doacao>> = repositorio.disponiveis

    // Só os ids, para saber se o coração de cada card está marcado
    val favoritosIds: Flow<List<String>> = repositorio.favoritosIds

    // Lista completa da aba Favoritos, já no modelo que os cards usam
    val favoritos: Flow<List<Donation>> = repositorio.favoritas.map { lista ->
        lista.map { it.paraDonation() }
    }

    /** Marca ou desmarca o coração de uma doação. */
    fun alternarFavorito(doacao: Donation, jaEraFavorito: Boolean) {
        viewModelScope.launch {
            repositorio.alternarFavorito(doacao.id, jaEraFavorito)
        }
    }
}
