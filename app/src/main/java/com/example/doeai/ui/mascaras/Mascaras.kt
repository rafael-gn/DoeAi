package com.example.doeai.ui.mascaras

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation

/**
 * MÁSCARAS DOS CAMPOS DE TEXTO.
 *
 * Como funciona: o ViewModel guarda só os caracteres "crus" (ex.: "04016001")
 * e a máscara só muda o que APARECE na tela (ex.: "04016-001").
 * Por isso o cursor não pula e a pessoa pode apagar normalmente.
 *
 * Cada campo também tem um FILTRO, que decide o que pode ser digitado
 * (ex.: o CEP só aceita números, no máximo 8).
 */

/**
 * Máscara a partir de um padrão: cada '#' é um caractere digitado; o resto é fixo.
 * Ex.: MascaraPadrao("#####-###") mostra "04016001" como "04016-001".
 */
class MascaraPadrao(private val padrao: String) : VisualTransformation {

    override fun filter(text: AnnotatedString): TransformedText {
        val cru = text.text
        val saida = StringBuilder()
        // posicaoNaSaida[i] = onde o caractere i digitado aparece no texto com máscara
        val posicaoNaSaida = IntArray(cru.length)
        var i = 0
        for (simbolo in padrao) {
            if (i >= cru.length) break           // só coloca "-", "." etc. se ainda tem coisa digitada
            if (simbolo == '#') {
                posicaoNaSaida[i] = saida.length
                saida.append(cru[i])
                i++
            } else {
                saida.append(simbolo)
            }
        }
        // Se digitaram mais do que o padrão comporta, mostra o resto sem máscara
        while (i < cru.length) {
            posicaoNaSaida[i] = saida.length
            saida.append(cru[i])
            i++
        }

        // Ensina ao Compose onde fica o cursor no texto com máscara e no texto cru
        val mapa = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int =
                if (offset < cru.length) posicaoNaSaida[offset] else saida.length

            override fun transformedToOriginal(offset: Int): Int =
                posicaoNaSaida.count { it < offset }
        }
        return TransformedText(AnnotatedString(saida.toString()), mapa)
    }
}

/** CEP: 00000-000 */
val MascaraCep = MascaraPadrao("#####-###")

/** CNPJ: 00.000.000/0000-00 (também serve para o CNPJ com letras) */
val MascaraCnpj = MascaraPadrao("##.###.###/####-##")

/** Horário: 00:00 */
val MascaraHora = MascaraPadrao("##:##")

/** Telefone: fixo (11) 2030-4530 ou celular (11) 98765-4321, conforme a quantidade de números. */
object MascaraTelefone : VisualTransformation {
    private val fixo = MascaraPadrao("(##) ####-####")
    private val celular = MascaraPadrao("(##) #####-####")

    override fun filter(text: AnnotatedString): TransformedText =
        if (text.length <= 10) fixo.filter(text) else celular.filter(text)
}

// ---------- Filtros: o que cada campo aceita ----------

/** Só números, até um limite (CEP = 8, telefone = 11, horário = 4). */
fun soNumeros(texto: String, maximo: Int): String = texto.filter { it.isDigit() }.take(maximo)

/** CNPJ: números e letras maiúsculas (CNPJ alfanumérico), no máximo 14. */
fun soCnpj(texto: String): String = texto.uppercase().filter { it in '0'..'9' || it in 'A'..'Z' }.take(14)

/** Nomes de pessoas e bairros: letras (com acento), espaço, hífen e apóstrofo. Sem espaço no começo. */
fun soNome(texto: String, maximo: Int = 60): String =
    texto.filter { it.isLetter() || it == ' ' || it == '-' || it == '\'' }.trimStart().take(maximo)

/** E-mail: sem espaços, tudo minúsculo. */
fun soEmail(texto: String): String = texto.filterNot { it.isWhitespace() }.lowercase().take(80)

/** Texto livre (descrição, rua, categoria...): só limita o tamanho e tira espaço do começo. */
fun limitar(texto: String, maximo: Int): String = texto.trimStart().take(maximo)

/** "11987654321" -> "(11) 98765-4321" (para gravar no banco já formatado). */
fun formatarTelefone(digitos: String): String = when (digitos.length) {
    11 -> "(${digitos.take(2)}) ${digitos.substring(2, 7)}-${digitos.takeLast(4)}"
    10 -> "(${digitos.take(2)}) ${digitos.substring(2, 6)}-${digitos.takeLast(4)}"
    else -> digitos
}
