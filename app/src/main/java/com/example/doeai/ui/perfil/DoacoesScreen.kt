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
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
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
    var editando by remember { mutableStateOf<Doacao?>(null) }
    var excluindo by remember { mutableStateOf<Doacao?>(null) }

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
            else -> ListaDeDoacoes(doacoes, onEditar = { editando = it }, onExcluir = { excluindo = it })
        }
    }

    DialogosDaDoacao(
        editando = editando,
        excluindo = excluindo,
        onSalvar = viewModel::editarDoacao,
        onConfirmarExclusao = viewModel::excluirDoacao,
        onFechar = { editando = null; excluindo = null }
    )
}

/** LazyColumn: só desenha os itens que aparecem na tela (bom para listas grandes). */
@Composable
fun ListaDeDoacoes(
    doacoes: List<Doacao>,
    onEditar: ((Doacao) -> Unit)? = null,
    onExcluir: ((Doacao) -> Unit)? = null
) {
    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(doacoes, key = { it.id }) { doacao ->
            CartaoBranco {
                DoacaoItem(doacao, onEditar = onEditar, onExcluir = onExcluir)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DoacoesPreview() {
    ListaDeDoacoes(doacoesDeExemplo)
}
