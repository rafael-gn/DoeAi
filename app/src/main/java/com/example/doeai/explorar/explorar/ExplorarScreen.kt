package com.example.doeai.explorar.explorar

import com.example.doeai.ui.animacao.efeitoBotao

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.doeai.explorar.Cabecalho
import com.example.doeai.explorar.CampoTexto
import com.example.doeai.R
import com.example.doeai.explorar.sombra
import com.example.doeai.explorar.ui.theme.Branco
import com.example.doeai.explorar.ui.theme.Cinza
import com.example.doeai.explorar.ui.theme.Creme
import com.example.doeai.explorar.ui.theme.ExplorarDoeAíTheme
import com.example.doeai.explorar.ui.theme.Linha
import com.example.doeai.explorar.ui.theme.Manrope
import com.example.doeai.explorar.ui.theme.Tinta
import com.example.doeai.explorar.ui.theme.Verde50
import com.example.doeai.explorar.ui.theme.Verde700
import com.example.doeai.explorar.ui.theme.Verde800
import com.example.doeai.explorar.ui.theme.Verde950

// ---------------- TELA EXPLORAR ----------------
// ÂNCORAS: a tela não sabe para onde vai. Ela só "avisa" quem a chamou
// (o DoeAiApp) quando o usuário toca num card ou em "Ver no mapa".
// Os cards são os pontos de coleta cadastrados no Mapa (botão "Novo ponto").
@Composable
fun ExplorarScreen(
    onAbrirPonto: (Long) -> Unit,
    onVerMapa: () -> Unit,
    viewModel: ExplorarViewModel = viewModel()
) {
    // collectAsState: transforma o StateFlow do ViewModel em estado do Compose.
    // Quando o valor muda no ViewModel, a tela é redesenhada.
    val busca by viewModel.busca.collectAsState()
    val filtro by viewModel.filtro.collectAsState()
    val encontradas by viewModel.encontradas.collectAsState()

    ExplorarConteudo(
        busca = busca,
        filtroSelecionado = filtro,
        encontradas = encontradas,
        aoMudarBusca = viewModel::mudarBusca,
        aoMudarFiltro = viewModel::mudarFiltro,
        onAbrirPonto = onAbrirPonto,
        onVerMapa = onVerMapa
    )
}

// Parte VISUAL da tela: só recebe dados e avisa quando algo acontece.
// Separar assim permite ver a tela no @Preview sem banco de dados.
@Composable
fun ExplorarConteudo(
    busca: String,
    filtroSelecionado: String,
    encontradas: List<ItemExplorar>,
    aoMudarBusca: (String) -> Unit,
    aoMudarFiltro: (String) -> Unit,
    onAbrirPonto: (Long) -> Unit,
    onVerMapa: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Uma única lista vertical: a tela inteira rola junto.
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Creme),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 24.dp)
    ) {
        item {
            Cabecalho(titulo = "Procurar", subtitulo = "Pontos de coleta cadastrados pela comunidade")
        }

        // Campo de busca (branco, com sombra leve e ícone de lupa)
        item {
            CampoTexto(
                valor = busca,
                aoMudar = aoMudarBusca,
                exemplo = "Busque por nome, categoria ou item",
                corFundo = Branco,
                corBorda = Linha,
                altura = 48.dp,
                raio = 15.dp,
                espacoLateral = 14.dp,
                tamanhoTexto = 14.sp,
                pesoTexto = FontWeight.Normal,
                modifier = Modifier.sombra(4.dp, RoundedCornerShape(15.dp)),
                icone = {
                    Icon(painterResource(R.drawable.ic_search), contentDescription = null, tint = Verde700, modifier = Modifier.size(19.dp))
                }
            )
        }

        // Chips de filtro (lista horizontal)
        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                modifier = Modifier.padding(top = 13.dp, bottom = 20.dp)
            ) {
                items(filtros) { filtro ->
                    Chip(
                        texto = filtro,
                        selecionado = filtro == filtroSelecionado,
                        onClick = { aoMudarFiltro(filtro) }
                    )
                }
            }
        }

        // Resumo: "3 pontos de coleta" + "Ver no mapa"
        item {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 11.dp)
            ) {
                Row {
                    Text(
                        if (encontradas.size == 1) "1 ponto de coleta" else "${encontradas.size} pontos de coleta",
                        fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Verde950
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.efeitoBotao().clickable { onVerMapa() }
                ) {
                    Icon(painterResource(R.drawable.ic_map), contentDescription = null, tint = Verde700, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Ver no mapa", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Verde700)
                }
            }
        }

        // Lista vazia: explica como aparecer aqui
        if (encontradas.isEmpty()) {
            item {
                Text(
                    "Nenhum ponto de coleta encontrado.\nCadastre um na aba Mapa, no botão \"Novo ponto\".",
                    color = Cinza,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(vertical = 24.dp)
                )
            }
        }

        // Cards dos pontos de coleta
        // key = id: o Compose sabe qual card é qual.
        // animateItem(): ao filtrar, os cards somem/aparecem e mudam de lugar suavemente.
        items(encontradas, key = { item -> item.id }) { item ->
            Column(modifier = Modifier.animateItem()) {
                CardPonto(item = item, onClick = { onAbrirPonto(item.id) })
                Spacer(Modifier.height(10.dp))
            }
        }
    }
}

// ---------------- CHIP DE FILTRO ----------------
@Composable
fun Chip(texto: String, selecionado: Boolean, onClick: () -> Unit) {
    // As cores mudam aos poucos quando o chip é selecionado
    val corFundo by animateColorAsState(if (selecionado) Verde800 else Branco, tween(200), label = "fundoChip")
    val corTexto by animateColorAsState(if (selecionado) Branco else Cinza, tween(200), label = "textoChip")
    val corBorda by animateColorAsState(if (selecionado) Verde800 else Linha, tween(200), label = "bordaChip")

    Text(
        text = texto,
        color = corTexto,
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.efeitoBotao()
            .clip(RoundedCornerShape(50))
            .background(corFundo)
            .border(1.dp, corBorda, RoundedCornerShape(50))
            .clickable { onClick() }
            .padding(horizontal = 13.dp, vertical = 7.dp)
    )
}

// ---------------- CARD DE UM PONTO DE COLETA ----------------
@Composable
fun CardPonto(item: ItemExplorar, onClick: () -> Unit) {
    val formato = RoundedCornerShape(18.dp)

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.efeitoBotao()
            .fillMaxWidth()
            .sombra(4.dp, formato)
            .background(Branco, formato)
            .border(1.dp, Linha, formato)
            .clip(formato)
            .clickable { onClick() }
            .padding(9.dp)
    ) {
        // Pontos cadastrados não têm foto: mostramos a inicial do nome num quadrado verde
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .width(72.dp)
                .height(82.dp)
                .clip(RoundedCornerShape(13.dp))
                .background(Verde50)
        ) {
            Text(
                text = item.nome.take(1).uppercase(),
                color = Verde700,
                fontFamily = Manrope,
                fontWeight = FontWeight.Bold,
                fontSize = 30.sp
            )
        }

        Spacer(Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.categoria.uppercase(),
                color = Verde700,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp
            )
            Text(
                text = item.nome,
                color = Verde950,
                fontFamily = Manrope,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
                modifier = Modifier.padding(vertical = 5.dp)
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(painterResource(R.drawable.ic_location), contentDescription = null, tint = Cinza, modifier = Modifier.size(13.dp))
                Spacer(Modifier.width(3.dp))
                Text(item.endereco, color = Cinza, fontSize = 12.sp, lineHeight = 15.sp)
            }
            Spacer(Modifier.height(8.dp))
            Row {
                Text(item.distancia, color = Tinta, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.width(8.dp))
                // Verde se está aberto agora; cinza se está fechado
                Text(item.horario, color = if (item.aberto) Verde700 else Cinza, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(Modifier.width(12.dp))
        Icon(painterResource(R.drawable.ic_chevron_right), contentDescription = null, tint = Tinta, modifier = Modifier.size(18.dp))
    }
}

// Pré-visualização no Android Studio (botão "Split" ou "Design")
@Preview(showBackground = true)
@Composable
fun ExplorarScreenPreview() {
    ExplorarDoeAíTheme {
        ExplorarConteudo(
            busca = "",
            filtroSelecionado = "Todos",
            encontradas = listOf(
                ItemExplorar(1, "Apoio a famílias", "Casa do Bem", "Rua França Pinto, 218 · Vila Mariana", "400 m", "Aberto agora, até 18h", true),
                ItemExplorar(2, "Combate à fome", "Mesa Solidária", "Av. Lins de Vasconcelos, 980 · Cambuci", "2,1 km", "Fechado agora", false)
            ),
            aoMudarBusca = {},
            aoMudarFiltro = {},
            onAbrirPonto = {},
            onVerMapa = {}
        )
    }
}
