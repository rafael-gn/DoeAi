package com.example.doeai.explorar.dados

import androidx.room.Entity
import androidx.room.PrimaryKey

// ENTIDADE: vira a tabela "organizacoes" no banco de dados (Room/SQLite).
// Cada propriedade vira uma coluna.
@Entity(tableName = "organizacoes")
data class Organizacao(
    @PrimaryKey val id: Int,
    val nome: String,
    val causa: String,
    val distancia: String,
    val endereco: String,
    val horario: String,
    val telefone: String,
    val descricao: String,
    val aceita: String, // tipos aceitos separados por vírgula: "Roupas,Alimentos,Higiene"
    val imagem: String  // endereço (URL) da foto na internet
) {
    // Transforma "Roupas,Alimentos" em uma lista ["Roupas", "Alimentos"]
    fun listaAceita(): List<String> = aceita.split(",")
}
