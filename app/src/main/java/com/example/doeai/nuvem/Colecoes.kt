package com.example.doeai.nuvem

/**
 * Nomes das coleções do Firestore (o "banco na nuvem").
 * Coleção = parecida com uma tabela; documento = parecido com uma linha.
 */
object Colecoes {
    const val USUARIOS = "usuarios"            // perfis (um documento por uid)
    const val FAVORITOS = "favoritos"          // subcoleção: usuarios/{uid}/favoritos
    const val DOACOES = "doacoes"              // doações de todos os usuários
    const val ORGANIZACOES = "organizacoes"    // organizações do Explorar
    const val PONTOS = "pontos"                // pontos de coleta do Mapa
    const val DOACOES_PONTOS = "doacoes_pontos" // doações registradas num ponto do Mapa
}

/** Id numérico novo e único (milissegundos desde 1970), usado nos pontos e registros do Mapa. */
fun gerarIdNumerico(): Long = System.currentTimeMillis()
