package com.example.doeai.ui.conta

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.doeai.ui.animacao.efeitoBotao
import com.example.doeai.ui.mascaras.MascaraCnpj
import androidx.compose.ui.text.input.KeyboardCapitalization
import com.example.doeai.ui.theme.Medidas
import com.example.doeai.ui.theme.Paleta

/**
 * TELA DE LOGIN: entrar ou criar conta com e-mail e senha (Firebase Authentication).
 * onEntrou: chamado quando o login deu certo (o app abre o Início).
 */
@Composable
fun LoginScreen(
    onEntrou: () -> Unit,
    viewModel: LoginViewModel = viewModel()
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Paleta.Fundo)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Medidas.MargemTela, vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Logo
        Box(
            modifier = Modifier
                .size(72.dp)
                .background(Paleta.VerdeForte, RoundedCornerShape(22.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Filled.Favorite, contentDescription = null, tint = Paleta.Branco, modifier = Modifier.size(40.dp))
        }
        Text("DoeAí", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = Paleta.VerdeTitulo)
        Text(
            if (viewModel.criandoConta) "Crie sua conta para doar e receber" else "Entre na sua conta",
            color = Paleta.Cinza
        )

        Spacer(Modifier.height(8.dp))

        // Nome só aparece ao criar conta
        if (viewModel.criandoConta) {
            OutlinedTextField(
                value = viewModel.nome,
                onValueChange = viewModel::alterarNome,
                label = { Text("Nome") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }

        OutlinedTextField(
            value = viewModel.email,
            onValueChange = viewModel::alterarEmail,
            label = { Text("E-mail") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = viewModel.senha,
            onValueChange = viewModel::alterarSenha,
            label = { Text("Senha") },
            singleLine = true,
            // Mostra bolinhas no lugar das letras
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            supportingText = if (viewModel.criandoConta) ({ Text("Mínimo de 6 caracteres") }) else null,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )

        // CNPJ (opcional) só aparece ao criar conta: identifica se é uma pessoa ou um instituto
        if (viewModel.criandoConta) {
            OutlinedTextField(
                value = viewModel.cnpj,
                onValueChange = viewModel::alterarCnpj,
                label = { Text("CNPJ (opcional)") },
                placeholder = { Text("00.000.000/0000-00") },
                singleLine = true,
                visualTransformation = MascaraCnpj,   // mostra 11.222.333/0001-81
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                supportingText = { Text("Preencha só se você representa um instituto que recebe doações") },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Erro de validação ou do Firebase (ex.: "Senha incorreta")
        viewModel.erro?.let { mensagem ->
            Text(mensagem, color = MaterialTheme.colorScheme.error, fontSize = 13.sp, modifier = Modifier.fillMaxWidth())
        }

        Button(
            onClick = { viewModel.confirmar(aoEntrar = onEntrou) },
            modifier = Modifier.efeitoBotao().fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Paleta.VerdeForte)
        ) {
            if (viewModel.carregando) {
                CircularProgressIndicator(color = Paleta.Branco, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
            } else {
                Text(if (viewModel.criandoConta) "Criar conta" else "Entrar", fontWeight = FontWeight.Bold)
            }
        }

        TextButton(modifier = Modifier.efeitoBotao(), onClick = viewModel::trocarModo) {
            Text(
                if (viewModel.criandoConta) "Já tenho conta. Entrar" else "Ainda não tenho conta. Criar conta",
                color = Paleta.VerdeForte,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
