package com.example.doeai.mapa.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Tabela com os pontos de coleta de doações.
 * Listas e conjuntos são guardados como texto separado por ";" ou ","
 * (o Room só grava tipos simples); a conversão fica no repositório.
 */
@Entity(tableName = "pontos_coleta")
data class PontoColetaEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nome: String,
    val endereco: String,
    val categoria: String,
    val latitude: Double,
    val longitude: Double,
    val descricao: String,
    val telefone: String,
    val diasFuncionamento: String,   // DayOfWeek.value separados por vírgula: "1,2,3,4,5,6"
    val abreMinutos: Int,
    val fechaMinutos: Int,
    val itensAceitos: String,        // "Roupas;Alimentos;Higiene"
    val verificado: Boolean,
    val cnpj: String = "",
    val criadoPeloUsuario: Boolean = false,  // true = foi o usuário logado que cadastrou (pode editar/excluir)
    val criadoPorUid: String = "",             // uid de quem cadastrou ("" = ponto inicial do app)
    // false = coordenada aproximada; o app consulta a API para achar a posição real da rua.
    val coordenadaConfirmada: Boolean = false,
)

/**
 * Cache das localizações já buscadas na API.
 * Serve para dois fins: lembrar a última localização ao reabrir o app
 * e responder buscas repetidas mesmo sem internet.
 */
@Entity(tableName = "localizacoes_buscadas")
data class LocalizacaoBuscadaEntity(
    @PrimaryKey val consulta: String,   // texto digitado, normalizado (trim + minúsculas)
    val nome: String,
    val latitude: Double,
    val longitude: Double,
    // Limites da cidade (0 = desconhecido)
    val cidadeSul: Double = 0.0,
    val cidadeNorte: Double = 0.0,
    val cidadeOeste: Double = 0.0,
    val cidadeLeste: Double = 0.0,
    val salvoEm: Long = System.currentTimeMillis(),
)

/**
 * Doações registradas num ponto de coleta (cópia local da coleção "doacoes_pontos" do Firestore).
 * Sem ForeignKey: os registros chegam da nuvem e podem chegar antes do ponto;
 * ao excluir um ponto, o repositório apaga os registros dele.
 */
@Entity(
    tableName = "doacoes",
    indices = [Index("pontoId")],
)
data class DoacaoEntity(
    @PrimaryKey val id: Long = 0,
    val pontoId: Long,
    val itens: String,               // "Roupas;Alimentos"
    val observacao: String,
    val criadoEm: Long = System.currentTimeMillis(),
)
