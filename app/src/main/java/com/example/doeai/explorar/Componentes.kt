package com.example.doeai.explorar

import com.example.doeai.ui.animacao.efeitoBotao

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.doeai.R
import com.example.doeai.explorar.ui.theme.Branco
import com.example.doeai.explorar.ui.theme.Cinza
import com.example.doeai.explorar.ui.theme.CinzaPlaceholder
import com.example.doeai.explorar.ui.theme.Creme
import com.example.doeai.explorar.ui.theme.DmSans
import com.example.doeai.explorar.ui.theme.LinhaCampo
import com.example.doeai.explorar.ui.theme.Manrope
import com.example.doeai.explorar.ui.theme.Sombra
import com.example.doeai.explorar.ui.theme.Tinta
import com.example.doeai.explorar.ui.theme.Verde700
import com.example.doeai.explorar.ui.theme.Verde950

// Peças de tela usadas em mais de uma tela do app.
// Os números (tamanhos, espaços, cantos) são os mesmos do CSS do Figma.

// ---------------- SOMBRA ESVERDEADA ----------------
// Igual ao .shadow() do Compose, mas com a cor de sombra do Figma.
fun Modifier.sombra(elevacao: Dp, formato: Shape, cor: Color = Sombra): Modifier =
    this.shadow(elevation = elevacao, shape = formato, ambientColor = cor, spotColor = cor)

// ---------------- CABEÇALHO ----------------
// Título + subtítulo. Se receber onVoltar, mostra o botão redondo de voltar.
@Composable
fun Cabecalho(titulo: String, subtitulo: String, onVoltar: (() -> Unit)? = null) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 76.dp)
            .padding(top = 7.dp, bottom = 12.dp)
    ) {
        if (onVoltar != null) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.efeitoBotao()
                    .size(38.dp)
                    .sombra(6.dp, CircleShape)
                    .background(Branco, CircleShape)
                    .clickable { onVoltar() }
            ) {
                Icon(painterResource(R.drawable.ic_back), contentDescription = "Voltar", tint = Verde950, modifier = Modifier.size(21.dp))
            }
        }
        Column {
            // Mesmo título das outras telas (ui/theme/Design.kt)
            com.example.doeai.ui.theme.TituloTela(titulo, subtitulo)
        }
    }
}

// ---------------- CAMPO DE TEXTO ----------------
// Campo com fundo, borda arredondada e texto de exemplo (placeholder).
// A borda fica verde quando o campo está selecionado (com foco), como no Figma.
@Composable
fun CampoTexto(
    valor: String,
    aoMudar: (String) -> Unit,
    exemplo: String,
    modifier: Modifier = Modifier,
    corFundo: Color = Creme,
    corBorda: Color = LinhaCampo,
    altura: Dp = 45.dp,
    raio: Dp = 13.dp,
    espacoLateral: Dp = 12.dp,
    tamanhoTexto: TextUnit = 10.sp,
    pesoTexto: FontWeight = FontWeight.Medium,
    icone: @Composable (() -> Unit)? = null
) {
    var focado by remember { mutableStateOf(false) }
    val formato = RoundedCornerShape(raio)
    // A borda fica verde aos poucos quando o campo é tocado
    val corDaBorda by animateColorAsState(
        targetValue = if (focado) Verde700 else corBorda,
        animationSpec = tween(150),
        label = "bordaDoCampo"
    )

    BasicTextField(
        value = valor,
        onValueChange = aoMudar,
        singleLine = true,
        textStyle = TextStyle(fontFamily = DmSans, fontSize = tamanhoTexto, fontWeight = pesoTexto, color = Tinta),
        modifier = modifier
            .fillMaxWidth()
            .onFocusChanged { estado -> focado = estado.isFocused },
        decorationBox = { campo ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(9.dp),
                modifier = Modifier
                    .heightIn(min = altura)
                    .background(corFundo, formato)
                    .border(1.dp, corDaBorda, formato)
                    .padding(horizontal = espacoLateral)
            ) {
                if (icone != null) icone()
                Box(modifier = Modifier.weight(1f)) {
                    if (valor.isEmpty()) {
                        Text(exemplo, fontSize = tamanhoTexto, fontWeight = pesoTexto, color = CinzaPlaceholder)
                    }
                    campo() // o texto digitado
                }
            }
        }
    )
}

// ---------------- BORDA TRACEJADA ----------------
// O Compose não tem borda tracejada pronta, então desenhamos uma.
fun Modifier.bordaTracejada(cor: Color, raio: Dp): Modifier = this.drawBehind {
    drawRoundRect(
        color = cor,
        cornerRadius = CornerRadius(raio.toPx()),
        style = Stroke(
            width = 1.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 4.dp.toPx()))
        )
    )
}

// ---------------- AVISO (pílula verde-escura) ----------------
// Mensagem curta que aparece acima da barra inferior, como o "toast" do Figma.
@Composable
fun Aviso(mensagem: String, modifier: Modifier = Modifier) {
    Text(
        text = mensagem,
        color = Branco,
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = modifier
            .sombra(10.dp, RoundedCornerShape(50), Verde950)
            .background(Verde950, RoundedCornerShape(50))
            .padding(horizontal = 16.dp, vertical = 10.dp)
    )
}
