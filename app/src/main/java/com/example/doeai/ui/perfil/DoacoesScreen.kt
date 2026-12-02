package com.example.doeai.ui.perfil

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.doeai.data.Doacao

/** Tela "Doações realizadas": a lista completa (aberta pelo "Ver todas"). */
@Composable
fun DoacoesScreen(
    onVoltar: () -> Unit,
    viewModel: DoacoesViewModel = viewModel()
) {
    val doacoes = viewModel.doacoes.collectAsState(initial = null).value

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CorFundo)
    ) {
        CabecalhoComVoltar(titulo = "Doações realizadas", onVoltar = onVoltar)

        when {
            doacoes == null -> Carregando()
            doacoes.isEmpty() -> Text(
                text = "Você ainda não fez nenhuma doação.",
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
                color = CorTextoCinza
            )
            else -> ListaDeDoacoes(doacoes)
        }
    }
}

/** LazyColumn: só desenha os itens que aparecem na tela (bom para listas grandes). */
@Composable
fun ListaDeDoacoes(doacoes: List<Doacao>) {
    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(doacoes) { doacao ->
            CartaoBranco {
                DoacaoItem(doacao)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DoacoesPreview() {
    ListaDeDoacoes(doacoesDeExemplo)
}
