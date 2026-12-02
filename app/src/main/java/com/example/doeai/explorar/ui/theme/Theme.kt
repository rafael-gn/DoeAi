package com.example.doeai.explorar.ui.theme

import androidx.compose.runtime.Composable
import com.example.doeai.ui.theme.DoeAiTheme

// O Explorar usa o tema único do app (mesmas cores e fontes das outras telas)
@Composable
fun ExplorarDoeAíTheme(content: @Composable () -> Unit) {
    DoeAiTheme(content)
}
