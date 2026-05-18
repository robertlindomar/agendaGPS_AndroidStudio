package com.example.agedagps.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ContatoDao {

    // Retorna todos os contatos ordenados por nome.
    @Query("SELECT * FROM contatos ORDER BY nome ASC")
    fun obterTodos(): Flow<List<Contato>>

    // Busca um contato pelo identificador.
    @Query("SELECT * FROM contatos WHERE id = :id")
    suspend fun obterPorId(id: Long): Contato?

    // Filtra contatos por nome ou telefone.
    @Query(
        """
        SELECT * FROM contatos
        WHERE nome LIKE '%' || :consulta || '%'
           OR telefone LIKE '%' || :consulta || '%'
        ORDER BY nome ASC
        """
    )
    fun buscarPorNomeOuTelefone(consulta: String): Flow<List<Contato>>

    // Retorna apenas contatos com latitude e longitude definidas.
    @Query("SELECT * FROM contatos WHERE latitude IS NOT NULL AND longitude IS NOT NULL")
    fun obterComLocalizacao(): Flow<List<Contato>>

    // Insere um novo contato e retorna o id gerado.
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun inserir(contato: Contato): Long

    // Atualiza os dados de um contato existente.
    @Update
    suspend fun atualizar(contato: Contato): Int

    // Remove um contato pelo id.
    @Query("DELETE FROM contatos WHERE id = :id")
    suspend fun excluirPorId(id: Long): Int
}
