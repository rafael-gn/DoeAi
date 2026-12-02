package com.example.doeai.mapa.ui.mapa

import com.example.doeai.ui.animacao.efeitoBotao

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddLocationAlt
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.doeai.mapa.domain.Coordenada
import com.example.doeai.mapa.domain.PontoColeta
import com.example.doeai.mapa.domain.Rota
import com.example.doeai.mapa.ui.theme.DoeAiCores
import com.example.doeai.ui.theme.Medidas
import com.example.doeai.ui.theme.TituloTela
import com.example.doeai.mapa.ui.formatarKm

/**
 * Tela com estado: pega o ViewModel e repassa estado + ações
 * para a [MapaConteudo], que só desenha (e por isso tem Preview).
 */
@Composable
fun MapaScreen(
    onAbrirDetalhe: (Long) -> Unit,
    onNovoPonto: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: MapaViewModel = viewModel(factory = MapaViewModel.Factory),
) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()

    MapaConteudo(
        estado = estado,
        onTextoChange = viewModel::aoMudarTexto,
        onBuscar = viewModel::buscar,
        onPontoClick = viewModel::selecionarPonto,
        onAbrirDetalhe = { ponto -> onAbrirDetalhe(ponto.id) },
        onNovoPonto = onNovoPonto,
        onMensagemExibida = viewModel::mensagemExibida,
        modifier = modifier,
    )
}

@Composable
fun MapaConteudo(
    estado: MapaUiState,
    onTextoChange: (String) -> Unit,
    onBuscar: () -> Unit,
    onPontoClick: (Long) -> Unit,
    onAbrirDetalhe: (PontoColeta) -> Unit,
    onNovoPonto: () -> Unit,
    onMensagemExibida: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val snackbar = remember { SnackbarHostState() }

    // Efeito colateral: roda quando "mensagem" muda, exibe e avisa o ViewModel.
    LaunchedEffect(estado.mensagem) {
        estado.mensagem?.let {
            snackbar.showSnackbar(it)
            onMensagemExibida()
        }
    }

    Column(modifier.fillMaxSize().background(DoeAiCores.Bege)) {
        Cabecalho(estado, onTextoChange, onBuscar)

        Box(Modifier.fillMaxWidth().weight(1f)) {
            // Enquadramento inicial: cabe o ponto mais longe (até 20 km; mínimo de 1,6 km).
            // Depois o usuário pode dar zoom com dois dedos ou com os botões + e −.
            val maisLongeMetros = estado.pontos.maxOfOrNull { it.rota.distanciaKm * 1000 } ?: 0.0
            MapaDesenhado(
                pontos = estado.pontos,
                selecionadoId = estado.pontoSelecionado?.ponto?.id,
                onPontoClick = onPontoClick,
                modifier = Modifier.fillMaxSize(),
                enquadramento = Enquadramento(raioVisivelMetros = maxOf(1_600.0, maisLongeMetros * 1.15)),
                permitirZoom = true,
            )
            if (estado.carregando) {
                LinearProgressIndicator(Modifier.fillMaxWidth().align(Alignment.TopCenter), color = DoeAiCores.Verde)
            }
            // Cadastrar um novo ponto de coleta (botão branco com texto, no canto do mapa).
            ExtendedFloatingActionButton(
                onClick = onNovoPonto,
                modifier = Modifier.efeitoBotao()
                    .align(Alignment.TopEnd)
                    .padding(end = 16.dp, top = 16.dp),
                containerColor = Color.White,
                contentColor = DoeAiCores.Verde,
                icon = { Icon(Icons.Outlined.AddLocationAlt, contentDescription = null) },
                text = { Text("Novo ponto") },
            )
            CardDaRota(
                selecionado = estado.pontoSelecionado,
                ehOMaisProximo = estado.pontoSelecionado?.numero == 1,
                onAbrirDetalhe = onAbrirDetalhe,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp),
            )
            SnackbarHost(snackbar, Modifier.align(Alignment.TopCenter).padding(top = 8.dp))
        }
    }
}

@Composable
private fun Cabecalho(
    estado: MapaUiState,
    onTextoChange: (String) -> Unit,
    onBuscar: () -> Unit,
) {
    val foco = LocalFocusManager.current
    val buscarEFecharTeclado = {
        foco.clearFocus()
        onBuscar()
    }

    Column(Modifier.padding(start = Medidas.MargemTela, end = Medidas.MargemTela, top = Medidas.TopoTela, bottom = 16.dp)) {
        TituloTela("Mapa de doações", "Pontos de coleta em até ${MapaViewModel.RAIO_BUSCA_KM.toInt()} km de você")
        Spacer(Modifier.height(20.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = estado.textoBusca,
                onValueChange = onTextoChange,
                modifier = Modifier.weight(1f),
                placeholder = { Text("CEP, bairro, cidade ou endereço") },
                leadingIcon = { Icon(Icons.Outlined.LocationOn, contentDescription = null, tint = DoeAiCores.Verde) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { buscarEFecharTeclado() }),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedBorderColor = DoeAiCores.Verde,
                    unfocusedBorderColor = DoeAiCores.Borda,
                    cursorColor = DoeAiCores.Verde,
                ),
            )
            Spacer(Modifier.width(10.dp))
            FilledIconButton(
                onClick = buscarEFecharTeclado,
                enabled = !estado.carregando,
                modifier = Modifier.efeitoBotao().size(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = DoeAiCores.Verde,
                    disabledContainerColor = DoeAiCores.Verde.copy(alpha = 0.6f),
                ),
            ) {
                if (estado.carregando) {
                    CircularProgressIndicator(Modifier.size(22.dp), color = Color.White, strokeWidth = 2.dp)
                } else {
                    Icon(Icons.Filled.Search, contentDescription = "Buscar", tint = Color.White)
                }
            }
        }
        Spacer(Modifier.height(10.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(7.dp).background(DoeAiCores.Verde, CircleShape))
            Spacer(Modifier.width(6.dp))
            Text("Buscando perto de ", style = MaterialTheme.typography.labelSmall, color = DoeAiCores.Cinza)
            Text(
                estado.localizacao.nome,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = DoeAiCores.VerdeEscuro,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun CardDaRota(
    selecionado: PontoNoMapa?,
    ehOMaisProximo: Boolean,
    onAbrirDetalhe: (PontoColeta) -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        // O card inteiro é clicável: abre a tela de detalhe do ponto.
        onClick = { selecionado?.let { onAbrirDetalhe(it.ponto) } },
        enabled = selecionado != null,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White, disabledContainerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
    ) {
        if (selecionado == null) {
            Text(
                "Nenhum ponto de coleta em até ${MapaViewModel.RAIO_BUSCA_KM.toInt()} km. Tente outro endereço ou cadastre um ponto.",
                modifier = Modifier.padding(20.dp),
                style = MaterialTheme.typography.bodyMedium,
                color = DoeAiCores.Cinza,
            )
            return@Card
        }

        Row(
            Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(
                Modifier.size(52.dp).background(DoeAiCores.Verde, RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Filled.Navigation, contentDescription = null, tint = Color.White)
            }

            Column(Modifier.weight(1f)) {
                val rotulo = if (ehOMaisProximo) "Rota sugerida" else "Ponto selecionado"
                Text(
                    "$rotulo • ${formatarKm(selecionado.rota.distanciaKm)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = DoeAiCores.Cinza,
                )
                Text(
                    selecionado.ponto.nome,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = DoeAiCores.VerdeEscuro,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    "${selecionado.rota.minutosDeCarro} min de carro • ${selecionado.rota.minutosAPe} min a pé",
                    style = MaterialTheme.typography.bodySmall,
                    color = DoeAiCores.Cinza,
                )
            }

            IconButton(
                onClick = { onAbrirDetalhe(selecionado.ponto) },
                modifier = Modifier.efeitoBotao().size(40.dp).background(DoeAiCores.VerdeClaro, CircleShape),
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Ver detalhes de ${selecionado.ponto.nome}",
                    tint = DoeAiCores.VerdeEscuro,
                )
            }
        }
    }
}


// ---------- Preview (não depende de banco nem de internet) ----------

@Preview(showBackground = true, heightDp = 720)
@Composable
private fun MapaConteudoPreview() {
    val exemplo = PontoNoMapa(
        ponto = PontoColeta(1, "Casa do Bem", "R. Domingos de Morais, 1200", "Roupas", Coordenada(0.0, 0.0)),
        numero = 1,
        rota = Rota(1.1, 8, 16),
        lesteMetros = -650.0,
        norteMetros = 300.0,
    )
    val outro = exemplo.copy(
        ponto = exemplo.ponto.copy(id = 2, nome = "Instituto Mãos Unidas"),
        numero = 2, lesteMetros = 600.0, norteMetros = 750.0,
    )
    MaterialTheme {
        MapaConteudo(
            estado = MapaUiState(pontos = listOf(exemplo, outro)),
            onTextoChange = {}, onBuscar = {}, onPontoClick = {}, onAbrirDetalhe = {}, onNovoPonto = {}, onMensagemExibida = {},
        )
    }
}
