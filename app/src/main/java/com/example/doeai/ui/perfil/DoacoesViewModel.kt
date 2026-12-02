package com.example.doeai.ui.perfil

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.doeai.data.AppDatabase
import com.example.doeai.data.Doacao
import com.example.doeai.data.PerfilRepository
import kotlinx.coroutines.flow.Flow

/** ViewModel da tela "Doações realizadas" (lista completa). */
class DoacoesViewModel(application: Application) : AndroidViewModel(application) {

    private val repositorio = PerfilRepository(AppDatabase.getDatabase(application))

    val doacoes: Flow<List<Doacao>> = repositorio.doacoes
}
