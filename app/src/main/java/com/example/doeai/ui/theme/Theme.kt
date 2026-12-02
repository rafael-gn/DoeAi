package com.example.doeai.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.doeai.R

// Fontes do Figma (pasta res/font): Manrope nos títulos, DM Sans no resto
val Manrope = FontFamily(Font(R.font.manrope_semibold, FontWeight.SemiBold))
val DmSans = FontFamily(
    Font(R.font.dmsans_regular, FontWeight.Normal),
    Font(R.font.dmsans_medium, FontWeight.Medium),
    Font(R.font.dmsans_semibold, FontWeight.SemiBold),
    Font(R.font.dmsans_bold, FontWeight.Bold)
)

// Cores do Material 3 para o app inteiro (botões, campos, menus...)
private val CoresDoeAi = lightColorScheme(
    primary = Paleta.VerdeForte,
    onPrimary = Paleta.Branco,
    primaryContainer = Paleta.Menta,
    onPrimaryContainer = Paleta.VerdeTitulo,
    secondary = Paleta.Laranja,
    onSecondary = Paleta.Branco,
    background = Paleta.Fundo,
    onBackground = Paleta.Texto,
    surface = Paleta.Fundo,
    onSurface = Paleta.Texto,
    surfaceVariant = Paleta.VerdeClaro,
    onSurfaceVariant = Paleta.Cinza,
    outline = Paleta.Borda,
    error = Paleta.Erro
)

// Tamanhos de texto padronizados: todas as telas usam estes estilos
private val padrao = Typography()
private val TextosDoeAi = Typography(
    headlineMedium = TextStyle(fontFamily = Manrope, fontWeight = FontWeight.SemiBold, fontSize = 26.sp, lineHeight = 32.sp, letterSpacing = (-0.5).sp),
    headlineSmall = TextStyle(fontFamily = Manrope, fontWeight = FontWeight.SemiBold, fontSize = 22.sp, lineHeight = 28.sp),
    titleLarge = TextStyle(fontFamily = Manrope, fontWeight = FontWeight.SemiBold, fontSize = 20.sp, lineHeight = 26.sp),
    titleMedium = TextStyle(fontFamily = DmSans, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 22.sp),
    titleSmall = TextStyle(fontFamily = DmSans, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 20.sp),
    bodyLarge = padrao.bodyLarge.copy(fontFamily = DmSans),
    bodyMedium = padrao.bodyMedium.copy(fontFamily = DmSans),
    bodySmall = padrao.bodySmall.copy(fontFamily = DmSans),
    labelLarge = padrao.labelLarge.copy(fontFamily = DmSans, fontWeight = FontWeight.SemiBold),
    labelMedium = padrao.labelMedium.copy(fontFamily = DmSans),
    labelSmall = padrao.labelSmall.copy(fontFamily = DmSans)
)

/** Tema único do app: mesmas cores e fontes em todas as telas. */
@Composable
fun DoeAiTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = CoresDoeAi, typography = TextosDoeAi, content = content)
}
