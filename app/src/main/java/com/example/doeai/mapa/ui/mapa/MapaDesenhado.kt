package com.example.doeai.mapa.ui.mapa

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.doeai.mapa.ui.theme.DoeAiCores
import kotlin.math.min

/**
 * Como o mapa enquadra os pontos.
 * @param raioVisivelMetros distância que cabe do usuário até a borda menor do mapa
 * @param centroVertical altura do usuário na tela (0 = topo, 1 = base); na tela de mapa
 *        fica acima do meio porque o card cobre a parte de baixo
 */
data class Enquadramento(
    val raioVisivelMetros: Double = 1_600.0,
    val centroVertical: Float = 0.42f,
)

/**
 * Mapa ilustrado, desenhado com Canvas — sem Google Maps e sem chave de API.
 * As ruas são decorativas; a posição dos pinos é real, em escala,
 * calculada a partir da distância de cada ponto até o usuário.
 */
@Composable
fun MapaDesenhado(
    pontos: List<PontoNoMapa>,
    selecionadoId: Long?,
    onPontoClick: (Long) -> Unit,
    modifier: Modifier = Modifier,
    enquadramento: Enquadramento = Enquadramento(),
    onMapaClick: (() -> Unit)? = null, // toque fora dos pinos (ex.: abrir o mapa real)
) {
    val medidorDeTexto = rememberTextMeasurer()

    Canvas(
        modifier = modifier
            .clipToBounds()
            // pointerInput(pontos): o detector é recriado quando a lista muda.
            .pointerInput(pontos, enquadramento, onMapaClick) {
                detectTapGestures { toque ->
                    val tamanho = Size(size.width.toFloat(), size.height.toFloat())
                    val raioToque = 32.dp.toPx()
                    val tocado = pontos.minByOrNull { (centroDoPino(it, tamanho, enquadramento, this) - toque).getDistance() }
                    if (tocado != null &&
                        (centroDoPino(tocado, tamanho, enquadramento, this) - toque).getDistance() <= raioToque
                    ) {
                        onPontoClick(tocado.ponto.id)
                    } else {
                        onMapaClick?.invoke()
                    }
                }
            },
    ) {
        desenharFundo()

        val usuario = posicaoDoUsuario(size, enquadramento)
        val selecionado = pontos.firstOrNull { it.ponto.id == selecionadoId } ?: pontos.firstOrNull()

        // 1. Rota tracejada até o ponto selecionado
        selecionado?.let { desenharRota(usuario, projetar(it, size, enquadramento)) }

        // 2. Pinos (o selecionado por último, para ficar por cima)
        pontos.sortedBy { it == selecionado }.forEach { ponto ->
            desenharPino(
                ponta = projetar(ponto, size, enquadramento),
                numero = ponto.numero,
                cor = if (ponto == selecionado) DoeAiCores.Laranja else DoeAiCores.Verde,
                medidor = medidorDeTexto,
            )
        }

        // 3. Usuário
        desenharUsuario(usuario)
    }
}

// ---------- Projeção: metros -> pixels ----------

private fun posicaoDoUsuario(tamanho: Size, enquadramento: Enquadramento) =
    Offset(tamanho.width / 2f, tamanho.height * enquadramento.centroVertical)

private fun projetar(ponto: PontoNoMapa, tamanho: Size, enquadramento: Enquadramento): Offset {
    val pixelsPorMetro = (min(tamanho.width, tamanho.height) / 2f) / enquadramento.raioVisivelMetros
    val centro = posicaoDoUsuario(tamanho, enquadramento)
    return Offset(
        x = centro.x + (ponto.lesteMetros * pixelsPorMetro).toFloat(),
        y = centro.y - (ponto.norteMetros * pixelsPorMetro).toFloat(), // y da tela cresce para baixo
    )
}

/** Centro da "cabeça" do pino, que é onde o usuário toca. */
private fun centroDoPino(
    ponto: PontoNoMapa,
    tamanho: Size,
    enquadramento: Enquadramento,
    densidade: androidx.compose.ui.unit.Density,
): Offset {
    val ponta = projetar(ponto, tamanho, enquadramento)
    return with(densidade) { ponta.copy(y = ponta.y - 26.dp.toPx()) }
}

// ---------- Desenho ----------

private fun DrawScope.desenharFundo() {
    drawRect(DoeAiCores.FundoMapa)
    drawCircle(DoeAiCores.Parque, radius = size.width * 0.16f, center = Offset(size.width * 0.84f, size.height * 0.18f))

    val largura = 22.dp.toPx()
    val ruas = listOf(
        Offset(size.width * 0.45f, 0f) to Offset(size.width * 0.78f, size.height),
        Offset(0f, size.height * 0.80f) to Offset(size.width, size.height * 0.30f),
        Offset(0f, size.height * 0.22f) to Offset(size.width * 0.90f, size.height * 0.62f),
        Offset(size.width * 0.05f, size.height) to Offset(size.width * 0.30f, size.height * 0.45f),
    )
    // Duas passadas: borda mais escura por baixo, asfalto claro por cima (como no Figma).
    ruas.forEach { (inicio, fim) -> drawLine(DoeAiCores.RuaBorda, inicio, fim, strokeWidth = largura) }
    ruas.forEach { (inicio, fim) -> drawLine(DoeAiCores.Rua, inicio, fim, strokeWidth = largura * 0.72f) }
}

private fun DrawScope.desenharRota(de: Offset, ate: Offset) {
    // Caminho em "L", imitando andar pelas ruas.
    val caminho = Path().apply {
        moveTo(de.x, de.y)
        lineTo(de.x, ate.y)
        lineTo(ate.x, ate.y)
    }
    drawPath(
        path = caminho,
        color = DoeAiCores.Laranja,
        style = Stroke(
            width = 3.dp.toPx(),
            cap = StrokeCap.Round,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 12f)),
        ),
    )
}

private fun DrawScope.desenharPino(ponta: Offset, numero: Int, cor: Color, medidor: TextMeasurer) {
    val raio = 15.dp.toPx()
    val borda = 2.5.dp.toPx()
    val centro = Offset(ponta.x, ponta.y - 26.dp.toPx())

    fun triangulo(extra: Float) = Path().apply {
        moveTo(ponta.x, ponta.y + extra)
        lineTo(centro.x - raio * 0.78f - extra, centro.y + raio * 0.55f)
        lineTo(centro.x + raio * 0.78f + extra, centro.y + raio * 0.55f)
        close()
    }

    // Sombra leve, contorno branco e corpo colorido
    drawCircle(Color.Black.copy(alpha = 0.12f), raio + borda, centro + Offset(0f, 2.dp.toPx()))
    drawPath(triangulo(borda), Color.White)
    drawCircle(Color.White, raio + borda, centro)
    drawPath(triangulo(0f), cor)
    drawCircle(cor, raio, centro)

    val texto = medidor.measure(
        text = numero.toString(),
        style = TextStyle(color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold),
    )
    drawText(
        textLayoutResult = texto,
        topLeft = centro - Offset(texto.size.width / 2f, texto.size.height / 2f),
    )
}

private fun DrawScope.desenharUsuario(posicao: Offset) {
    drawCircle(DoeAiCores.AzulUsuario.copy(alpha = 0.18f), 20.dp.toPx(), posicao)
    drawCircle(Color.White, 9.dp.toPx(), posicao)
    drawCircle(DoeAiCores.AzulUsuario, 6.5.dp.toPx(), posicao)
}
