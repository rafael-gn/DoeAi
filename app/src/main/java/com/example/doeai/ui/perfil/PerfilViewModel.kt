package com.example.doeai.ui.perfil

import android.app.Application
import androidx.lifecycle.AndroidViewModel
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
}
