// Libera o uso de componentes do Material 3 que ainda podem estar marcados como "experimentais"
@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.example.doeai.ui.novadoacao

import com.example.doeai.ui.animacao.efeitoBotao

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.doeai.mapa.domain.PontoColeta
import com.example.doeai.ui.perfil.CorBorda
import com.example.doeai.ui.theme.Medidas
import com.example.doeai.ui.theme.TituloTela
import com.example.doeai.ui.perfil.CorFundo
import com.example.doeai.ui.perfil.CorMenta
import com.example.doeai.ui.perfil.CorTexto
import com.example.doeai.ui.perfil.CorTextoCinza
import com.example.doeai.ui.perfil.CorVerde

// Fundo bege dos campos (cor do Figma da Nova doação)
private val CorFundoCampo = Color(0xFFF6F2EA)

// TELA NOVA DOAÇÃO
// onVoltar: seta do topo. onConcluir: chamado depois que a doação foi salva no banco.
@Composable
fun NovaDoacaoScreen(
    onVoltar: () -> Unit,
    onConcluir: () -> Unit,
    viewModel: NovaDoacaoViewModel = viewModel()
) {
    val itens = viewModel.itens

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CorFundo)
            .verticalScroll(rememberScrollState()) // permite rolar quando há muitos itens
            .padding(horizontal = Medidas.MargemTela, vertical = Medidas.TopoTela),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Cabecalho(onVoltar = onVoltar)

        CardInformativo()

        // Ponto de coleta onde a doação será entregue (lista com os pontos cadastrados no Mapa)
        val pontos by viewModel.pontos.collectAsState()
        SeletorPonto(
            pontos = pontos,
            selecionado = viewModel.pontoEscolhido,
            erro = viewModel.mostrarErros && viewModel.pontoEscolhido == null,
            onSelecionar = { viewModel.escolherPonto(it) }
        )

        // Um card para cada item da lista
        itens.forEachIndexed { index, item ->
            key(item.id) {
                CardItem(
                    numero = index + 1,
                    item = item,
                    mostrarErros = viewModel.mostrarErros,
                    podeRemover = itens.size > 1,
                    onMaterialChange = { viewModel.alterarMaterial(item.id, it) },
                    onDescricaoChange = { viewModel.alterarDescricao(item.id, it) },
                    onFotoEscolhida = { viewModel.alterarFoto(item.id, it) },
                    onRemover = { viewModel.removerItem(item.id) }
                )
            }
        }

        OutlinedButton(
            onClick = { viewModel.adicionarItem() },
            modifier = Modifier.efeitoBotao().fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, CorVerde.copy(alpha = 0.4f))
        ) {
            Icon(Icons.Filled.Add, contentDescription = null, tint = CorVerde)
            Spacer(Modifier.width(8.dp))
            Text("Adicionar mais um item", color = CorVerde, fontWeight = FontWeight.SemiBold)
        }

        Button(
            // Só salva se a validação passar; senão os erros aparecem nos campos
            onClick = { viewModel.salvar(aoTerminar = onConcluir) },
            modifier = Modifier.efeitoBotao().fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = CorVerde)
        ) {
            if (viewModel.salvando) {
                CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
            } else {
                val palavra = if (itens.size == 1) "item" else "itens"
                Text("Continuar com ${itens.size} $palavra", fontWeight = FontWeight.Bold)
                Spacer(Modifier.width(8.dp))
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
            }
        }

        Spacer(Modifier.height(8.dp))
    }
}

// Botão de voltar + título + subtítulo
@Composable
private fun Cabecalho(onVoltar: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(modifier = Modifier.efeitoBotao().size(44.dp),
            onClick = onVoltar,
            colors = IconButtonDefaults.iconButtonColors(containerColor = Color.White)
        ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar", tint = CorTexto)
        }
        Spacer(Modifier.width(12.dp))
        TituloTela("Nova doação", "Conte o que você quer compartilhar")
    }
}

// Card verde claro "Cada item faz diferença"
@Composable
private fun CardInformativo() {
    Card(
        colors = CardDefaults.cardColors(containerColor = CorMenta),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(CorVerde, RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Outlined.FavoriteBorder, contentDescription = null, tint = Color.White)
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text("Cada item faz diferença.", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = CorTexto)
                Text(
                    "Preencha os dados para encontrarmos o melhor destino para sua doação.",
                    fontSize = 12.sp,
                    color = CorTextoCinza
                )
            }
        }
    }
}

// Card de UM item: material, descrição e foto
@Composable
private fun CardItem(
    numero: Int,
    item: ItemDoacao,
    mostrarErros: Boolean,
    podeRemover: Boolean,
    onMaterialChange: (String) -> Unit,
    onDescricaoChange: (String) -> Unit,
    onFotoEscolhida: (String) -> Unit,
    onRemover: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Título "1  Item 1" (+ X para remover, se houver mais de um item)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .background(CorVerde, RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("$numero", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
                Spacer(Modifier.width(10.dp))
                Text("Item $numero", fontSize = 18.sp, color = CorTexto, modifier = Modifier.weight(1f))
                if (podeRemover) {
                    IconButton(modifier = Modifier.efeitoBotao(), onClick = onRemover) {
                        Icon(Icons.Filled.Close, contentDescription = "Remover item", tint = CorTextoCinza)
                    }
                }
            }

            Text("Material doado", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = CorTexto)
            SeletorMaterial(
                selecionado = item.material,
                erro = mostrarErros && item.material.isBlank(),
                onSelecionar = onMaterialChange
            )

            Spacer(Modifier.height(4.dp))
            Text("Descrição do item", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = CorTexto)
            val erroDescricao = mostrarErros && item.descricao.isBlank()
            OutlinedTextField(
                value = item.descricao,
                onValueChange = onDescricaoChange,
                placeholder = { Text("Ex.: camiseta infantil em bom estado", color = CorTextoCinza) },
                isError = erroDescricao,
                supportingText = if (erroDescricao) {
                    { Text("Descreva o item") }
                } else {
                    null
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = CorFundoCampo,
                    focusedContainerColor = CorFundoCampo,
                    errorContainerColor = CorFundoCampo,
                    unfocusedBorderColor = CorBorda,
                    focusedBorderColor = CorVerde
                )
            )

            SeletorFoto(fotoUri = item.fotoUri, onFotoEscolhida = onFotoEscolhida)
        }
    }
}

// Campo "Ponto de coleta": abre a lista com os pontos cadastrados (nome + bairro)
@Composable
private fun SeletorPonto(
    pontos: List<PontoColeta>,
    selecionado: PontoColeta?,
    erro: Boolean,
    onSelecionar: (PontoColeta) -> Unit
) {
    var aberto by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Ponto de coleta", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = CorTexto)
        Box {
            Surface(
                onClick = { aberto = true },
                shape = RoundedCornerShape(12.dp),
                color = Color.White,
                border = BorderStroke(1.dp, if (erro) MaterialTheme.colorScheme.error else CorBorda),
                modifier = Modifier.efeitoBotao().fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.LocationOn, contentDescription = null, tint = CorVerde)
                    Spacer(Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            selecionado?.nome ?: "Escolha onde vai entregar",
                            color = if (selecionado == null) CorTextoCinza else CorTexto
                        )
                        if (selecionado != null) {
                            Text(selecionado.endereco, fontSize = 12.sp, color = CorTextoCinza)
                        }
                    }
                    Icon(Icons.Filled.ArrowDropDown, contentDescription = null, tint = CorTexto)
                }
            }
            DropdownMenu(expanded = aberto, onDismissRequest = { aberto = false }) {
                if (pontos.isEmpty()) {
                    DropdownMenuItem(
                        text = { Text("Nenhum ponto cadastrado. Cadastre um na aba Mapa.") },
                        onClick = { aberto = false }
                    )
                }
                pontos.forEach { ponto ->
                    DropdownMenuItem(
                        text = {
                            Column {
                                Text(ponto.nome, color = CorTexto)
                                Text(ponto.endereco, fontSize = 12.sp, color = CorTextoCinza)
                                if (ponto.validaDoacoes) {
                                    Text("✓ O instituto confirma o recebimento", fontSize = 12.sp, color = CorVerde)
                                }
                            }
                        },
                        onClick = {
                            onSelecionar(ponto)
                            aberto = false
                        }
                    )
                }
            }
        }
    }
    if (erro) {
        Text("Escolha o ponto de coleta", color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
    }
}

// Campo "Selecione o tipo de item" que abre uma lista (DropdownMenu)
@Composable
private fun SeletorMaterial(
    selecionado: String,
    erro: Boolean,
    onSelecionar: (String) -> Unit
) {
    // Estado local: só esta parte da tela precisa saber se o menu está aberto
    var aberto by remember { mutableStateOf(false) }

    Box {
        Surface(
            onClick = { aberto = true },
            shape = RoundedCornerShape(12.dp),
            color = CorFundoCampo,
            border = BorderStroke(1.dp, if (erro) MaterialTheme.colorScheme.error else CorBorda),
            modifier = Modifier.efeitoBotao().fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = selecionado.ifEmpty { "Selecione o tipo de item" },
                    color = if (selecionado.isEmpty()) CorTextoCinza else CorTexto,
                    modifier = Modifier.weight(1f)
                )
                Icon(Icons.Filled.ArrowDropDown, contentDescription = null, tint = CorTexto)
            }
        }

        DropdownMenu(expanded = aberto, onDismissRequest = { aberto = false }) {
            TIPOS_DE_MATERIAL.forEach { tipo ->
                DropdownMenuItem(
                    text = { Text(tipo) },
                    onClick = {
                        onSelecionar(tipo)
                        aberto = false
                    }
                )
            }
        }
    }
    if (erro) {
        Text("Escolha o tipo de material", color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
    }
}

// Área "Adicionar foto do produto": abre a galeria do Android
@Composable
private fun SeletorFoto(
    fotoUri: String?,
    onFotoEscolhida: (String) -> Unit
) {
    // Photo Picker oficial do Android: não precisa pedir permissão
    val abrirGaleria = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        // uri é null se o usuário fechar a galeria sem escolher
        if (uri != null) onFotoEscolhida(uri.toString())
    }

    val temFoto = fotoUri != null

    Surface(
        onClick = {
            abrirGaleria.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
        },
        shape = RoundedCornerShape(16.dp),
        color = CorMenta.copy(alpha = 0.4f),
        border = BorderStroke(1.dp, CorVerde.copy(alpha = 0.25f)),
        modifier = Modifier.efeitoBotao().fillMaxWidth().padding(top = 8.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(CorMenta, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (temFoto) Icons.Filled.Check else Icons.Filled.Add,
                    contentDescription = null,
                    tint = CorVerde
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    if (temFoto) "Foto adicionada" else "Adicionar foto do produto",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = CorTexto
                )
                Text("JPG ou PNG • boa iluminação", fontSize = 11.sp, color = CorTextoCinza)
            }
            Text(
                if (temFoto) "Trocar" else "Escolher",
                color = CorVerde,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
        }
    }
}
