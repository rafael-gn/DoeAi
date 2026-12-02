package com.example.doeai.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Tabela "favoritos": ids das doações que o usuário logado marcou com o coração.
 * Na nuvem ficam em usuarios/{uid}/favoritos (cada pessoa tem os seus).
 */
@Entity(tableName = "favoritos")
data class Favorito(
    @PrimaryKey val doacaoId: String = ""
)
