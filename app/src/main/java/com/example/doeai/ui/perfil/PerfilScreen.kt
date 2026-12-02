package com.example.doeai.ui.perfil

import com.example.doeai.ui.animacao.efeitoBotao

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Business
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.doeai.data.Doacao
import com.example.doeai.data.Usuario
import com.example.doeai.ui.theme.Medidas
import com.example.doeai.ui.theme.TituloTela

/**
 * Tela "Meu perfil".
 * Ela não navega sozinha: só avisa (onEditarClick / onVerTodasClick) e o NavHost decide.
 */
@Composable
fun PerfilScreen(
    onEditarClick: () -> Unit,
    onVerTodasClick: () -> Unit,
    onSairClick: () -> Unit = {},
    viewModel: PerfilViewModel = viewModel()
) {
    // collectAsState transforma o Flow em estado do Compose.
    // Começa como null (ainda carregando) e muda quando o Room responde.
    val usuario = viewModel.usuario.collectAsState(initial = null).value
    val doacoes = viewModel.doacoes.collectAsState(initial = null).value

    // Doação aberta no diálogo de editar / de excluir (null = nenhum diálogo)
    var editando by remember { mutableStateOf<Doacao?>(null) }
    var excluindo by remember { mutableStateOf<Doacao?>(null) }

    if (usuario == null || doacoes == null) {
        Carregando()
    } else {
        PerfilConteudo(
            usuario = usuario,
            doacoes = doacoes,
            onEditarClick = onEditarClick,
            onVerTodasClick = onVerTodasClick,
            onSairClick = onSairClick,
            onEditarDoacao = { editando = it },
            onExcluirDoacao = { excluindo = it }
        )
    }

    DialogosDaDoacao(
        editando = editando,
        excluindo = excluindo,
        onSalvar = viewModel::editarDoacao,
        onConfirmarExclusao = viewModel::excluirDoacao,
        onFechar = { editando = null; excluindo = null }
    )
}

/** O desenho da tela. Recebe os dados prontos, por isso dá para usar no @Preview. */
@Composable
fun PerfilConteudo(
    usuario: Usuario,
    doacoes: List<Doacao>,
    onEditarClick: () -> Unit,
    onVerTodasClick: () -> Unit,
    onSairClick: () -> Unit = {},
    onEditarDoacao: ((Doacao) -> Unit)? = null,
    onExcluirDoacao: ((Doacao) -> Unit)? = null
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CorFundo)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Medidas.MargemTela, vertical = Medidas.TopoTela),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1) Título
        TituloTela("Meu perfil", "Sua jornada de impacto")

        // 2) Cartão com avatar, nome e botão Editar
        CartaoBranco {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Avatar(nome = usuario.nome)
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = usuario.nome,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = CorTexto
                    )
                    Text(
                        text = "Membro desde ${formatarMesAno(usuario.membroDesde)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = CorTextoCinza
                    )
                }
                FilledTonalButton(modifier = Modifier.efeitoBotao(), 
                    onClick = onEditarClick,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = CorVerdeClaro,
                        contentColor = CorVerde
                    )
                ) {
                    Text("Editar", fontWeight = FontWeight.SemiBold)
                }
            }
        }

        // 3) Informações pessoais
        Text(
            text = "Informações pessoais",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = CorTexto
        )
        CartaoBranco {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                LinhaInformacao(Icons.Outlined.Person, "Nome", usuario.nome)
                LinhaInformacao(Icons.Outlined.Email, "E-mail", usuario.email)
                LinhaInformacao(
                    Icons.Outlined.Phone,
                    "Forma de contato",
                    "${usuario.formaContato} • ${usuario.telefone}"
                )
                // Conta de instituto: mostra o CNPJ vinculado no cadastro
                if (usuario.ehInstituto) {
                    LinhaInformacao(Icons.Outlined.Business, "Instituto • CNPJ", usuario.cnpj)
                }
            }
        }

        // 4) Últimas 3 doações + link "Ver todas"
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "Doações realizadas",
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = CorTexto
            )
            TextButton(modifier = Modifier.efeitoBotao(), onClick = onVerTodasClick) {
                // Total de doações ao lado do "Ver todas"
                Text("Ver todas (${doacoes.size})", color = CorVerde, fontWeight = FontWeight.SemiBold)
            }
        }
        CartaoBranco {
            if (doacoes.isEmpty()) {
                Text(
                    text = "Você ainda não fez nenhuma doação.",
                    modifier = Modifier.padding(16.dp),
                    color = CorTextoCinza
                )
            } else {
                doacoes.take(3).forEachIndexed { posicao, doacao ->
                    if (posicao > 0) HorizontalDivider(color = CorBorda)
                    DoacaoItem(doacao, onEditar = onEditarDoacao, onExcluir = onExcluirDoacao)
                }
            }
        }

        // 5) Sair da conta (volta para a tela de login)
        OutlinedButton(
            onClick = onSairClick,
            modifier = Modifier.efeitoBotao().fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, CorBorda)
        ) {
            Icon(Icons.AutoMirrored.Outlined.Logout, contentDescription = null, tint = CorTexto)
            Spacer(Modifier.width(8.dp))
            Text("Sair da conta", color = CorTexto, fontWeight = FontWeight.SemiBold)
        }

        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun LinhaInformacao(icone: ImageVector, rotulo: String, valor: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(CorVerdeClaro, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icone,
                contentDescription = null,
                tint = CorVerde,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(Modifier.width(12.dp))
        Column {
            Text(
                text = rotulo,
                style = MaterialTheme.typography.bodySmall,
                color = CorTextoCinza
            )
            Text(
                text = valor,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = CorTexto
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PerfilPreview() {
    PerfilConteudo(
        usuario = usuarioDeExemplo,
        doacoes = doacoesDeExemplo,
        onEditarClick = {},
        onVerTodasClick = {}
    )
}
