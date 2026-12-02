package com.example.doeai.mapa.domain

import java.time.DayOfWeek
import java.time.LocalDateTime

/**
 * Horário de funcionamento de um ponto de coleta.
 * @param dias dias da semana em que abre
 * @param abreMinutos  minutos desde meia-noite (8h = 480)
 * @param fechaMinutos minutos desde meia-noite (18h = 1080)
 */
data class HorarioFuncionamento(
    val dias: Set<DayOfWeek>,
    val abreMinutos: Int,
    val fechaMinutos: Int,
) {
    companion object {
        val COMERCIAL = HorarioFuncionamento(
            dias = setOf(DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY),
            abreMinutos = 8 * 60,
            fechaMinutos = 18 * 60,
        )
    }
}

/** O que a tela mostra sobre o horário: "Hoje, até 18h", "Abre amanhã às 8h"... */
data class StatusHorario(val aberto: Boolean, val texto: String)

object Funcionamento {

    /** [agora] é parâmetro para facilitar testes: dá para simular qualquer dia e hora. */
    fun status(horario: HorarioFuncionamento, agora: LocalDateTime = LocalDateTime.now()): StatusHorario {
        val hoje = agora.dayOfWeek
        val minutoAtual = agora.hour * 60 + agora.minute

        if (hoje in horario.dias) {
            if (horario.abreMinutos == 0 && horario.fechaMinutos >= 24 * 60) {
                return StatusHorario(true, "Aberto 24 horas")
            }
            if (minutoAtual in horario.abreMinutos until horario.fechaMinutos) {
                return StatusHorario(true, "Hoje, até ${formatarHora(horario.fechaMinutos)}")
            }
            if (minutoAtual < horario.abreMinutos) {
                return StatusHorario(false, "Fechado · abre hoje às ${formatarHora(horario.abreMinutos)}")
            }
        }

        // Procura o próximo dia de funcionamento (no máximo 7 dias à frente).
        for (diasAFrente in 1..7) {
            val dia = hoje.plus(diasAFrente.toLong())
            if (dia in horario.dias) {
                val quando = if (diasAFrente == 1) "amanhã" else nomeDoDia(dia)
                return StatusHorario(false, "Fechado · abre $quando às ${formatarHora(horario.abreMinutos)}")
            }
        }
        return StatusHorario(false, "Sem horário de funcionamento")
    }

    /** 1080 -> "18h", 1110 -> "18h30" */
    fun formatarHora(minutos: Int): String {
        val h = minutos / 60
        val m = minutos % 60
        return if (m == 0) "${h}h" else "${h}h%02d".format(m)
    }

    private fun nomeDoDia(dia: DayOfWeek) = when (dia) {
        DayOfWeek.MONDAY -> "segunda"
        DayOfWeek.TUESDAY -> "terça"
        DayOfWeek.WEDNESDAY -> "quarta"
        DayOfWeek.THURSDAY -> "quinta"
        DayOfWeek.FRIDAY -> "sexta"
        DayOfWeek.SATURDAY -> "sábado"
        DayOfWeek.SUNDAY -> "domingo"
    }
}
