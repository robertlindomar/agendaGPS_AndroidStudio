package com.example.agedagps.data

import android.content.Context
import com.example.agedagps.location.GerenciadorGeocerca
import kotlinx.coroutines.flow.Flow

class RepositorioContato(contexto: Context) {

    private val contatoDao = BancoDadosApp.obterInstancia(contexto).contatoDao()
    private val gerenciadorGeocerca = GerenciadorGeocerca(contexto)

    // Fluxo com todos os contatos cadastrados.
    fun obterTodosContatos(): Flow<List<Contato>> = contatoDao.obterTodos()

    // Busca contatos pelo termo informado.
    fun buscarContatos(consulta: String): Flow<List<Contato>> =
        contatoDao.buscarPorNomeOuTelefone(consulta)

    // Retorna contatos que possuem localização GPS.
    fun obterContatosComLocalizacao(): Flow<List<Contato>> = contatoDao.obterComLocalizacao()

    // Obtém um contato específico pelo id.
    suspend fun obterContatoPorId(id: Long): Contato? = contatoDao.obterPorId(id)

    // Salva um novo contato e registra geocerca se aplicável.
    suspend fun inserirContato(contato: Contato): Long {
        val id = contatoDao.inserir(contato.copy(id = 0))
        val salvo = contato.copy(id = id)
        registrarGeocercaSeNecessario(salvo)
        return id
    }

    // Atualiza um contato existente.
    suspend fun atualizarContato(contato: Contato) {
        contatoDao.atualizar(contato.copy(atualizadoEm = System.currentTimeMillis()))
        registrarGeocercaSeNecessario(contato)
    }

    // Exclui um contato e remove sua geocerca.
    suspend fun excluirContato(contato: Contato) {
        gerenciadorGeocerca.removerGeocerca(contato.id)
        contatoDao.excluirPorId(contato.id)
    }

    // Registra ou remove geocerca conforme o contato tenha localização.
    private suspend fun registrarGeocercaSeNecessario(contato: Contato) {
        if (contato.temLocalizacao()) {
            gerenciadorGeocerca.adicionarGeocerca(contato)
        } else {
            gerenciadorGeocerca.removerGeocerca(contato.id)
        }
    }
}
