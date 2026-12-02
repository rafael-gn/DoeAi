package com.example.doeai.ui.perfil

import com.example.doeai.ui.animacao.efeitoBotao
import com.example.doeai.ui.mascaras.MascaraTelefone

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

/** Tela "Editar perfil": formulário com nome, e-mail, forma de contato e telefone. */
@Composable
fun EditarPerfilScreen(
    onVoltar: () -> Unit,
    viewModel: EditarPerfilViewModel = viewModel()
) {
    val contexto = LocalContext.current   // necessário para mostrar o Toast

    // Deixa os campos verdes quando selecionados (igual ao resto do app)
    val coresDoCampo = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = CorVerde,
        focusedLabelColor = CorVerde,
        focusedLeadingIconColor = CorVerde,
        cursorColor = CorVerde
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CorFundo)
    ) {
        CabecalhoComVoltar(titulo = "Editar perfil", onVoltar = onVoltar)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()                          // sobe o conteúdo quando o teclado abre
                .verticalScroll(rememberScrollState()) // permite rolar em telas pequenas
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // As iniciais mudam enquanto o nome é digitado
            Avatar(
                nome = viewModel.nome,
                tamanho = 80.dp,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

            OutlinedTextField(
                value = viewModel.nome,
                onValueChange = { viewModel.alterarNome(it) },
                label = { Text("Nome") },
                leadingIcon = { Icon(Icons.Outlined.Person, contentDescription = null) },
                isError = viewModel.erroNome != null,
                supportingText = { viewModel.erroNome?.let { Text(it) } },
                singleLine = true,
                colors = coresDoCampo,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = viewModel.email,
                onValueChange = { viewModel.alterarEmail(it) },
                label = { Text("E-mail") },
                leadingIcon = { Icon(Icons.Outlined.Email, contentDescription = null) },
                isError = viewModel.erroEmail != null,
                supportingText = { viewModel.erroEmail?.let { Text(it) } },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                colors = coresDoCampo,
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                text = "Forma de contato",
                style = MaterialTheme.typography.bodyMedium,
                color = CorTextoCinza
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                viewModel.formasDeContato.forEach { opcao ->
                    FilterChip(modifier = Modifier.efeitoBotao(), 
                        selected = viewModel.formaContato == opcao,
                        onClick = { viewModel.alterarFormaContato(opcao) },
                        label = { Text(opcao) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CorVerdeClaro,
                            selectedLabelColor = CorVerde
                        )
                    )
                }
            }

            OutlinedTextField(
                value = viewModel.telefone,
                onValueChange = { viewModel.alterarTelefone(it) },
                label = { Text("Telefone com DDD") },
                placeholder = { Text("(11) 98765-4321") },
                leadingIcon = { Icon(Icons.Outlined.Phone, contentDescription = null) },
                isError = viewModel.erroTelefone != null,
                supportingText = { viewModel.erroTelefone?.let { Text(it) } },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                visualTransformation = MascaraTelefone,   // (11) 98765-4321
                colors = coresDoCampo,
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    // O ViewModel valida e salva; se der certo, executa este bloco
                    viewModel.salvar {
                        Toast.makeText(contexto, "Perfil atualizado!", Toast.LENGTH_SHORT).show()
                        onVoltar()
                    }
                },
                modifier = Modifier.efeitoBotao()
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CorVerde)
            ) {
                Text("Salvar alterações", fontWeight = FontWeight.SemiBold)
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}
