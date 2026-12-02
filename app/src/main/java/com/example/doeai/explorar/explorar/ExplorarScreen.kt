package com.example.doeai.explorar.explorar

import com.example.doeai.ui.animacao.efeitoBotao

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.doeai.explorar.Cabecalho
import com.example.doeai.explorar.CampoTexto
import com.example.doeai.R
import com.example.doeai.explorar.dados.Organizacao
import com.example.doeai.explorar.dados.organizacoesIniciais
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
// (o DoaAiApp) quando o usuário toca num card ou em "Ver no mapa".
@Composable
fun ExplorarScreen(
    onAbrirOrganizacao: (Organizacao) -> Unit,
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
        onAbrirOrganizacao = onAbrirOrganizacao,
        onVerMapa = onVerMapa
    )
}

// Parte VISUAL da tela: só recebe dados e avisa quando algo acontece.
// Separar assim permite ver a tela no @Preview sem banco de dados.
@Composable
fun ExplorarConteudo(
    busca: String,
    filtroSelecionado: String,
    encontradas: List<Organizacao>,
    aoMudarBusca: (String) -> Unit,
    aoMudarFiltro: (String) -> Unit,
    onAbrirOrganizacao: (Organizacao) -> Unit,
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
            Cabecalho(titulo = "Procurar", subtitulo = "Encontre quem faz o bem perto de você")
        }

        // Campo de busca (branco, com sombra leve e ícone de lupa)
        item {
            CampoTexto(
                valor = busca,
                aoMudar = aoMudarBusca,
                exemplo = "Busque por organização ou causa",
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

        // Resumo: "3 organizações encontradas" + "Ver no mapa"
        item {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 11.dp)
            ) {
                Row {
                    Text("${encontradas.size} organizações", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Verde950)
                    Text(" encontradas", fontSize = 13.sp, color = Cinza)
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

        // Cards das organizações
        // key = id: o Compose sabe qual card é qual.
        // animateItem(): ao filtrar, os cards somem/aparecem e mudam de lugar suavemente.
        items(encontradas, key = { org -> org.id }) { org ->
            Column(modifier = Modifier.animateItem()) {
                CardOrganizacao(organizacao = org, onClick = { onAbrirOrganizacao(org) })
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

// ---------------- CARD DE UMA ORGANIZAÇÃO ----------------
@Composable
fun CardOrganizacao(organizacao: Organizacao, onClick: () -> Unit) {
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
        // Foto carregada da internet com a biblioteca Coil
        AsyncImage(
            // crossfade: a foto aparece suavemente quando termina de carregar
            model = ImageRequest.Builder(LocalContext.current)
                .data(organizacao.imagem)
                .crossfade(true)
                .build(),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .width(88.dp)
                .height(98.dp)
                .clip(RoundedCornerShape(13.dp))
                .background(Verde50)
        )

        Spacer(Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = organizacao.causa.uppercase(),
                color = Verde700,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp
            )
            Text(
                text = organizacao.nome,
                color = Verde950,
                fontFamily = Manrope,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
                modifier = Modifier.padding(vertical = 5.dp)
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(painterResource(R.drawable.ic_location), contentDescription = null, tint = Cinza, modifier = Modifier.size(13.dp))
                Spacer(Modifier.width(3.dp))
                Text(organizacao.endereco, color = Cinza, fontSize = 12.sp, lineHeight = 15.sp)
            }
            Spacer(Modifier.height(8.dp))
            Row {
                Text(organizacao.distancia, color = Tinta, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.width(8.dp))
                Text(organizacao.horario, color = Verde700, fontSize = 12.sp, fontWeight = FontWeight.Bold)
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
            encontradas = organizacoesIniciais,
            aoMudarBusca = {},
            aoMudarFiltro = {},
            onAbrirOrganizacao = {},
            onVerMapa = {}
        )
    }
}
