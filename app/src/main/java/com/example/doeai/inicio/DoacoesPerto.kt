package com.example.doeai.inicio

import com.example.doeai.data.Doacao
import com.example.doeai.mapa.domain.CalculadoraDeRota
import com.example.doeai.mapa.domain.Coordenada
import com.example.doeai.mapa.ui.formatarKm

/**
 * "PERTO DE VOCÊ": calcula quais doações estão perto do CEP que o usuário digitou no Início.
 * Cada doação salva no banco tem latitude e longitude; a distância é calculada de verdade
 * (fórmula de Haversine, em CalculadoraDeRota) e a lista vem da mais perto para a mais longe.
 */

/** Até quantos km uma doação conta como "perto". */
const val RAIO_PERTO_KM = 8.0

/**
 * Doações perto da origem (posição do CEP), da mais perto para a mais longe.
 * A lista vem do banco (Room, sincronizado com o Firestore): são as doações de TODOS os usuários.
 */
fun doacoesPertoDe(origem: Coordenada, doacoes: List<Doacao>): List<Donation> =
    doacoes
        .map { it to CalculadoraDeRota.distanciaKm(origem, Coordenada(it.latitude, it.longitude)) }
        .filter { (_, km) -> km <= RAIO_PERTO_KM }
        .sortedBy { (_, km) -> km }
        .map { (d, km) -> d.paraDonation(distancia = formatarKm(km)) }

/** Converte a linha do banco (Doacao) para o modelo que os cards usam (Donation). */
fun Doacao.paraDonation(distancia: String) = Donation(
    id = id,
    name = titulo,
    category = categoria,
    description = descricao,
    donor = doadorNome.ifBlank { "Doador" },
    distance = distancia
)
