package com.example.doeai.inicio

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.doeai.ui.theme.Medidas
import com.example.doeai.ui.theme.Paleta
import com.example.doeai.ui.theme.TituloTela

// Mesmas cores da tela Início
private val FundoFavoritos = Paleta.Fundo
private val Cinza = Paleta.Cinza

/**
 * ABA FAVORITOS: as doações marcadas com o coração no Início.
 * Tocar no coração aqui desmarca, e o card some da lista.
 */
@Composable
fun FavoritosScreen(
    viewModel: InicioViewModel = viewModel()
) {
    val favoritos by viewModel.favoritos.collectAsState(initial = emptyList())

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(FundoFavoritos),
        contentPadding = PaddingValues(
            start = Medidas.MargemTela, end = Medidas.MargemTela, top = Medidas.TopoTela, bottom = 24.dp
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            TituloTela("Favoritos", "Doações que você salvou para ver depois")
        }

        if (favoritos.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 60.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "Você ainda não tem favoritos.\nToque no ♡ de uma doação no Início para salvar aqui.",
                        color = Cinza,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // key = id: o Compose sabe qual card é qual quando um some da lista
        items(favoritos, key = { it.id }) { doacao ->
            DonationCard(
                donation = doacao,
                favorite = true,
                onFavoriteClick = { viewModel.alternarFavorito(doacao, jaEraFavorito = true) }
            )
        }
    }
}
