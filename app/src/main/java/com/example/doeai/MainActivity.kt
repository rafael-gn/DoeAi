package com.example.doeai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.doeai.nuvem.Conta
import com.example.doeai.nuvem.Sincronizador
import com.example.doeai.ui.theme.DoeAiTheme

/** Ponto de entrada do app: liga a sincronização (se já tem conta) e abre o DoeAiApp dentro do tema. */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Se a pessoa já está logada, começa a sincronizar com a nuvem
        Conta.uidAtual?.let { uid -> Sincronizador.iniciar(applicationContext, uid) }

        setContent {
            DoeAiTheme {
                DoeAiApp()
            }
        }
    }
}
