package com.example.doeai.ui.perfil

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import com.example.doeai.data.AppDatabase
import com.example.doeai.data.Doacao
import com.example.doeai.data.PerfilRepository
import kotlinx.coroutines.flow.Flow

/** ViewModel da tela "Doações realizadas" (lista completa). */
class DoacoesViewModel(application: Application) : AndroidViewModel(application) {

    private val repositorio = PerfilRepository(AppDatabase.getDatabase(application))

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
