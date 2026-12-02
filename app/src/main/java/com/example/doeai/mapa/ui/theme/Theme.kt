package com.example.doeai.mapa.ui.theme

import androidx.compose.runtime.Composable
import com.example.doeai.ui.theme.DoeAiTheme

/** O Mapa usa o tema único do app (mesmas cores e fontes das outras telas). */
@Composable
fun MarnesTheme(
    @Suppress("UNUSED_PARAMETER") dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    DoeAiTheme(content)
}
