package com.example.doeai.mapa.ui.detalhe

import com.example.doeai.ui.animacao.efeitoBotao

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.VolunteerActivism
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.doeai.mapa.domain.Coordenada
import com.example.doeai.mapa.domain.PontoColeta
import com.example.doeai.mapa.domain.Rota
import com.example.doeai.mapa.domain.StatusHorario
import com.example.doeai.mapa.ui.abrirDiscador
import com.example.doeai.mapa.ui.abrirRotaAPe
import com.example.doeai.mapa.ui.formatarKm
import com.example.doeai.mapa.ui.mapa.Enquadramento
import com.example.doeai.mapa.ui.mapa.MapaDesenhado
import com.example.doeai.mapa.ui.mostrarNoMapa
import com.example.doeai.mapa.ui.theme.DoeAiCores

/** Tela com estado: conecta o ViewModel às ações que abrem outros apps. */
@Composable
fun DetalheScreen(
    onVoltar: () -> Unit,
    onAbrirOutroPonto: (Long) -> Unit,
    onEditar: (Long) -> Unit,
    viewModel: DetalheViewModel = viewModel(factory = DetalheViewModel.Factory),
) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()
    val contexto = LocalContext.current
    val semApp = "Nenhum aplicativo compatível encontrado no aparelho."

    // Depois de excluir, volta para o mapa.
    LaunchedEffect(estado.excluido) {
        if (estado.excluido) onVoltar()
    }

    DetalheConteudo(
        estado = estado,
        onVoltar = onVoltar,
        onEnderecoClick = { p ->
            if (!mostrarNoMapa(contexto, p.coordenada, p.nome)) viewModel.mostrarMensagem(semApp)
        },
        onTelefoneClick = { p ->
            if (!abrirDiscador(contexto, p.telefone)) viewModel.mostrarMensagem(semApp)
        },
        onIniciarRota = { p ->
            if (!abrirRotaAPe(contexto, p.coordenada)) viewModel.mostrarMensagem(semApp)
        },
        onAlternarMapa = viewModel::alternarMapa,
        onPontoDoMapaClick = { id -> if (id != estado.ponto?.id) onAbrirOutroPonto(id) },
        onAbrirDoacao = viewModel::abrirDialogoDoacao,
        onFecharDoacao = viewModel::fecharDialogoDoacao,
        onConfirmarDoacao = viewModel::registrarDoacao,
        onEditar = { estado.ponto?.let { onEditar(it.id) } },
        onPedirExclusao = viewModel::pedirExclusao,
        onCancelarExclusao = viewModel::cancelarExclusao,
        onConfirmarExclusao = viewModel::excluirPonto,
        onMensagemExibida = viewModel::mensagemExibida,
    )
}

@Composable
fun DetalheConteudo(
    estado: DetalheUiState,
    onVoltar: () -> Unit,
    onEnderecoClick: (PontoColeta) -> Unit,
    onTelefoneClick: (PontoColeta) -> Unit,
    onIniciarRota: (PontoColeta) -> Unit,
    onAlternarMapa: () -> Unit,
    onPontoDoMapaClick: (Long) -> Unit,
    onAbrirDoacao: () -> Unit,
    onFecharDoacao: () -> Unit,
    onConfirmarDoacao: (Set<String>, String) -> Unit,
    onEditar: () -> Unit,
    onPedirExclusao: () -> Unit,
    onCancelarExclusao: () -> Unit,
    onConfirmarExclusao: () -> Unit,
    onMensagemExibida: () -> Unit,
) {
    val snackbar = remember { SnackbarHostState() }
    LaunchedEffect(estado.mensagem) {
        estado.mensagem?.let {
            snackbar.showSnackbar(it)
            onMensagemExibida()
        }
    }

    Box(Modifier.fillMaxSize().background(DoeAiCores.Bege)) {
        val ponto = estado.ponto
        when {
            estado.carregando ->
                CircularProgressIndicator(Modifier.align(Alignment.Center), color = DoeAiCores.Verde)

            estado.naoEncontrado || ponto == null ->
                PontoNaoEncontrado(onVoltar, Modifier.align(Alignment.Center))

            else -> {
                ConteudoDoPonto(
                    ponto = ponto,
                    estado = estado,
                    onVoltar = onVoltar,
                    onEnderecoClick = { onEnderecoClick(ponto) },
                    onTelefoneClick = { onTelefoneClick(ponto) },
                    onIniciarRota = { onIniciarRota(ponto) },
                    onAlternarMapa = onAlternarMapa,
                    onPontoDoMapaClick = onPontoDoMapaClick,
                    onEditar = onEditar,
                    onExcluir = onPedirExclusao,
                )
                FloatingActionButton(
                    onClick = onAbrirDoacao,
                    modifier = Modifier.efeitoBotao().align(Alignment.BottomEnd).padding(20.dp),
                    shape = CircleShape,
                    containerColor = DoeAiCores.Laranja,
                    contentColor = Color.White,
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Registrar doação")
                }
                if (estado.confirmandoExclusao) {
                    AlertDialog(
                        onDismissRequest = onCancelarExclusao,
                        containerColor = Color.White,
                        title = { Text("Excluir ponto de coleta?", color = DoeAiCores.VerdeEscuro) },
                        text = { Text("\"${ponto.nome}\" e as doações registradas para ele serão apagados. Isso não pode ser desfeito.") },
                        confirmButton = {
                            TextButton(modifier = Modifier.efeitoBotao(), onClick = onConfirmarExclusao) { Text("Excluir", color = DoeAiCores.Erro) }
                        },
                        dismissButton = {
                            TextButton(modifier = Modifier.efeitoBotao(), onClick = onCancelarExclusao) { Text("Cancelar", color = DoeAiCores.Cinza) }
                        },
                    )
                }
                if (estado.dialogoDoacaoAberto) {
                    DialogoDoacao(
                        ponto = ponto,
                        salvando = estado.salvandoDoacao,
                        onFechar = onFecharDoacao,
                        onConfirmar = onConfirmarDoacao,
                    )
                }
            }
        }
        SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter).padding(bottom = 88.dp))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ConteudoDoPonto(
    ponto: PontoColeta,
    estado: DetalheUiState,
    onVoltar: () -> Unit,
    onEnderecoClick: () -> Unit,
    onTelefoneClick: () -> Unit,
    onIniciarRota: () -> Unit,
    onAlternarMapa: () -> Unit,
    onPontoDoMapaClick: (Long) -> Unit,
    onEditar: () -> Unit,
    onExcluir: () -> Unit,
) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Capa(
            verificado = ponto.verificado,
            onVoltar = onVoltar,
            onEditar = onEditar,
            onExcluir = onExcluir,
        )

        Column(Modifier.padding(horizontal = 20.dp, vertical = 20.dp)) {
            Text(
                ponto.categoria.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                letterSpacing = 1.sp,
                fontWeight = FontWeight.SemiBold,
                color = DoeAiCores.Verde,
            )
            Spacer(Modifier.height(6.dp))
            Text(ponto.nome, style = MaterialTheme.typography.headlineMedium, color = DoeAiCores.VerdeEscuro)
            if (ponto.descricao.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(ponto.descricao, style = MaterialTheme.typography.bodyMedium, color = DoeAiCores.Cinza)
            }

            Spacer(Modifier.height(20.dp))
            CartaoDeInformacoes(ponto, estado.horario, onEnderecoClick, onTelefoneClick)

            if (ponto.itensAceitos.isNotEmpty()) {
                Spacer(Modifier.height(24.dp))
                Text("O que recebem", style = MaterialTheme.typography.titleMedium, color = DoeAiCores.VerdeEscuro)
                Spacer(Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ponto.itensAceitos.forEach { item ->
                        Surface(shape = RoundedCornerShape(50), color = DoeAiCores.VerdeClaro) {
                            Text(
                                item,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                style = MaterialTheme.typography.labelMedium,
                                color = DoeAiCores.Verde,
                            )
                        }
                    }
                }
            }
            if (estado.doacoesRegistradas > 0) {
                Spacer(Modifier.height(10.dp))
                val n = estado.doacoesRegistradas
                Text(
                    "Você registrou $n ${if (n == 1) "doação" else "doações"} para este ponto.",
                    style = MaterialTheme.typography.bodySmall,
                    color = DoeAiCores.Laranja,
                )
            }

            estado.rota?.let { rota ->
                Spacer(Modifier.height(24.dp))
                CartaoDoMiniMapa(
                    ponto = ponto,
                    rota = rota,
                    estado = estado,
                    onAlternarMapa = onAlternarMapa,
                    onPontoClick = onPontoDoMapaClick,
                    onAbrirMapa = onEnderecoClick,
                )
            }

            Spacer(Modifier.height(20.dp))
            Button(
                onClick = onIniciarRota,
                modifier = Modifier.efeitoBotao().fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = DoeAiCores.Verde),
            ) {
                Icon(Icons.Filled.Navigation, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Iniciar rota", style = MaterialTheme.typography.titleSmall)
            }
            // Espaço para o botão "+" não cobrir o fim do conteúdo.
            Spacer(Modifier.height(80.dp))
        }
    }
}

/** Topo colorido no lugar da foto, com voltar, selo de verificação e menu (só pontos do usuário). */
@Composable
private fun Capa(
    verificado: Boolean,
    onVoltar: () -> Unit,
    onEditar: () -> Unit,
    onExcluir: () -> Unit,
) {
    Box(
        Modifier
            .fillMaxWidth()
            .height(200.dp)
            .background(Brush.linearGradient(listOf(DoeAiCores.Verde, DoeAiCores.VerdeEscuro))),
    ) {
        Icon(
            Icons.Outlined.VolunteerActivism,
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.18f),
            modifier = Modifier.size(150.dp).align(Alignment.Center),
        )
        IconButton(
            onClick = onVoltar,
            modifier = Modifier.efeitoBotao()
                .padding(16.dp)
                .size(40.dp)
                .background(Color.White, CircleShape)
                .align(Alignment.TopStart),
        ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar", tint = DoeAiCores.VerdeEscuro)
        }
        // Menu "⋮": qualquer usuário logado pode editar ou excluir um ponto de coleta
        var menuAberto by remember { mutableStateOf(false) }
        Box(Modifier.align(Alignment.TopEnd).padding(16.dp)) {
            IconButton(
                onClick = { menuAberto = true },
                modifier = Modifier.efeitoBotao().size(40.dp).background(Color.White, CircleShape),
            ) {
                Icon(Icons.Filled.MoreVert, contentDescription = "Mais opções", tint = DoeAiCores.VerdeEscuro)
            }
            DropdownMenu(
                expanded = menuAberto,
                onDismissRequest = { menuAberto = false },
                containerColor = Color.White,
            ) {
                DropdownMenuItem(
                    text = { Text("Editar") },
                    leadingIcon = { Icon(Icons.Outlined.Edit, contentDescription = null) },
                    onClick = { menuAberto = false; onEditar() },
                )
                DropdownMenuItem(
                    text = { Text("Excluir", color = DoeAiCores.Erro) },
                    leadingIcon = { Icon(Icons.Outlined.Delete, contentDescription = null, tint = DoeAiCores.Erro) },
                    onClick = { menuAberto = false; onExcluir() },
                )
            }
        }
        if (verificado) {
            Row(
                Modifier
                    .padding(16.dp)
                    .align(Alignment.BottomEnd)
                    .background(Color.White, RoundedCornerShape(50))
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Filled.Verified, contentDescription = null, tint = DoeAiCores.Verde, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(4.dp))
                Text("Organização verificada", style = MaterialTheme.typography.labelSmall, color = DoeAiCores.VerdeEscuro)
            }
        }
    }
}

@Composable
private fun CartaoDeInformacoes(
    ponto: PontoColeta,
    horario: StatusHorario?,
    onEnderecoClick: () -> Unit,
    onTelefoneClick: () -> Unit,
) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .border(1.dp, DoeAiCores.Borda, RoundedCornerShape(16.dp)),
    ) {
        LinhaDeInformacao(Icons.Outlined.LocationOn, "Endereço", ponto.endereco, onClick = onEnderecoClick)
        HorizontalDivider(color = DoeAiCores.Borda, modifier = Modifier.padding(horizontal = 16.dp))
        LinhaDeInformacao(
            Icons.Outlined.Schedule,
            "Horário",
            horario?.texto ?: "—",
            corDoValor = if (horario?.aberto == true) DoeAiCores.VerdeEscuro else DoeAiCores.Laranja,
        )
        if (ponto.cnpj.isNotBlank()) {
            HorizontalDivider(color = DoeAiCores.Borda, modifier = Modifier.padding(horizontal = 16.dp))
            LinhaDeInformacao(Icons.Outlined.Badge, "CNPJ", ponto.cnpj)
        }
        if (ponto.validaDoacoes) {
            // O instituto deste CNPJ confirma cada doação recebida (evita doação falsa)
            HorizontalDivider(color = DoeAiCores.Borda, modifier = Modifier.padding(horizontal = 16.dp))
            LinhaDeInformacao(Icons.Outlined.VerifiedUser, "Doações", "Confirmadas pelo instituto ao chegarem")
        }
        if (ponto.telefone.isNotBlank()) {
            HorizontalDivider(color = DoeAiCores.Borda, modifier = Modifier.padding(horizontal = 16.dp))
            LinhaDeInformacao(
                Icons.Outlined.Phone,
                "Contato",
                ponto.telefone,
                onClick = onTelefoneClick,
            )
        }
    }
}

@Composable
private fun LinhaDeInformacao(
    icone: ImageVector,
    rotulo: String,
    valor: String,
    corDoValor: Color = DoeAiCores.VerdeEscuro,
    onClick: (() -> Unit)? = null,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.efeitoBotao().clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icone, contentDescription = null, tint = DoeAiCores.Verde, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(14.dp))
        Column {
            Text(rotulo, style = MaterialTheme.typography.labelSmall, color = DoeAiCores.Cinza)
            Text(valor, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium, color = corDoValor)
        }
    }
}

@Composable
private fun CartaoDoMiniMapa(
    ponto: PontoColeta,
    rota: Rota,
    estado: DetalheUiState,
    onAlternarMapa: () -> Unit,
    onPontoClick: (Long) -> Unit,
    onAbrirMapa: () -> Unit,
) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .border(1.dp, DoeAiCores.Borda, RoundedCornerShape(16.dp)),
    ) {
        Row(Modifier.padding(start = 16.dp, end = 4.dp, top = 8.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Rota a pé da sua localização", style = MaterialTheme.typography.labelSmall, color = DoeAiCores.Cinza)
                Text(
                    "${formatarKm(rota.distanciaKm)} • cerca de ${rota.minutosAPe} min",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = DoeAiCores.VerdeEscuro,
                )
            }
            TextButton(modifier = Modifier.efeitoBotao(), onClick = onAlternarMapa) {
                Text(if (estado.mapaVisivel) "Ocultar" else "Mostrar", color = DoeAiCores.VerdeEscuro)
            }
        }
        AnimatedVisibility(visible = estado.mapaVisivel) {
            MapaDesenhado(
                pontos = estado.pontosNoMapa,
                selecionadoId = ponto.id,
                onPontoClick = onPontoClick,
                onMapaClick = onAbrirMapa, // toque no mapa abre a localização real no app de mapas
                // Ajusta o zoom para o ponto sempre caber no mini mapa.
                enquadramento = Enquadramento(
                    raioVisivelMetros = maxOf(800.0, rota.distanciaKm * 1000 * 1.4),
                    centroVertical = 0.5f,
                ),
                modifier = Modifier.fillMaxWidth().height(200.dp),
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DialogoDoacao(
    ponto: PontoColeta,
    salvando: Boolean,
    onFechar: () -> Unit,
    onConfirmar: (Set<String>, String) -> Unit,
) {
    // Estado só do formulário: vive enquanto o diálogo estiver aberto.
    var selecionados by remember { mutableStateOf(setOf<String>()) }
    var observacao by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onFechar,
        containerColor = Color.White,
        title = { Text("Registrar doação", color = DoeAiCores.VerdeEscuro) },
        text = {
            Column {
                Text(
                    "O que você vai levar até ${ponto.nome}?",
                    style = MaterialTheme.typography.bodyMedium,
                    color = DoeAiCores.Cinza,
                )
                Spacer(Modifier.height(12.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ponto.itensAceitos.forEach { item ->
                        val marcado = item in selecionados
                        FilterChip(modifier = Modifier.efeitoBotao(), 
                            selected = marcado,
                            onClick = { selecionados = if (marcado) selecionados - item else selecionados + item },
                            label = { Text(item) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = DoeAiCores.VerdeClaro,
                                selectedLabelColor = DoeAiCores.Verde,
                            ),
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = observacao,
                    onValueChange = { if (it.length <= LIMITE_OBSERVACAO) observacao = it },
                    label = { Text("Observação (opcional)") },
                    supportingText = { Text("${observacao.length}/$LIMITE_OBSERVACAO") },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            TextButton(modifier = Modifier.efeitoBotao(), 
                onClick = { onConfirmar(selecionados, observacao) },
                enabled = selecionados.isNotEmpty() && !salvando,
            ) { Text("Registrar", color = if (selecionados.isNotEmpty()) DoeAiCores.Verde else DoeAiCores.Cinza) }
        },
        dismissButton = {
            TextButton(modifier = Modifier.efeitoBotao(), onClick = onFechar) { Text("Cancelar", color = DoeAiCores.Cinza) }
        },
    )
}

private const val LIMITE_OBSERVACAO = 200

@Composable
private fun PontoNaoEncontrado(onVoltar: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("Ponto de coleta não encontrado.", style = MaterialTheme.typography.titleMedium, color = DoeAiCores.VerdeEscuro)
        Spacer(Modifier.height(12.dp))
        Button(modifier = Modifier.efeitoBotao(), onClick = onVoltar, colors = ButtonDefaults.buttonColors(containerColor = DoeAiCores.Verde)) {
            Text("Voltar ao mapa")
        }
    }
}

// ---------- Preview ----------

@Preview(showBackground = true, heightDp = 1100)
@Composable
private fun DetalhePreview() {
    val ponto = PontoColeta(
        id = 1, nome = "Casa do Bem", endereco = "Rua França Pinto, 218 · Vila Mariana",
        categoria = "Apoio a famílias", coordenada = Coordenada(0.0, 0.0),
        descricao = "Rede comunitária que acolhe famílias e redistribui roupas, alimentos e itens essenciais em toda a região.",
        telefone = "(11) 2030-4530", itensAceitos = listOf("Roupas", "Alimentos", "Higiene"), verificado = true,
    )
    MaterialTheme {
        DetalheConteudo(
            estado = DetalheUiState(
                carregando = false,
                ponto = ponto,
                rota = Rota(1.1, 8, 16),
                horario = StatusHorario(true, "Hoje, até 18h"),
                doacoesRegistradas = 1,
            ),
            onVoltar = {}, onEnderecoClick = {}, onTelefoneClick = {}, onIniciarRota = {},
            onAlternarMapa = {}, onPontoDoMapaClick = {}, onAbrirDoacao = {}, onFecharDoacao = {},
            onConfirmarDoacao = { _, _ -> }, onEditar = {}, onPedirExclusao = {},
            onCancelarExclusao = {}, onConfirmarExclusao = {}, onMensagemExibida = {},
        )
    }
}
