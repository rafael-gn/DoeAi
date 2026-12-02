package com.example.doeai.mapa.ui.formulario

import com.example.doeai.ui.animacao.efeitoBotao

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import com.example.doeai.ui.mascaras.MascaraCnpj
import com.example.doeai.ui.mascaras.MascaraHora
import com.example.doeai.ui.mascaras.MascaraTelefone
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.doeai.mapa.ui.theme.DoeAiCores
import java.time.DayOfWeek

@Composable
fun FormularioPontoScreen(
    onFechar: () -> Unit,
    viewModel: FormularioPontoViewModel = viewModel(factory = FormularioPontoViewModel.Factory),
) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()

    // Salvou com sucesso: fecha o formulário. O mapa/detalhe se atualiza sozinho (Flow do Room).
    LaunchedEffect(estado.salvo) {
        if (estado.salvo) onFechar()
    }

    FormularioPontoConteudo(
        estado = estado,
        onVoltar = onFechar,
        onMudar = viewModel::aoMudar,
        onMudarDescricao = viewModel::aoMudarDescricao,
        onAlternarDia = viewModel::alternarDia,
        onSalvar = viewModel::salvar,
        onMensagemExibida = viewModel::mensagemExibida,
        onAlternarValidacao = viewModel::alternarValidacao,
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FormularioPontoConteudo(
    estado: FormularioUiState,
    onVoltar: () -> Unit,
    onMudar: (Campo, String) -> Unit,
    onMudarDescricao: (String) -> Unit,
    onAlternarDia: (DayOfWeek) -> Unit,
    onSalvar: () -> Unit,
    onMensagemExibida: () -> Unit,
    onAlternarValidacao: (Boolean) -> Unit = {},
) {
    val snackbar = remember { SnackbarHostState() }
    LaunchedEffect(estado.mensagem) {
        estado.mensagem?.let {
            snackbar.showSnackbar(it)
            onMensagemExibida()
        }
    }

    Box(Modifier.fillMaxSize().background(DoeAiCores.Bege)) {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .imePadding() // o teclado não cobre o campo que está sendo digitado
                .padding(horizontal = 24.dp, vertical = 16.dp),
        ) {
            IconButton(
                onClick = onVoltar,
                modifier = Modifier.efeitoBotao().size(40.dp).background(Color.White, CircleShape),
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar", tint = DoeAiCores.VerdeEscuro)
            }
            Spacer(Modifier.height(16.dp))
            Text(
                if (estado.editando) "Editar ponto de coleta" else "Novo ponto de coleta",
                style = MaterialTheme.typography.headlineMedium,
                color = DoeAiCores.VerdeEscuro,
            )
            Text(
                "A localização no mapa é encontrada pelo endereço",
                style = MaterialTheme.typography.bodySmall,
                color = DoeAiCores.Cinza,
            )

            if (estado.carregando) {
                Spacer(Modifier.height(32.dp))
                CircularProgressIndicator(Modifier.align(Alignment.CenterHorizontally), color = DoeAiCores.Verde)
                return@Column
            }

            Secao("Organização")
            CampoTexto("Nome *", estado.nome, estado.erros[Campo.NOME]) { onMudar(Campo.NOME, it) }
            // O CNPJ é conferido pelos dígitos verificadores (regra oficial da Receita Federal)
            // Travado quando a caixa está marcada (usa o CNPJ da conta) ou quando outro instituto valida o ponto
            CampoTexto(
                "CNPJ *", estado.cnpj, estado.erros[Campo.CNPJ], dica = "Ex.: 12.345.678/0001-95",
                mascara = MascaraCnpj,
                habilitado = !estado.validarDoacoes && !estado.vinculadoAOutro,
            ) {
                onMudar(Campo.CNPJ, it)
            }

            if (estado.vinculadoAOutro) {
                // Outro instituto já confirma as doações deste ponto: ninguém mais muda o CNPJ
                Text(
                    "As doações deste ponto já são validadas por outro instituto. O CNPJ não pode ser alterado.",
                    style = MaterialTheme.typography.bodySmall,
                    color = DoeAiCores.Cinza,
                )
            } else if (estado.meuCnpj.isNotBlank()) {
                // Só aparece para conta de instituto (com CNPJ vinculado no cadastro)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onAlternarValidacao(!estado.validarDoacoes) },
                ) {
                    Checkbox(
                        checked = estado.validarDoacoes,
                        onCheckedChange = onAlternarValidacao,
                        colors = CheckboxDefaults.colors(checkedColor = DoeAiCores.Verde),
                    )
                    Column {
                        Text("Validar as doações deste ponto", color = DoeAiCores.VerdeEscuro)
                        Text(
                            "Você recebe uma notificação a cada doação e confirma quando ela chegar. CNPJ da sua conta: ${estado.meuCnpj}",
                            style = MaterialTheme.typography.bodySmall,
                            color = DoeAiCores.Cinza,
                        )
                    }
                }
            }
            CampoTexto("Categoria *", estado.categoria, estado.erros[Campo.CATEGORIA], dica = "Ex.: Apoio a famílias") {
                onMudar(Campo.CATEGORIA, it)
            }
            CampoTexto("Descrição", estado.descricao, null, linhaUnica = false) { onMudarDescricao(it) }

            Secao("Endereço")
            CampoTexto("Rua e número *", estado.rua, estado.erros[Campo.RUA], dica = "Ex.: Rua França Pinto, 218") {
                onMudar(Campo.RUA, it)
            }
            CampoTexto("Bairro *", estado.bairro, estado.erros[Campo.BAIRRO], dica = "Ex.: Vila Mariana") {
                onMudar(Campo.BAIRRO, it)
            }
            CampoTexto(
                "Telefone", estado.telefone, estado.erros[Campo.TELEFONE],
                dica = "(11) 2030-4530", teclado = KeyboardType.Number, mascara = MascaraTelefone,
            ) { onMudar(Campo.TELEFONE, it) }

            Secao("Funcionamento")
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(Modifier.weight(1f)) {
                    CampoTexto("Abre *", estado.abre, estado.erros[Campo.ABRE], dica = "08:00", teclado = KeyboardType.Number, mascara = MascaraHora) { onMudar(Campo.ABRE, it) }
                }
                Box(Modifier.weight(1f)) {
                    CampoTexto("Fecha *", estado.fecha, estado.erros[Campo.FECHA], dica = "18:00", teclado = KeyboardType.Number, mascara = MascaraHora) { onMudar(Campo.FECHA, it) }
                }
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                DIAS.forEach { (dia, sigla) ->
                    FilterChip(modifier = Modifier.efeitoBotao(), 
                        selected = dia in estado.dias,
                        onClick = { onAlternarDia(dia) },
                        label = { Text(sigla) },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = Color.White,
                            selectedContainerColor = DoeAiCores.VerdeClaro,
                            selectedLabelColor = DoeAiCores.Verde,
                        ),
                    )
                }
            }
            estado.erros[Campo.DIAS]?.let { TextoDeErro(it) }

            Secao("O que recebem")
            CampoTexto(
                "Itens aceitos *", estado.itens, estado.erros[Campo.ITENS],
                dica = "Separe por vírgula: Roupas, Alimentos, Higiene",
            ) { onMudar(Campo.ITENS, it) }

            Spacer(Modifier.height(24.dp))
            Button(
                onClick = onSalvar,
                enabled = !estado.salvando,
                modifier = Modifier.efeitoBotao().fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = DoeAiCores.Verde),
            ) {
                if (estado.salvando) {
                    CircularProgressIndicator(Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                    Spacer(Modifier.width(10.dp))
                    Text("Localizando endereço…")
                } else {
                    Text(if (estado.editando) "Salvar alterações" else "Cadastrar ponto", style = MaterialTheme.typography.titleSmall)
                }
            }
            Spacer(Modifier.height(24.dp))
        }
        SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter).padding(16.dp))
    }
}

private val DIAS = listOf(
    DayOfWeek.MONDAY to "Seg", DayOfWeek.TUESDAY to "Ter", DayOfWeek.WEDNESDAY to "Qua",
    DayOfWeek.THURSDAY to "Qui", DayOfWeek.FRIDAY to "Sex", DayOfWeek.SATURDAY to "Sáb",
    DayOfWeek.SUNDAY to "Dom",
)

@Composable
private fun Secao(titulo: String) {
    Spacer(Modifier.height(24.dp))
    Text(titulo, style = MaterialTheme.typography.titleMedium, color = DoeAiCores.VerdeEscuro)
    Spacer(Modifier.height(8.dp))
}

@Composable
private fun CampoTexto(
    rotulo: String,
    valor: String,
    erro: String?,
    dica: String? = null,
    linhaUnica: Boolean = true,
    teclado: KeyboardType = KeyboardType.Text,
    habilitado: Boolean = true,
    mascara: VisualTransformation = VisualTransformation.None,   // ex.: MascaraCnpj, MascaraHora
    onValorChange: (String) -> Unit,
) {
    OutlinedTextField(
        value = valor,
        onValueChange = onValorChange,
        enabled = habilitado,
        visualTransformation = mascara,
        label = { Text(rotulo) },
        placeholder = if (dica != null) { { Text(dica, color = DoeAiCores.Cinza) } } else null,
        isError = erro != null,
        supportingText = if (erro != null) { { Text(erro) } } else null,
        singleLine = linhaUnica,
        minLines = if (linhaUnica) 1 else 3,
        keyboardOptions = KeyboardOptions(keyboardType = teclado),
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            errorContainerColor = Color.White,
            focusedBorderColor = DoeAiCores.Verde,
            unfocusedBorderColor = DoeAiCores.Borda,
            focusedLabelColor = DoeAiCores.Verde,
            cursorColor = DoeAiCores.Verde,
            errorBorderColor = DoeAiCores.Erro,
            errorLabelColor = DoeAiCores.Erro,
            errorSupportingTextColor = DoeAiCores.Erro,
        ),
        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
    )
}

@Composable
private fun TextoDeErro(texto: String) {
    Text(texto, style = MaterialTheme.typography.bodySmall, color = DoeAiCores.Erro, modifier = Modifier.padding(start = 4.dp))
}

@Preview(showBackground = true, heightDp = 1200)
@Composable
private fun FormularioPreview() {
    MaterialTheme {
        FormularioPontoConteudo(
            estado = FormularioUiState(nome = "Casa do Bem", erros = mapOf(Campo.RUA to "Informe a rua e o número")),
            onVoltar = {}, onMudar = { _, _ -> }, onMudarDescricao = {}, onAlternarDia = {},
            onSalvar = {}, onMensagemExibida = {},
        )
    }
}
