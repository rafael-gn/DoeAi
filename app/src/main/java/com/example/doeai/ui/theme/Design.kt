package com.example.doeai.ui.theme

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * DESIGN DO APP: cores e medidas usadas por TODAS as telas.
 * Para mudar o visual do app inteiro, basta mudar aqui.
 */
object Paleta {
    val VerdeForte = Color(0xFF176C56)   // botões principais, aba ativa
    val Verde = Color(0xFF1E8267)        // ícones, links, destaques
    val VerdeTitulo = Color(0xFF103D32)  // títulos
    val Texto = Color(0xFF17352D)        // texto normal
    val Cinza = Color(0xFF72817B)        // texto secundário
    val Menta = Color(0xFFD9F2E8)        // cartões e chips claros
    val VerdeClaro = Color(0xFFEFF9F5)   // fundo de ícones e etiquetas
    val Fundo = Color(0xFFFBFAF6)        // fundo das telas
    val Branco = Color.White
    val Borda = Color(0xFFE7ECE8)        // borda de cartões e campos
    val Laranja = Color(0xFFEC825E)      // botão "+", destaques
    val Pessego = Color(0xFFF8DDCF)
    val Amarelo = Color(0xFFF5C96C)
    val AmareloClaro = Color(0xFFFFF0C7)
    val Lilas = Color(0xFFE9DDF8)
    val Erro = Color(0xFFC4472E)
}

object Medidas {
    val MargemTela = 20.dp      // espaço nas laterais de todas as telas
    val TopoTela = 16.dp        // espaço acima do título
    val RaioCartao = 20.dp      // cantos dos cartões
    val RaioCampo = 14.dp       // cantos dos campos de texto
    val AlturaBotao = 52.dp     // altura dos botões principais
    val EspacoFinal = 100.dp    // espaço no fim das listas (barra de baixo / botão +)
}

/** Título + subtítulo do topo das telas principais (mesmo tamanho em todas). */
@Composable
fun TituloTela(titulo: String, subtitulo: String, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(titulo, style = MaterialTheme.typography.headlineMedium, color = Paleta.VerdeTitulo)
        Text(
            subtitulo,
            style = MaterialTheme.typography.bodyMedium,
            color = Paleta.Cinza,
            modifier = Modifier.padding(top = 2.dp)
        )
    }
}
