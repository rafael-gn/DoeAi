package com.example.doeai.mapa.domain

/**
 * VALIDAÇÃO DE CNPJ (regra oficial da Receita Federal).
 *
 * Um CNPJ tem 14 caracteres: 12 de identificação + 2 dígitos verificadores (DV).
 * Os 2 últimos são calculados a partir dos outros; se a pessoa errar um número,
 * a conta não bate e o CNPJ é recusado.
 *
 * Desde julho de 2026 a Receita também emite CNPJ com letras nas 12 primeiras posições
 * (ex.: "12.ABC.345/01DE-35"). A conta é a mesma: cada caractere vale (código ASCII - 48),
 * então '0'..'9' continuam valendo 0..9 e 'A' vale 17, 'B' 18...
 */
object Cnpj {

    private val PESOS_DV1 = intArrayOf(5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2)
    private val PESOS_DV2 = intArrayOf(6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2)

    /** Tira pontos, barra e hífen: "12.345.678/0001-95" -> "12345678000195" */
    fun limpar(texto: String): String = texto.uppercase().filter { it.isLetterOrDigit() }

    fun valido(texto: String): Boolean {
        val c = limpar(texto)
        if (c.length != 14) return false
        // 12 primeiros: números ou letras A-Z; 2 últimos (os DVs): só números
        if (!c.take(12).all { it in '0'..'9' || it in 'A'..'Z' }) return false
        if (!c.takeLast(2).all { it.isDigit() }) return false
        // "00000000000000", "11111111111111"... passam na conta, mas não existem
        if (c.all { it == c[0] }) return false

        val dv1 = digito(c.take(12), PESOS_DV1)
        val dv2 = digito(c.take(12) + dv1, PESOS_DV2)
        return c[12].digitToInt() == dv1 && c[13].digitToInt() == dv2
    }

    /** "12345678000195" -> "12.345.678/0001-95" (se não tiver 14 caracteres, devolve como está) */
    fun formatar(texto: String): String {
        val c = limpar(texto)
        if (c.length != 14) return texto.trim()
        return "${c.substring(0, 2)}.${c.substring(2, 5)}.${c.substring(5, 8)}/${c.substring(8, 12)}-${c.substring(12)}"
    }

    // Soma (valor x peso); resto da divisão por 11: se for 0 ou 1 o DV é 0, senão é 11 - resto.
    private fun digito(base: String, pesos: IntArray): Int {
        val soma = base.indices.sumOf { i -> (base[i].code - 48) * pesos[i] }
        val resto = soma % 11
        return if (resto < 2) 0 else 11 - resto
    }
}
