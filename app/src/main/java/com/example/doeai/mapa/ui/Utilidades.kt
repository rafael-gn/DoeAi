package com.example.doeai.mapa.ui

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.doeai.mapa.domain.Coordenada
import java.util.Locale

/**
 * Distância para mostrar na tela, usada em TODAS as telas do app (Início, Favoritos, Explorar e Mapa).
 * 0.42 -> "400 m";  1.13 -> "1,1 km" (vírgula decimal, padrão brasileiro).
 */
fun formatarKm(km: Double): String =
    if (km < 1) "${(km * 1000).toInt() / 50 * 50} m"
    else String.format(Locale.forLanguageTag("pt-BR"), "%.1f km", km)

// ---------- Intents: abrir outros apps do celular ----------
// Todas retornam false se nenhum app instalado souber tratar o pedido,
// em vez de deixar o app fechar com ActivityNotFoundException.

/** Abre o app de mapas já com a rota a pé até o destino. */
fun abrirRotaAPe(contexto: Context, destino: Coordenada): Boolean =
    abrir(
        contexto,
        Intent(
            Intent.ACTION_VIEW,
            Uri.parse(
                "https://www.google.com/maps/dir/?api=1" +
                    "&destination=${destino.latitude},${destino.longitude}&travelmode=walking",
            ),
        ),
    )

/** Mostra o local no app de mapas (geo: funciona com qualquer app de mapas). */
fun mostrarNoMapa(contexto: Context, local: Coordenada, rotulo: String): Boolean =
    abrir(
        contexto,
        Intent(
            Intent.ACTION_VIEW,
            Uri.parse("geo:${local.latitude},${local.longitude}?q=${local.latitude},${local.longitude}(${Uri.encode(rotulo)})"),
        ),
    )

/** Abre o discador com o número preenchido. ACTION_DIAL não precisa de permissão. */
fun abrirDiscador(contexto: Context, telefone: String): Boolean {
    val numero = telefone.filter { it.isDigit() }
    if (numero.isEmpty()) return false
    return abrir(contexto, Intent(Intent.ACTION_DIAL, Uri.parse("tel:$numero")))
}

private fun abrir(contexto: Context, intent: Intent): Boolean =
    try {
        contexto.startActivity(intent)
        true
    } catch (e: ActivityNotFoundException) {
        false
    }
