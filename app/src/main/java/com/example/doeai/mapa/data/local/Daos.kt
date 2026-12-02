package com.example.doeai.mapa.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface PontoColetaDao {
    /** Flow: a tela é atualizada sozinha sempre que a tabela mudar. */
    @Query("SELECT * FROM pontos_coleta")
    fun observarTodos(): Flow<List<PontoColetaEntity>>

    @Query("SELECT COUNT(*) FROM pontos_coleta")
    suspend fun contar(): Int

    @Insert
    suspend fun inserirTodos(pontos: List<PontoColetaEntity>)

    @Query("SELECT * FROM pontos_coleta WHERE id = :id")
    suspend fun buscar(id: Long): PontoColetaEntity?

    /** Retorna o id gerado para o novo ponto. */
    @Insert
    suspend fun inserir(ponto: PontoColetaEntity): Long

    @Update
    suspend fun atualizar(ponto: PontoColetaEntity)

    @Query("DELETE FROM pontos_coleta WHERE id = :id")
    suspend fun excluir(id: Long)

    /** Deixa a tabela igual à nuvem: grava os que vieram e apaga os que sumiram. */
    @Upsert
    suspend fun salvarTodos(pontos: List<PontoColetaEntity>)

    @Query("DELETE FROM pontos_coleta WHERE id NOT IN (:ids)")
    suspend fun removerForaDe(ids: List<Long>)

    @Query("SELECT * FROM pontos_coleta WHERE coordenadaConfirmada = 0")
    suspend fun comCoordenadaAproximada(): List<PontoColetaEntity>

    @Query("UPDATE pontos_coleta SET latitude = :latitude, longitude = :longitude, coordenadaConfirmada = 1 WHERE id = :id")
    suspend fun confirmarCoordenada(id: Long, latitude: Double, longitude: Double)
}

@Dao
interface LocalizacaoDao {
    @Query("SELECT * FROM localizacoes_buscadas WHERE consulta = :consulta LIMIT 1")
    suspend fun buscarPorConsulta(consulta: String): LocalizacaoBuscadaEntity?

    @Query("SELECT * FROM localizacoes_buscadas ORDER BY salvoEm DESC LIMIT 1")
    suspend fun ultima(): LocalizacaoBuscadaEntity?

    /** A mesma consulta, mas "ao vivo": avisa as telas sempre que o usuário trocar de CEP/endereço. */
    @Query("SELECT * FROM localizacoes_buscadas ORDER BY salvoEm DESC LIMIT 1")
    fun observarUltima(): Flow<LocalizacaoBuscadaEntity?>

    /** REPLACE: buscar o mesmo endereço de novo só atualiza o registro. */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun salvar(localizacao: LocalizacaoBuscadaEntity)
}

@Dao
interface DoacaoDao {
    @Insert
    suspend fun inserir(doacao: DoacaoEntity)

    @Query("SELECT COUNT(*) FROM doacoes WHERE pontoId = :pontoId")
    fun observarQuantidade(pontoId: Long): Flow<Int>

    @Upsert
    suspend fun salvarTodas(doacoes: List<DoacaoEntity>)

    @Query("DELETE FROM doacoes WHERE id NOT IN (:ids)")
    suspend fun removerForaDe(ids: List<Long>)

    @Query("DELETE FROM doacoes WHERE pontoId = :pontoId")
    suspend fun excluirDoPonto(pontoId: Long)
}
