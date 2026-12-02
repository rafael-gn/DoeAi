package com.example.doeai.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Tabela "doacoes" (cópia local da coleção "doacoes" do Firestore).
 * Todas as doações de TODOS os usuários ficam aqui: o Início mostra as que estão perto,
 * e o Perfil mostra só as do usuário logado (doadorUid).
 * Os valores padrão (= "") são exigidos pelo Firestore para converter o documento nesta classe.
 */
@Entity(tableName = "doacoes")
data class Doacao(
    @PrimaryKey val id: String = "",       // id do documento no Firestore
    val titulo: String = "",               // ex.: "Roupas de inverno"
    val descricao: String = "",            // ex.: "12 peças • Bom estado"
    val categoria: String = "Outros",      // "Roupas", "Alimentos", "Móveis" ou "Outros"
    val instituicao: String = "",          // ex.: "Casa do Bem" ou "A definir"
    val data: String = "",                 // formato "aaaa-mm-dd" (assim o ORDER BY ordena certo)
    val status: String = "Aguardando",     // "Aguardando" -> "Confirmado" (quando o instituto confirma)
    val pessoasImpactadas: Int = 0,
    val doadorUid: String = "",            // quem doou (uid do Firebase)
    val doadorNome: String = "",           // nome de quem doou (aparece nos cards)
    val localNome: String = "",            // ex.: "Vila Mariana, São Paulo"
    val latitude: Double = 0.0,            // onde a doação está (para o "Perto de você")
    val longitude: Double = 0.0,
    val criadoEm: Long = 0L,
    val pontoId: Long = 0L                 // ponto de coleta escolhido na Nova doação (0 = nenhum)
)

/** Status possíveis de uma doação. */
object StatusDoacao {
    const val AGUARDANDO = "Aguardando"    // criada pelo doador, ainda não recebida
    const val CONFIRMADO = "Confirmado"    // o instituto do ponto confirmou que recebeu
}
