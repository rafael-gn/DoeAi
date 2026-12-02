package com.example.doeai.explorar.detalhe

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.Directions
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.doeai.explorar.dados.Organizacao
import com.example.doeai.ui.animacao.efeitoBotao
import com.example.doeai.ui.theme.Medidas
import com.example.doeai.ui.theme.Paleta

/**
 * DETALHES DA ORGANIZAÇÃO (aberta ao tocar num card do Explorar).
 * Mostra foto, endereço, horário, telefone, descrição e o que ela aceita.
 */
@Composable
fun OrganizacaoDetalheScreen(
    onVoltar: () -> Unit,
    onDoarAqui: () -> Unit,
    viewModel: OrganizacaoDetalheViewModel = viewModel()
) {
    val estado by viewModel.estado.collectAsState()

    when (val atual = estado) {
        EstadoDetalhe.Carregando -> Box(
            modifier = Modifier.fillMaxSize().background(Paleta.Fundo),
            contentAlignment = Alignment.Center
        ) { CircularProgressIndicator(color = Paleta.VerdeForte) }

        EstadoDetalhe.NaoEncontrada -> Column(
            modifier = Modifier.fillMaxSize().background(Paleta.Fundo).padding(Medidas.MargemTela)
        ) {
            BotaoVoltar(onVoltar)
            Spacer(Modifier.height(24.dp))
            Text("Organização não encontrada.", color = Paleta.Cinza)
        }

        is EstadoDetalhe.Pronto -> DetalheConteudo(atual.organizacao, onVoltar, onDoarAqui)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DetalheConteudo(org: Organizacao, onVoltar: () -> Unit, onDoarAqui: () -> Unit) {
    val contexto = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Paleta.Fundo)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Medidas.MargemTela, vertical = Medidas.TopoTela)
    ) {
        BotaoVoltar(onVoltar)
        Spacer(Modifier.height(12.dp))

        // Foto (carregada da internet com Coil)
        AsyncImage(
            model = ImageRequest.Builder(contexto).data(org.imagem).crossfade(true).build(),
            contentDescription = "Foto de ${org.nome}",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp)
                .clip(RoundedCornerShape(Medidas.RaioCartao))
                .background(Paleta.Menta)
        )

        Spacer(Modifier.height(16.dp))
        Text(org.causa.uppercase(), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = Paleta.Verde)
        Text(org.nome, style = MaterialTheme.typography.headlineMedium, color = Paleta.VerdeTitulo)

        // Endereço, horário e telefone
        Spacer(Modifier.height(16.dp))
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .background(Paleta.Branco, RoundedCornerShape(Medidas.RaioCartao))
                .border(1.dp, Paleta.Borda, RoundedCornerShape(Medidas.RaioCartao))
                .padding(16.dp)
        ) {
            LinhaInfo(Icons.Outlined.LocationOn, "Endereço", "${org.endereco} • ${org.distancia}")
            LinhaInfo(Icons.Outlined.Schedule, "Horário", org.horario)
            LinhaInfo(Icons.Outlined.Call, "Telefone", org.telefone)
        }

        // Sobre
        Spacer(Modifier.height(20.dp))
        Text("Sobre", style = MaterialTheme.typography.titleLarge, color = Paleta.VerdeTitulo)
        Spacer(Modifier.height(6.dp))
        Text(org.descricao, style = MaterialTheme.typography.bodyMedium, color = Paleta.Texto)

        // O que aceita
        Spacer(Modifier.height(20.dp))
        Text("Aceita", style = MaterialTheme.typography.titleLarge, color = Paleta.VerdeTitulo)
        Spacer(Modifier.height(8.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            org.listaAceita().forEach { item ->
                Text(
                    item,
                    style = MaterialTheme.typography.labelLarge,
                    color = Paleta.VerdeForte,
                    modifier = Modifier
                        .background(Paleta.Menta, RoundedCornerShape(50))
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                )
            }
        }

        // Ações
        Spacer(Modifier.height(24.dp))
        Button(
            onClick = onDoarAqui,
            modifier = Modifier.efeitoBotao().fillMaxWidth().height(Medidas.AlturaBotao),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Paleta.VerdeForte)
        ) { Text("Quero doar para esta organização") }

        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(
                onClick = { abrir(contexto, Intent(Intent.ACTION_DIAL, Uri.parse("tel:${org.telefone.filter { it.isDigit() }}"))) },
                modifier = Modifier.efeitoBotao().weight(1f).height(Medidas.AlturaBotao),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Outlined.Call, contentDescription = null, tint = Paleta.VerdeForte)
                Spacer(Modifier.width(6.dp))
                Text("Ligar", color = Paleta.VerdeForte)
            }
            OutlinedButton(
                onClick = {
                    val endereco = org.endereco.replace("•", ",") + ", São Paulo"
                    abrir(contexto, Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=" + Uri.encode(endereco))))
                },
                modifier = Modifier.efeitoBotao().weight(1f).height(Medidas.AlturaBotao),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Outlined.Directions, contentDescription = null, tint = Paleta.VerdeForte)
                Spacer(Modifier.width(6.dp))
                Text("Como chegar", color = Paleta.VerdeForte)
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

/** Botão redondo de voltar, igual ao das outras telas internas. */
@Composable
private fun BotaoVoltar(onVoltar: () -> Unit) {
    IconButton(
        onClick = onVoltar,
        modifier = Modifier.efeitoBotao().size(44.dp),
        colors = IconButtonDefaults.iconButtonColors(containerColor = Paleta.Branco)
    ) {
        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar", tint = Paleta.VerdeTitulo)
    }
}

@Composable
private fun LinhaInfo(icone: ImageVector, rotulo: String, valor: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier.size(40.dp).background(Paleta.VerdeClaro, CircleShape),
            contentAlignment = Alignment.Center
        ) { Icon(icone, contentDescription = null, tint = Paleta.Verde, modifier = Modifier.size(20.dp)) }
        Spacer(Modifier.width(12.dp))
        Column {
            Text(rotulo, style = MaterialTheme.typography.bodySmall, color = Paleta.Cinza)
            Text(valor, style = MaterialTheme.typography.titleSmall, color = Paleta.Texto)
        }
    }
}

/** Abre outro app (telefone ou mapas). Se não houver nenhum instalado, não fecha o app. */
private fun abrir(contexto: Context, intent: Intent) {
    try {
        contexto.startActivity(intent)
    } catch (e: ActivityNotFoundException) {
        android.widget.Toast.makeText(contexto, "Nenhum app disponível para isso", android.widget.Toast.LENGTH_SHORT).show()
    }
}
