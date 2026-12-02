package com.example.doeai.ui.perfil

import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.doeai.ui.animacao.efeitoBotao

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.doeai.data.Doacao
import com.example.doeai.data.StatusDoacao
import com.example.doeai.data.Usuario

// =====================================================================
// Pedaços de tela usados em mais de uma tela
// =====================================================================

/** Cartão branco com borda fina e cantos arredondados (padrão do Figma). */
@Composable
fun CartaoBranco(conteudo: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, CorBorda)
    ) {
        conteudo()
    }
}

/** Quadrado amarelo com as iniciais do nome ("Luiza Santos" -> "LS"). */
@Composable
fun Avatar(nome: String, modifier: Modifier = Modifier, tamanho: Dp = 56.dp) {
    Box(
        modifier = modifier
            .size(tamanho)
            .background(CorAmarelo, RoundedCornerShape(16.dp)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = iniciais(nome),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = CorTexto
        )
    }
}

/**
 * Uma linha de doação: ícone da categoria, título, instituição + data e o status.
 * Com onEditar/onExcluir, aparece o menu "⋮" — só enquanto a doação está "Aguardando".
 * Depois que o instituto confirma, a doação vira um registro e não muda mais.
 */
@Composable
fun DoacaoItem(
    doacao: Doacao,
    onEditar: ((Doacao) -> Unit)? = null,
    onExcluir: ((Doacao) -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconeCategoria(doacao.categoria)
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = doacao.titulo,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = CorTexto
            )
            Text(
                text = "${doacao.instituicao} • ${formatarData(doacao.data)}",
                style = MaterialTheme.typography.bodySmall,
                color = CorTextoCinza
            )
        }
        Spacer(Modifier.width(8.dp))
        // Etiqueta de status: "Aguardando" (laranja) até o instituto confirmar; "Confirmado" (verde) depois
        val confirmado = doacao.status == StatusDoacao.CONFIRMADO
        Text(
            text = doacao.status,
            modifier = Modifier
                .background(if (confirmado) CorVerdeClaro else CorPessego, RoundedCornerShape(50))
                .padding(horizontal = 10.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = if (confirmado) CorVerde else Color(0xFFA95238)
        )

        // Menu "⋮" com Editar e Excluir
        if (!confirmado && onEditar != null && onExcluir != null) {
            var menuAberto by remember { mutableStateOf(false) }
            Box {
                IconButton(modifier = Modifier.efeitoBotao(), onClick = { menuAberto = true }) {
                    Icon(Icons.Filled.MoreVert, contentDescription = "Opções da doação", tint = CorTextoCinza)
                }
                DropdownMenu(expanded = menuAberto, onDismissRequest = { menuAberto = false }) {
                    DropdownMenuItem(
                        text = { Text("Editar") },
                        leadingIcon = { Icon(Icons.Outlined.Edit, contentDescription = null) },
                        onClick = { menuAberto = false; onEditar(doacao) }
                    )
                    DropdownMenuItem(
                        text = { Text("Excluir", color = MaterialTheme.colorScheme.error) },
                        leadingIcon = { Icon(Icons.Outlined.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
                        onClick = { menuAberto = false; onExcluir(doacao) }
                    )
                }
            }
        }
    }
}

/** Quadradinho colorido com o símbolo da categoria (as mesmas formas do Figma). */
@Composable
fun IconeCategoria(categoria: String) {
    // Cada categoria tem: cor de fundo, cor do símbolo e o símbolo
    val (corFundo, corSimbolo, simbolo) = when (categoria) {
        "Roupas" -> Triple(Color(0xFFD9D2F1), Color(0xFF645B8E), "♧")
        "Alimentos" -> Triple(Color(0xFFF9E4A9), Color(0xFF916020), "◇")
        "Móveis" -> Triple(Color(0xFFF8D3C3), Color(0xFFA95238), "▱")
        else -> Triple(CorMenta, CorVerde, "○")
    }
    Box(
        modifier = Modifier
            .size(44.dp)
            .background(corFundo, RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center
    ) {
        Text(text = simbolo, color = corSimbolo, fontSize = 20.sp)
    }
}

/** Topo das telas internas: seta de voltar + título. */
@Composable
fun CabecalhoComVoltar(titulo: String, onVoltar: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Mesmo botão de voltar das outras telas internas: círculo branco de 44 dp
        IconButton(
            modifier = Modifier.efeitoBotao().size(44.dp),
            onClick = onVoltar,
            colors = androidx.compose.material3.IconButtonDefaults.iconButtonColors(containerColor = Color.White)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Voltar",
                tint = CorTexto
            )
        }
        Spacer(Modifier.width(12.dp))
        Text(
            text = titulo,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = CorTexto
        )
    }
}

/** Bolinha girando enquanto o Room ainda não entregou os dados. */
@Composable
fun Carregando() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CorFundo),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(color = CorVerde)
    }
}

// =====================================================================
// Funções de formatação de texto (Kotlin puro, sem Compose)
// =====================================================================

private val meses = listOf(
    "janeiro", "fevereiro", "março", "abril", "maio", "junho",
    "julho", "agosto", "setembro", "outubro", "novembro", "dezembro"
)

/** "Luiza Santos" -> "LS" (primeira letra do primeiro e do último nome). */
fun iniciais(nome: String): String {
    val palavras = nome.trim().split(" ").filter { it.isNotEmpty() }
    return when (palavras.size) {
        0 -> ""
        1 -> palavras[0].take(1).uppercase()
        else -> (palavras.first().take(1) + palavras.last().take(1)).uppercase()
    }
}

/** "2025-06-12" -> "12 jun 2025" */
fun formatarData(data: String): String {
    val partes = data.split("-")          // ["2025", "06", "12"]
    if (partes.size != 3) return data     // formato inesperado: mostra como veio
    val dia = partes[2].toInt()           // "04" vira 4
    val mes = meses[partes[1].toInt() - 1].take(3)
    return "$dia $mes ${partes[0]}"
}

/** "2025-03-05" -> "março de 2025" */
fun formatarMesAno(data: String): String {
    val partes = data.split("-")
    if (partes.size != 3) return data
    return "${meses[partes[1].toInt() - 1]} de ${partes[0]}"
}

// =====================================================================
// Dados falsos usados SÓ nos @Preview (o app de verdade usa o Room)
// =====================================================================

val usuarioDeExemplo = Usuario(
    nome = "Luiza Santos",
    email = "luiza.santos@gmail.com",
    formaContato = "WhatsApp",
    telefone = "(11) 98765-4321",
    membroDesde = "2025-03-05"
)

val doacoesDeExemplo = listOf(
    Doacao(titulo = "Roupas de inverno", instituicao = "Casa do Bem", data = "2025-06-12",
        status = "Confirmado", categoria = "Roupas", pessoasImpactadas = 4),
    Doacao(titulo = "Cesta de alimentos", instituicao = "Mesa Solidária", data = "2025-05-28",
        status = "Confirmado", categoria = "Alimentos", pessoasImpactadas = 5),
    Doacao(titulo = "Estante de madeira", instituicao = "Instituto Recomeço", data = "2025-04-04",
        status = "Confirmado", categoria = "Móveis", pessoasImpactadas = 2),
    Doacao(titulo = "Kit de higiene", instituicao = "Casa do Bem", data = "2025-04-01",
        status = "Confirmado", categoria = "Outros", pessoasImpactadas = 3)
)
