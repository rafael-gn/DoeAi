package com.example.doeai.data

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

// Flow: quem observa é avisado sozinho sempre que a tabela muda.
// suspend: gravar no banco não pode travar a tela, então roda em uma corrotina.
// @Upsert: insere se não existir, atualiza se já existir.

@Dao
interface UsuarioDao {
    @Query("SELECT * FROM usuario WHERE uid = :uid LIMIT 1")
    fun observar(uid: String): Flow<Usuario?>

    @Upsert
    suspend fun salvar(usuario: Usuario)

    @Query("DELETE FROM usuario")
    suspend fun limpar()
}

@Dao
abstract class DoacaoDao {
    // Mais recentes primeiro. Para mudar a ordem da lista, basta mudar o ORDER BY.
    @Query("SELECT * FROM doacoes WHERE doadorUid = :uid ORDER BY data DESC, criadoEm DESC")
    abstract fun doUsuario(uid: String): Flow<List<Doacao>>

    // Doações que ainda podem ser retiradas (aparecem no "Perto de você")
    @Query("SELECT * FROM doacoes WHERE status = 'Aguardando' ORDER BY criadoEm DESC")
    abstract fun disponiveis(): Flow<List<Doacao>>

    @Query("SELECT doacoes.* FROM doacoes INNER JOIN favoritos ON favoritos.doacaoId = doacoes.id ORDER BY doacoes.titulo")
    abstract fun favoritas(): Flow<List<Doacao>>

    @Upsert
    abstract suspend fun salvarTodas(doacoes: List<Doacao>)

    /** Deixa a tabela igual à nuvem: grava as que vieram e apaga as que sumiram. */
    @Transaction
    open suspend fun substituirTodas(doacoes: List<Doacao>) {
        salvarTodas(doacoes)
        removerForaDe(doacoes.map { it.id })
    }

    // Todas as doações (a tela de notificações filtra as que foram para os pontos do instituto)
    @Query("SELECT * FROM doacoes ORDER BY criadoEm DESC")
    abstract fun todas(): Flow<List<Doacao>>

    @Query("DELETE FROM doacoes WHERE id = :id")
    abstract suspend fun excluir(id: String)

    // O instituto confirmou o recebimento: "Aguardando" -> "Confirmado"
    @Query("UPDATE doacoes SET status = :status WHERE id = :id")
    abstract suspend fun atualizarStatus(id: String, status: String)

    @Query("DELETE FROM doacoes WHERE id NOT IN (:ids)")
    abstract suspend fun removerForaDe(ids: List<String>)

    @Query("DELETE FROM doacoes")
    abstract suspend fun limpar()
}

@Dao
abstract class FavoritoDao {
    @Query("SELECT doacaoId FROM favoritos")
    abstract fun ids(): Flow<List<String>>

    @Upsert
    abstract suspend fun salvar(favorito: Favorito)

    @Query("DELETE FROM favoritos WHERE doacaoId = :doacaoId")
    abstract suspend fun remover(doacaoId: String)

    @Transaction
    open suspend fun substituirTodos(ids: List<String>) {
        limpar()
        ids.forEach { salvar(Favorito(it)) }
    }

    @Query("DELETE FROM favoritos")
    abstract suspend fun limpar()
}
