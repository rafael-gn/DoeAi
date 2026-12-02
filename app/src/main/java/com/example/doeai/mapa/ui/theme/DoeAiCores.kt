package com.example.doeai.mapa.ui.theme

import androidx.compose.ui.graphics.Color
import com.example.doeai.ui.theme.Paleta

/** Cores do Mapa. As principais vêm da paleta única do app (ui/theme/Design.kt). */
object DoeAiCores {
    val Verde = Paleta.VerdeForte        // botões, ícones, pinos
    val VerdeEscuro = Paleta.VerdeTitulo // títulos e textos fortes
    val VerdeClaro = Paleta.Menta        // chips e fundos suaves
    val Laranja = Paleta.Laranja         // destaque: rota, pino selecionado
    val Bege = Paleta.Fundo              // fundo das telas
    val Cinza = Paleta.Cinza             // textos secundários
    val Borda = Paleta.Borda             // contorno de cards e campos
    val Erro = Paleta.Erro
    // Cores só do desenho do mapa
    val FundoMapa = Color(0xFFE5ECE5)
    val Rua = Color(0xFFF4F6F2)
    val RuaBorda = Color(0xFFD7DFD7)
    val Parque = Color(0xFFCDE5D4)
    val AzulUsuario = Color(0xFF3D6FDB)
}
