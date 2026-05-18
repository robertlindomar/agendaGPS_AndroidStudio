package com.example.agedagps.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "contatos")
data class Contato(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val nome: String,
    val telefone: String,
    val email: String,
    val endereco: String,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val atualizadoEm: Long = System.currentTimeMillis()
) {
    // Verifica se o contato possui coordenadas GPS salvas.
    fun temLocalizacao(): Boolean = latitude != null && longitude != null
}
