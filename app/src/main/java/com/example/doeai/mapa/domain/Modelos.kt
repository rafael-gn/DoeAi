package com.example.doeai.mapa.domain

import kotlin.math.asin
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Modelos de domínio: classes simples, sem Room nem Ktor.
 * A UI e o ViewModel só conhecem estes tipos — assim, se trocarmos o banco
 * ou a API, a tela não muda.
 */

data class Coordenada(val latitude: Double, val longitude: Double)

/**
 * Retângulo que contém a cidade inteira (vem da API: "boundingbox").
 * Um ponto de coleta aparece no mapa se estiver dentro deste retângulo.
 */
data class Limites(val sul: Double, val norte: Double, val oeste: Double, val leste: Double) {
    fun contem(c: Coordenada): Boolean =
        c.latitude in sul..norte && c.longitude in oeste..leste
}

/**
 * Onde o usuário está (ou o que ele buscou).
 * @param cidade limites da cidade da busca; null = não deu para descobrir (aí usamos um raio em km)
 */
data class Localizacao(
    val nome: String,
    val coordenada: Coordenada,
    val cidade: Limites? = null,
) {
    companion object {
        /** Cidade de São Paulo inteira (limites aproximados do município). */
        val LIMITES_SAO_PAULO = Limites(sul = -24.0080, norte = -23.3566, oeste = -46.8263, leste = -46.3651)

        /** Localização inicial, usada antes de o usuário buscar qualquer endereço. */
        val PADRAO = Localizacao("Vila Mariana, São Paulo", Coordenada(-23.5893, -46.6346), LIMITES_SAO_PAULO)
    }
}

data class PontoColeta(
    val id: Long,
    val nome: String,
    val endereco: String,
    val categoria: String,              // ex.: "Apoio a famílias"
    val coordenada: Coordenada,
    val descricao: String = "",
    val telefone: String = "",
    val horario: HorarioFuncionamento = HorarioFuncionamento.COMERCIAL,
    val itensAceitos: List<String> = emptyList(),
    val verificado: Boolean = false,
    val cnpj: String = "",                    // "12.345.678/0001-95" ("" nos pontos iniciais)
    val criadoPeloUsuario: Boolean = false,   // só estes podem ser editados/excluídos
)

/** Uma doação que o usuário registrou que vai levar a um ponto. */
data class Doacao(
    val pontoId: Long,
    val itens: List<String>,
    val observacao: String,
)

/** Estimativa de rota entre o usuário e um ponto de coleta. */
data class Rota(
    val distanciaKm: Double,
    val minutosDeCarro: Int,
    val minutosAPe: Int,
)

/** Resultado da busca de endereço — o repositório nunca lança exceção para a UI. */
sealed interface ResultadoBusca {
    data class Sucesso(val localizacao: Localizacao, val vindoDoCache: Boolean = false) : ResultadoBusca
    data object NaoEncontrado : ResultadoBusca
    data class Falha(val mensagem: String, val semConexao: Boolean = false) : ResultadoBusca
}

object CalculadoraDeRota {
    private const val RAIO_TERRA_KM = 6371.0
    private const val VELOCIDADE_A_PE_KMH = 4.2
    private const val VELOCIDADE_CARRO_KMH = 25.0   // média urbana em SP
    private const val MINUTOS_EXTRAS_CARRO = 5      // sair da vaga, estacionar etc.

    /** Distância em linha reta (fórmula de Haversine), em km. */
    fun distanciaKm(a: Coordenada, b: Coordenada): Double {
        val dLat = Math.toRadians(b.latitude - a.latitude)
        val dLon = Math.toRadians(b.longitude - a.longitude)
        val h = sin(dLat / 2).pow(2) +
            cos(Math.toRadians(a.latitude)) * cos(Math.toRadians(b.latitude)) * sin(dLon / 2).pow(2)
        return 2 * RAIO_TERRA_KM * asin(sqrt(h))
    }

    fun calcular(origem: Coordenada, destino: Coordenada): Rota {
        val km = distanciaKm(origem, destino)
        return Rota(
            distanciaKm = km,
            minutosDeCarro = ceil(km / VELOCIDADE_CARRO_KMH * 60).toInt() + MINUTOS_EXTRAS_CARRO,
            minutosAPe = ceil(km / VELOCIDADE_A_PE_KMH * 60).toInt().coerceAtLeast(1),
        )
    }

    /**
     * Quantos metros o destino está a leste (x) e ao norte (y) da origem.
     * Usado para desenhar os pinos no mapa em escala.
     */
    fun deslocamentoEmMetros(origem: Coordenada, destino: Coordenada): Pair<Double, Double> {
        val metrosPorGrauLat = 110_540.0
        val metrosPorGrauLon = 111_320.0 * cos(Math.toRadians(origem.latitude))
        val leste = (destino.longitude - origem.longitude) * metrosPorGrauLon
        val norte = (destino.latitude - origem.latitude) * metrosPorGrauLat
        return leste to norte
    }
}
