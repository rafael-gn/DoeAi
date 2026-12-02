package com.example.doeai.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Tabela "usuario" (cópia local do perfil que está no Firestore, coleção "usuarios").
 * Cada conta tem um uid (id único criado pelo Firebase Authentication).
 */
@Entity(tableName = "usuario")
data class Usuario(
    @PrimaryKey val uid: String = "",
    val nome: String = "",
    val email: String = "",
    val formaContato: String = "WhatsApp", // "WhatsApp", "Ligação" ou "SMS"
    val telefone: String = "",             // ex.: "(11) 98765-4321"
    val membroDesde: String = "",          // data no formato "aaaa-mm-dd", ex.: "2025-03-05"
    val cnpj: String = ""                  // "" = pessoa; preenchido = conta de um INSTITUTO
) {
    /** Conta de instituto: pode validar doações e vê o sino de notificações. */
    val ehInstituto: Boolean get() = cnpj.isNotBlank()
}
