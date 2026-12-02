package com.example.doeai.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * Banco local (Room) do app: é uma CÓPIA do que está no Firestore.
 * As telas leem daqui (funciona até sem internet); o Sincronizador mantém tudo atualizado.
 * v3: contas de usuário (uid) e doações compartilhadas entre todos.
 */
@Database(entities = [Usuario::class, Doacao::class, Favorito::class], version = 4, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun usuarioDao(): UsuarioDao
    abstract fun doacaoDao(): DoacaoDao
    abstract fun favoritoDao(): FavoritoDao

    companion object {
        // Guarda a única instância do banco no app inteiro (padrão Singleton)
        @Volatile
        private var instancia: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            // O synchronized impede que duas threads criem dois bancos ao mesmo tempo.
            return instancia ?: synchronized(this) {
                instancia ?: Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, "doeai.db")
                    // Como o banco é só uma cópia da nuvem, ao mudar a versão ele é recriado
                    // e os dados voltam do Firestore. Nada se perde.
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { instancia = it }
            }
        }
    }
}
