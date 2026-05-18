package com.example.agedagps.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.agedagps.R
import com.example.agedagps.data.Contato
import com.example.agedagps.data.RepositorioContato
import com.example.agedagps.location.RepositorioLocalizacao
import com.example.agedagps.util.AuxiliarGeocodificacao
import com.example.agedagps.util.UtilitarioDistancia
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ViewModelContato(application: Application) : AndroidViewModel(application) {

    private val repositorio = RepositorioContato(application)
    private val repositorioLocalizacao = RepositorioLocalizacao(application)

    private val _localizacaoUsuario = MutableStateFlow<Pair<Double, Double>?>(null)
    val localizacaoUsuario: StateFlow<Pair<Double, Double>?> = _localizacaoUsuario.asStateFlow()

    val contatos: StateFlow<List<Contato>> = combine(
        repositorio.obterTodosContatos(),
        _localizacaoUsuario
    ) { lista, locUsuario ->
        if (locUsuario == null) {
            lista
        } else {
            lista.sortedBy { contato ->
                UtilitarioDistancia.distanciaAteContato(
                    locUsuario.first, locUsuario.second, contato
                ) ?: Double.MAX_VALUE
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _estadoOperacao = MutableStateFlow<EstadoOperacao>(EstadoOperacao.Ocioso)
    val estadoOperacao: StateFlow<EstadoOperacao> = _estadoOperacao.asStateFlow()

    // Atualiza a posição GPS atual do usuário.
    fun atualizarLocalizacaoUsuario() {
        viewModelScope.launch {
            val localizacao = repositorioLocalizacao.obterLocalizacaoAtual()
            _localizacaoUsuario.value = localizacao?.let { it.latitude to it.longitude }
        }
    }

    // Salva ou atualiza um contato, com geocodificação opcional do endereço.
    fun salvarContato(
        id: Long,
        nome: String,
        telefone: String,
        email: String,
        endereco: String,
        latitude: Double?,
        longitude: Double?,
        geocodificarEndereco: Boolean
    ) {
        viewModelScope.launch {
            _estadoOperacao.value = EstadoOperacao.Carregando
            try {
                var lat = latitude
                var lon = longitude
                if (geocodificarEndereco && endereco.isNotBlank() && (lat == null || lon == null)) {
                    val coords = AuxiliarGeocodificacao.geocodificarEndereco(getApplication(), endereco)
                    if (coords != null) {
                        lat = coords.first
                        lon = coords.second
                    }
                }

                val contato = Contato(
                    id = id,
                    nome = nome.trim(),
                    telefone = telefone.trim(),
                    email = email.trim(),
                    endereco = endereco.trim(),
                    latitude = lat,
                    longitude = lon
                )

                if (id == 0L) {
                    repositorio.inserirContato(contato)
                } else {
                    repositorio.atualizarContato(contato)
                }
                _estadoOperacao.value = EstadoOperacao.Sucesso
            } catch (e: Exception) {
                _estadoOperacao.value = EstadoOperacao.Erro(
                    e.message ?: getApplication<Application>().getString(R.string.erro_salvar)
                )
            }
        }
    }

    // Exclui um contato do banco de dados.
    fun excluirContato(contato: Contato) {
        viewModelScope.launch {
            _estadoOperacao.value = EstadoOperacao.Carregando
            try {
                repositorio.excluirContato(contato)
                _estadoOperacao.value = EstadoOperacao.Excluido
            } catch (e: Exception) {
                _estadoOperacao.value = EstadoOperacao.Erro(
                    e.message ?: getApplication<Application>().getString(R.string.erro_excluir)
                )
            }
        }
    }

    // Busca um contato pelo id de forma suspensa.
    suspend fun obterContato(id: Long): Contato? = repositorio.obterContatoPorId(id)

    // Captura a localização atual do GPS e retorna via callback.
    fun capturarLocalizacaoAtual(
        aoSucesso: (Double, Double) -> Unit,
        aoErro: () -> Unit
    ) {
        viewModelScope.launch {
            val localizacao = repositorioLocalizacao.obterLocalizacaoAtual()
            if (localizacao != null) {
                aoSucesso(localizacao.latitude, localizacao.longitude)
                _localizacaoUsuario.value = localizacao.latitude to localizacao.longitude
            } else {
                aoErro()
            }
        }
    }

    // Reinicia o estado da operação para ocioso.
    fun reiniciarEstadoOperacao() {
        _estadoOperacao.value = EstadoOperacao.Ocioso
    }

    sealed class EstadoOperacao {
        data object Ocioso : EstadoOperacao()
        data object Carregando : EstadoOperacao()
        data object Sucesso : EstadoOperacao()
        data object Excluido : EstadoOperacao()
        data class Erro(val mensagem: String) : EstadoOperacao()
    }
}
