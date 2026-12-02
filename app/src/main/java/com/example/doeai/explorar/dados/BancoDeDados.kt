package com.example.doeai.explorar.dados

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

// O banco de dados do app (um arquivo SQLite chamado "explorar.db").
// "entities" = tabelas; "version" = versão do formato do banco.
@Database(
    // v2: só organizações (as doações ficam no banco principal do app)
    entities = [Organizacao::class],
    version = 2,
    exportSchema = false
)
abstract class BancoDeDados : RoomDatabase() {

    abstract fun organizacaoDao(): OrganizacaoDao

    companion object {
        // Guardamos um único banco para o app inteiro (padrão "singleton").
        @Volatile
        private var instancia: BancoDeDados? = null

        fun pegar(contexto: Context): BancoDeDados {
            return instancia ?: synchronized(this) {
                instancia ?: Room.databaseBuilder(
                    contexto.applicationContext,
                    BancoDeDados::class.java,
                    "explorar.db"
                )
                    // Ao mudar a versão, recria o banco: as organizações de exemplo são gravadas de novo
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build().also { instancia = it }
            }
        }
    }
}
