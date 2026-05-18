package com.example.agedagps.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [Contato::class], version = 2, exportSchema = false)
abstract class BancoDadosApp : RoomDatabase() {

    abstract fun contatoDao(): ContatoDao

    companion object {
        @Volatile
        private var instancia: BancoDadosApp? = null

        // Retorna a instância singleton do banco de dados.
        fun obterInstancia(contexto: Context): BancoDadosApp {
            return instancia ?: synchronized(this) {
                instancia ?: Room.databaseBuilder(
                    contexto.applicationContext,
                    BancoDadosApp::class.java,
                    "ageda_gps.db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { instancia = it }
            }
        }
    }
}
