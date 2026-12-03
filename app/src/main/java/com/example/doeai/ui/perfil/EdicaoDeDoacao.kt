package com.example.doeai.ui.perfil

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.doeai.data.Doacao
import com.example.doeai.ui.mascaras.limitar

/** Categorias que uma doação pode ter (as mesmas do Início e da Nova doação). */
private val CATEGORIAS = listOf("Roupas", "Alimentos", "Móveis", "Outros")

/**
 * Diálogos de EDITAR e EXCLUIR uma doação, usados no Perfil e em "Ver todas".
 * @param editando doação aberta para edição (null = diálogo fechado)
 * @param excluindo doação esperando a confirmação de exclusão (null = fechado)
 */
@Composable
fun DialogosDaDoacao(
    editando: Doacao?,
    excluindo: Doacao?,
    onSalvar: (doacao: Doacao, titulo: String, categoria: String) -> Unit,
    onConfirmarExclusao: (Doacao) -> Unit,
    onFechar: () -> Unit
) {
    editando?.let { doacao -> DialogoEditar(doacao, onSalvar, onFechar) }

    excluindo?.let { doacao ->
        AlertDialog(
            onDismissRequest = onFechar,
            title = { Text("Excluir doação?") },
            text = { Text("\"${doacao.titulo}\" vai sumir do app para todos os usuários.") },
            confirmButton = {
                TextButton(onClick = { onConfirmarExclusao(doacao); onFechar() }) {
                    Text("Excluir", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton(onClick = onFechar) { Text("Cancelar") } }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DialogoEditar(
    doacao: Doacao,
    onSalvar: (Doacao, String, String) -> Unit,
    onFechar: () -> Unit
) {
    // remember(doacao.id): começa com os valores atuais da doação
    var titulo by remember(doacao.id) { mutableStateOf(doacao.titulo) }
    var categoria by remember(doacao.id) { mutableStateOf(doacao.categoria) }
    val tituloValido = titulo.isNotBlank()

    AlertDialog(
        onDismissRequest = onFechar,
        title = { Text("Editar doação") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = titulo,
                    onValueChange = { titulo = limitar(it, 60) },
                    label = { Text("Descrição do item") },
                    isError = !tituloValido,
                    supportingText = { Text(if (tituloValido) "${titulo.length}/60" else "Descreva o item") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Categoria", style = MaterialTheme.typography.bodyMedium, color = CorTextoCinza)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CATEGORIAS.forEach { opcao ->
                        FilterChip(
                            selected = categoria == opcao,
                            onClick = { categoria = opcao },
                            label = { Text(opcao) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CorVerdeClaro,
                                selectedLabelColor = CorVerde
                            )
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = tituloValido,
                onClick = { onSalvar(doacao, titulo, categoria); onFechar() }
            ) { Text("Salvar") }
        },
        dismissButton = { TextButton(onClick = onFechar) { Text("Cancelar") } }
    )
}
