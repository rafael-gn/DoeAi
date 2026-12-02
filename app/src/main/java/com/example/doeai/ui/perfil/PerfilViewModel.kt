package com.example.doeai.ui.perfil

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import com.example.doeai.data.AppDatabase
import com.example.doeai.data.Doacao
import com.example.doeai.data.PerfilRepository
import com.example.doeai.data.Usuario
import kotlinx.coroutines.flow.Flow

/**
 * ViewModel da tela "Meu perfil".
 * AndroidViewModel recebe o Application, que usamos para abrir o banco Room.
 */
class PerfilViewModel(application: Application) : AndroidViewModel(application) {

    private val repositorio = PerfilRepository(AppDatabase.getDatabase(application))

    // A tela observa estes Flows: quando o banco muda, a tela se atualiza sozinha
    val usuario: Flow<Usuario?> = repositorio.usuario
    val doacoes: Flow<List<Doacao>> = repositorio.doacoes

    /** Salva o novo título/categoria (o card só deixa editar doações "Aguardando"). */
    fun editarDoacao(doacao: Doacao, titulo: String, categoria: String) {
        viewModelScope.launch {
            repositorio.editarDoacao(doacao.copy(titulo = titulo.trim(), categoria = categoria))
        }
    }

    fun excluirDoacao(doacao: Doacao) {
        viewModelScope.launch { repositorio.excluirDoacao(doacao.id) }
    }
}
