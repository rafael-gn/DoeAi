package com.example.doeai.ui.notificacoes

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.doeai.ui.animacao.efeitoBotao
import com.example.doeai.ui.perfil.CabecalhoComVoltar
import com.example.doeai.ui.perfil.CartaoBranco
import com.example.doeai.ui.perfil.IconeCategoria
import com.example.doeai.ui.perfil.formatarData
import com.example.doeai.ui.theme.Medidas
import com.example.doeai.ui.theme.Paleta

/**
 * TELA DE NOTIFICAÇÕES (só aparece para conta de instituto, pelo sino do Início).
 * Lista as doações feitas para os pontos que o instituto valida.
 * "Confirmar recebimento" muda o status da doação de "Aguardando" para "Confirmado",
 * e o doador vê essa mudança no Perfil dele.
 */
@Composable
fun NotificacoesScreen(
    onVoltar: () -> Unit,
    viewModel: NotificacoesViewModel = viewModel()
) {
    val notificacoes by viewModel.notificacoes.collectAsState(initial = emptyList())

    // Doação que está esperando o "Sim, recebi" do diálogo (null = diálogo fechado)
    var confirmando by remember { mutableStateOf<Notificacao?>(null) }

    // Mostra a mensagem do ViewModel (sucesso ou erro) e avisa que já mostrou
    val snackbar = remember { SnackbarHostState() }
    LaunchedEffect(viewModel.mensagem) {
        viewModel.mensagem?.let {
            snackbar.showSnackbar(it, duration = SnackbarDuration.Long)
            viewModel.mensagemExibida()
        }
    }

    Box(Modifier.fillMaxSize()) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Paleta.Fundo)
    ) {
        CabecalhoComVoltar(titulo = "Notificações", onVoltar = onVoltar)

        if (notificacoes.isEmpty()) {
            Text(
                "Nenhuma doação esperando confirmação.\n" +
                    "Para receber notificações, edite um ponto de coleta no Mapa e marque " +
                    "\"Validar as doações deste ponto\".",
                color = Paleta.Cinza,
                modifier = Modifier.padding(Medidas.MargemTela)
            )
        }

        LazyColumn(
            contentPadding = PaddingValues(horizontal = Medidas.MargemTela, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(notificacoes, key = { it.doacao.id }) { notificacao ->
                CartaoNotificacao(
                    notificacao = notificacao,
                    onConfirmar = { confirmando = notificacao }
                )
            }
        }
    }
    SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter).padding(16.dp))
    }

    // Pergunta antes de confirmar: evita confirmar uma doação que não chegou (doação falsa)
    confirmando?.let { n ->
        AlertDialog(
            onDismissRequest = { confirmando = null },
            title = { Text("Confirmar recebimento?") },
            text = { Text("Confirme só se \"${n.doacao.titulo}\" de ${n.doacao.doadorNome} chegou em ${n.pontoNome}.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.confirmar(n.doacao.id)
                    confirmando = null
                }) { Text("Sim, recebi") }
            },
            dismissButton = {
                TextButton(onClick = { confirmando = null }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun CartaoNotificacao(notificacao: Notificacao, onConfirmar: () -> Unit) {
    val doacao = notificacao.doacao
    CartaoBranco {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconeCategoria(doacao.categoria)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        if (notificacao.pendente) "Nova doação" else "Doação confirmada",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (notificacao.pendente) Paleta.Laranja else Paleta.Verde,
                        fontWeight = FontWeight.Bold
                    )
                    Text(doacao.titulo, fontWeight = FontWeight.SemiBold, color = Paleta.Texto)
                    Text(
                        "de ${doacao.doadorNome.ifBlank { "Doador" }} • ${notificacao.pontoNome} • ${formatarData(doacao.data)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Paleta.Cinza
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            if (notificacao.pendente) {
                Button(
                    onClick = onConfirmar,
                    modifier = Modifier.efeitoBotao().fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Paleta.VerdeForte)
                ) {
                    Text("Confirmar recebimento", fontWeight = FontWeight.Bold)
                }
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = Paleta.Verde)
                    Spacer(Modifier.width(6.dp))
                    Text("Recebimento confirmado", color = Paleta.Verde, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
