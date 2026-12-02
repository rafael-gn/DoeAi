package com.example.doeai.mapa.ui.mapa

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.doeai.ui.animacao.efeitoBotao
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
 * @param deslocamento quanto o mapa foi arrastado, em pixels (sempre dentro dos limites do desenho)
 */
data class Enquadramento(
    val raioVisivelMetros: Double = 1_600.0,
    val centroVertical: Float = 0.42f,
    val deslocamento: Offset = Offset.Zero,
)

// Limites do zoom: 1x (enquadra todos os pontos até 20 km) até 12x (bem perto).
// Não afasta abaixo de 1x: assim o desenho do mapa sempre cobre a tela inteira.
private const val ZOOM_MINIMO = 1f
private const val ZOOM_MAXIMO = 12f

/**
 * Mapa ilustrado, desenhado com Canvas — sem Google Maps e sem chave de API.
 * As ruas são decorativas; a posição dos pinos é real, em escala,
 * calculada a partir da distância de cada ponto até o usuário.
 * Com permitirZoom = true, dá para aproximar com dois dedos (ou botões + e −) e,
 * com zoom, arrastar o mapa — mas só até a borda do desenho: nunca aparece fundo vazio.
 */
@Composable
fun MapaDesenhado(
    pontos: List<PontoNoMapa>,
    selecionadoId: Long?,
    onPontoClick: (Long) -> Unit,
    modifier: Modifier = Modifier,
    enquadramento: Enquadramento = Enquadramento(),
    onMapaClick: (() -> Unit)? = null, // toque fora dos pinos (ex.: abrir o mapa real)
    permitirZoom: Boolean = false,     // true no mapa principal; o mini mapa do detalhe fica fixo
) {
    val medidorDeTexto = rememberTextMeasurer()

    // ZOOM e ARRASTO: voltam ao normal sempre que o enquadramento muda (ex.: o usuário trocou o CEP)
    var zoom by remember(enquadramento) { mutableFloatStateOf(1f) }
    var arrasto by remember(enquadramento) { mutableStateOf(Offset.Zero) }
    var tamanhoDoMapa by remember { mutableStateOf(Size.Zero) }

    // Muda o zoom e já corrige o arrasto, para o desenho continuar cobrindo a tela
    fun aplicarZoom(novo: Float) {
        zoom = novo.coerceIn(ZOOM_MINIMO, ZOOM_MAXIMO)
        arrasto = limitarArrasto(arrasto, zoom, tamanhoDoMapa, enquadramento)
    }

    // "vista" = enquadramento com o zoom e o arrasto aplicados:
    // com zoom 2x cabe metade da distância na tela
    val vista = enquadramento.copy(
        raioVisivelMetros = enquadramento.raioVisivelMetros / zoom,
        deslocamento = arrasto,
    )

    Box(modifier = modifier.clipToBounds().onSizeChanged { tamanhoDoMapa = Size(it.width.toFloat(), it.height.toFloat()) }) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                // Gestos: pinça com dois dedos aproxima/afasta; arrastar move o mapa,
                // mas limitarArrasto() não deixa passar da borda do desenho.
                .then(
                    if (permitirZoom) Modifier.pointerInput(enquadramento) {
                        detectTransformGestures { _, movimento, gestoDeZoom, _ ->
                            zoom = (zoom * gestoDeZoom).coerceIn(ZOOM_MINIMO, ZOOM_MAXIMO)
                            arrasto = limitarArrasto(arrasto + movimento, zoom, tamanhoDoMapa, enquadramento)
                        }
                    } else Modifier
                )
                // pointerInput(pontos, vista): o detector é recriado quando a lista ou o zoom mudam.
                .pointerInput(pontos, vista, onMapaClick) {
                    detectTapGestures { toque ->
                        val tamanho = Size(size.width.toFloat(), size.height.toFloat())
                        val raioToque = 32.dp.toPx()
                        val tocado = pontos.minByOrNull { (centroDoPino(it, tamanho, vista, this) - toque).getDistance() }
                        if (tocado != null &&
                            (centroDoPino(tocado, tamanho, vista, this) - toque).getDistance() <= raioToque
                        ) {
                            onPontoClick(tocado.ponto.id)
                        } else {
                            onMapaClick?.invoke()
                        }
                    }
                },
        ) {
            // O fundo (ruas, quarteirões, parques e lago) aumenta junto com o zoom
            desenharFundo(zoom = zoom, pivo = posicaoDoUsuario(size, enquadramento.copy(deslocamento = Offset.Zero)), arrasto = arrasto)

            val usuario = posicaoDoUsuario(size, vista)
            val selecionado = pontos.firstOrNull { it.ponto.id == selecionadoId } ?: pontos.firstOrNull()

            // 1. Rota tracejada até o ponto selecionado
            selecionado?.let { desenharRota(usuario, projetar(it, size, vista)) }

            // 2. Pinos (o selecionado por último, para ficar por cima). Os pinos não crescem com o zoom:
            //    só a distância entre eles muda, como num mapa de verdade.
            pontos.sortedBy { it == selecionado }.forEach { ponto ->
                desenharPino(
                    ponta = projetar(ponto, size, vista),
                    numero = ponto.numero,
                    cor = if (ponto == selecionado) DoeAiCores.Laranja else DoeAiCores.Verde,
                    medidor = medidorDeTexto,
                )
            }

            // 3. Usuário
            desenharUsuario(usuario)
        }

        // Botões de zoom (bom para o emulador, onde a pinça com dois dedos é difícil)
        if (permitirZoom) {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 12.dp),
            ) {
                BotaoDoMapa(Icons.Filled.Add, "Aproximar") { aplicarZoom(zoom * 1.5f) }
                BotaoDoMapa(Icons.Filled.Remove, "Afastar") { aplicarZoom(zoom / 1.5f) }
                BotaoDoMapa(Icons.Filled.MyLocation, "Voltar ao normal") {
                    zoom = 1f
                    arrasto = Offset.Zero
                }
            }
        }
    }
}

/**
 * LIMITE DO ARRASTO: o desenho (que vai de 0 a 1 na largura e na altura) aumenta com o zoom
 * em volta do usuário. Aqui garantimos que as bordas do desenho nunca entrem na tela:
 * - borda esquerda <= 0 e borda direita >= largura;
 * - borda de cima <= 0 e borda de baixo >= altura.
 * Com zoom 1x o desenho tem exatamente o tamanho da tela, então não dá para arrastar.
 */
private fun limitarArrasto(arrasto: Offset, zoom: Float, tela: Size, enquadramento: Enquadramento): Offset {
    if (tela == Size.Zero) return Offset.Zero
    val pivo = Offset(tela.width / 2f, tela.height * enquadramento.centroVertical)
    val sobra = zoom - 1f   // quanto o desenho passou do tamanho da tela
    return Offset(
        x = arrasto.x.coerceIn(-(tela.width - pivo.x) * sobra, pivo.x * sobra),
        y = arrasto.y.coerceIn(-(tela.height - pivo.y) * sobra, pivo.y * sobra),
    )
}

/** Botão redondo e branco que fica por cima do mapa. */
@Composable
private fun BotaoDoMapa(icone: ImageVector, descricao: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = Color.White,
        shadowElevation = 3.dp,
        modifier = Modifier.efeitoBotao().size(42.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icone, contentDescription = descricao, tint = DoeAiCores.VerdeEscuro)
        }
    }
}

// ---------- Projeção: metros -> pixels ----------

private fun posicaoDoUsuario(tamanho: Size, enquadramento: Enquadramento) =
    Offset(tamanho.width / 2f, tamanho.height * enquadramento.centroVertical) + enquadramento.deslocamento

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

/**
 * Fundo ilustrativo (não é o mapa real). O desenho é feito em coordenadas de 0 a 1
 * (fração da largura/altura) e cada ponto passa pelo zoom em volta do usuário (pivô).
 * Quanto mais zoom, mais detalhes aparecem: ruas menores e quarteirões.
 */
private fun DrawScope.desenharFundo(zoom: Float, pivo: Offset, arrasto: Offset) {
    // 0..1 -> pixels, com o zoom aplicado em volta do pivô e depois o arrasto
    fun p(x: Float, y: Float): Offset {
        val semZoom = Offset(x * size.width, y * size.height)
        return pivo + (semZoom - pivo) * zoom + arrasto
    }

    drawRect(DoeAiCores.FundoMapa)

    // 1. Quarteirões: blocos um pouco mais escuros que o fundo, entre as ruas pequenas
    val corQuarteirao = DoeAiCores.RuaBorda.copy(alpha = 0.18f)
    val passo = 1f / 8f
    for (linha in 0 until 8) {
        for (coluna in 0 until 8) {
            if ((linha * 3 + coluna) % 4 == 0) continue   // alguns vazios, para não ficar um tabuleiro
            val canto = p(coluna * passo + passo * 0.12f, linha * passo + passo * 0.12f)
            val lado = passo * 0.76f * zoom
            drawRect(corQuarteirao, topLeft = canto, size = Size(lado * size.width, lado * size.height))
        }
    }

    // 2. Parques e um lago (áreas: crescem com o zoom)
    val parques = listOf(Triple(0.84f, 0.18f, 0.16f), Triple(0.12f, 0.62f, 0.09f), Triple(0.58f, 0.86f, 0.07f))
    parques.forEach { (x, y, raio) -> drawCircle(DoeAiCores.Parque, raio * size.width * zoom, p(x, y)) }
    drawOval(
        color = Color(0xFFCFE4EE),                      // lago
        topLeft = p(0.30f, 0.05f),
        size = Size(0.18f * size.width * zoom, 0.07f * size.height * zoom),
    )

    // 3. Ruas pequenas (grade): mais finas, aparecem melhor quando o zoom aumenta
    val larguraRuaPequena = 3.dp.toPx() * zoom.coerceAtMost(3f)
    val corRuaPequena = DoeAiCores.Rua.copy(alpha = (0.35f + zoom * 0.1f).coerceAtMost(1f))
    for (k in 0..8) {
        val t = k * passo
        drawLine(corRuaPequena, p(t, 0f), p(t, 1f), strokeWidth = larguraRuaPequena)
        drawLine(corRuaPequena, p(0f, t), p(1f, t), strokeWidth = larguraRuaPequena)
    }

    // 4. Avenidas (diagonais grandes). As pontas passam da borda para cobrir a tela toda.
    val larguraAvenida = 22.dp.toPx() * zoom.coerceAtMost(2.5f)
    val avenidas = listOf(
        p(0.37f, -0.20f) to p(0.86f, 1.20f),
        p(-0.20f, 0.90f) to p(1.20f, 0.20f),
        p(-0.20f, 0.13f) to p(1.20f, 0.72f),
        p(-0.05f, 1.20f) to p(0.40f, 0.20f),
        p(0.62f, -0.20f) to p(0.62f, 1.20f),
    )
    // Duas passadas: borda mais escura por baixo, asfalto claro por cima (como no Figma).
    avenidas.forEach { (inicio, fim) -> drawLine(DoeAiCores.RuaBorda, inicio, fim, strokeWidth = larguraAvenida) }
    avenidas.forEach { (inicio, fim) -> drawLine(DoeAiCores.Rua, inicio, fim, strokeWidth = larguraAvenida * 0.72f) }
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
