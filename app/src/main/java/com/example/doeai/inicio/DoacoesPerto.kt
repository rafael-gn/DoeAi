package com.example.doeai.inicio

import com.example.doeai.data.Doacao

import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * "PERTO DE VOCÊ": calcula quais doações estão perto da localização escolhida no Início.
 * Cada doação salva no banco tem latitude e longitude; a distância é calculada de verdade
 * (fórmula de Haversine) e a lista vem ordenada da mais perto para a mais longe.
 */

/** Um lugar que o usuário pode escolher no topo do Início. */
data class Local(val nome: String, val latitude: Double, val longitude: Double)

val LOCAIS = listOf(
    Local("Vila Mariana, São Paulo", -23.5893, -46.6346),
    Local("Centro, São Paulo", -23.5505, -46.6333),
    Local("Pinheiros, São Paulo", -23.5670, -46.7020),
    Local("Taboão da Serra, São Paulo", -23.6261, -46.7916),
    Local("Osasco, São Paulo", -23.5329, -46.7920)
)

/** Até quantos km uma doação conta como "perto". */
const val RAIO_PERTO_KM = 8.0

/**
 * Doações perto do local escolhido, da mais perto para a mais longe.
 * A lista vem do banco (Room, sincronizado com o Firestore): são as doações de TODOS os usuários.
 */
fun doacoesPertoDe(local: Local, doacoes: List<Doacao>): List<Donation> =
    doacoes
        .map { it to distanciaKm(local.latitude, local.longitude, it.latitude, it.longitude) }
        .filter { (_, km) -> km <= RAIO_PERTO_KM }
        .sortedBy { (_, km) -> km }
        .map { (d, km) -> d.paraDonation(distancia = formatarKm(km)) }

/** Converte a linha do banco (Doacao) para o modelo que os cards usam (Donation). */
fun Doacao.paraDonation(distancia: String = localNome.substringBefore(",")) = Donation(
    id = id,
    name = titulo,
    category = categoria,
    description = descricao,
    donor = doadorNome.ifBlank { "Doador" },
    distance = distancia
)

/** Distância em linha reta entre dois pontos da Terra (fórmula de Haversine). */
private fun distanciaKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
    val raioTerra = 6371.0
    val dLat = Math.toRadians(lat2 - lat1)
    val dLon = Math.toRadians(lon2 - lon1)
    val a = sin(dLat / 2).pow(2) + cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLon / 2).pow(2)
    return 2 * raioTerra * asin(sqrt(a))
}

/** 1.234 -> "1,2 km"; 0.4 -> "400 m" */
private fun formatarKm(km: Double): String =
    if (km < 1) "${(km * 1000).toInt() / 50 * 50} m" else String.format(java.util.Locale.US, "%.1f km", km).replace('.', ',')
