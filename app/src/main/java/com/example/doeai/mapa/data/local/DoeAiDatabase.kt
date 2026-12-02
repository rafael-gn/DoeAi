package com.example.doeai.mapa.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [PontoColetaEntity::class, LocalizacaoBuscadaEntity::class, DoacaoEntity::class],
    // v2: descrição, horário... + tabela de doações
    // v3: pontos criados pelo usuário + coordenada confirmada pela API
    // v4: sincronização com o Firestore (criadoPorUid, registros sem ForeignKey)
    // v6: qualquer usuário edita/exclui pontos; busca por raio de 20 km (sem limites de cidade)
    // v7: institutoUid (instituto que valida as doações do ponto)
    version = 7,
    exportSchema = false,
)
abstract class DoeAiDatabase : RoomDatabase() {
    abstract fun pontoColetaDao(): PontoColetaDao
    abstract fun localizacaoDao(): LocalizacaoDao
    abstract fun doacaoDao(): DoacaoDao

    companion object {
        // @Volatile: todas as threads enxergam o valor mais recente da variável.
        @Volatile
        private var instancia: DoeAiDatabase? = null

        /** Singleton: abrir o banco é caro, então existe uma única instância no app. */
        fun obter(context: Context): DoeAiDatabase =
            instancia ?: synchronized(this) {
                instancia ?: Room.databaseBuilder(
                    context.applicationContext,
                    DoeAiDatabase::class.java,
                    "mapa.db",
                )
                    // Em desenvolvimento: ao mudar a versão, recria o banco do zero
                    // (os pontos iniciais são inseridos de novo pelo repositório).
                    // Num app publicado, o certo seria escrever uma Migration.
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { instancia = it }
            }
    }
}
