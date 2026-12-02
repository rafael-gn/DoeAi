package com.example.doeai.ui.animacao

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput

/**
 * Animação usada em todos os botões do app:
 * - mouse por cima (hover): o botão cresce um pouco;
 * - clique/toque: o botão "afunda" e volta quicando (efeito mola).
 *
 * Só OBSERVA o mouse e o dedo (PointerEventPass.Initial, sem consumir o evento),
 * então o clique do botão continua funcionando normalmente.
 * Uso: Button(modifier = Modifier.efeitoBotao(), ...)
 */
fun Modifier.efeitoBotao(): Modifier = composed {
    var mouseEmCima by remember { mutableStateOf(false) }
    var pressionado by remember { mutableStateOf(false) }

    // spring = animação de mola: passa um pouco do ponto e volta, dando sensação de "clique"
    val escala by animateFloatAsState(
        targetValue = when {
            pressionado -> 0.92f
            mouseEmCima -> 1.05f
            else -> 1f
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "efeitoBotao"
    )

    this
        .pointerInput(Unit) {
            awaitPointerEventScope {
                while (true) {
                    val evento = awaitPointerEvent(PointerEventPass.Initial)
                    when (evento.type) {
                        PointerEventType.Enter -> mouseEmCima = true
                        PointerEventType.Exit -> {
                            mouseEmCima = false
                            pressionado = false
                        }
                        PointerEventType.Press -> pressionado = true
                        PointerEventType.Release -> pressionado = false
                        else -> Unit
                    }
                }
            }
        }
        .graphicsLayer {
            scaleX = escala
            scaleY = escala
        }
}
