package com.example.doeai.explorar.dados

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

// DAO (Data Access Object): as "perguntas" que o app faz ao banco sobre organizações.
// O Room escreve o código de verdade a partir destas anotações.
@Dao
interface OrganizacaoDao {

    // Flow: sempre que a tabela mudar, a lista nova chega sozinha para a tela.
    @Query("SELECT * FROM organizacoes ORDER BY id")
    fun listarTodas(): Flow<List<Organizacao>>

    // ÂNCORA: será usada pela tela de detalhes da organização.
    @Query("SELECT * FROM organizacoes WHERE id = :id")
    suspend fun buscarPorId(id: Int): Organizacao?

    @Query("SELECT COUNT(*) FROM organizacoes")
    suspend fun contar(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun inserirTodas(organizacoes: List<Organizacao>)

    // Usado pela sincronização com o Firestore: apaga as que não existem mais na nuvem
    @Query("DELETE FROM organizacoes WHERE id NOT IN (:ids)")
    suspend fun removerForaDe(ids: List<Int>)
}
