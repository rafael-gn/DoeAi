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
    // Calculada na hora a partir do CEP do usuário (o ViewModel preenche); no banco fica vazia
    val distancia: String = "",
    // Posição da organização no mapa, para calcular a distância
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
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
