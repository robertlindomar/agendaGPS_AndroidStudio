package com.example.agedagps.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.agedagps.data.Contato
import com.example.agedagps.data.RepositorioContato
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class ContatoComDistancia(
    val contato: Contato,
    val distanciaMetros: Double? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class ViewModelBusca(application: Application) : AndroidViewModel(application) {

    private val repositorio = RepositorioContato(application)

    private val _consultaBusca = MutableStateFlow("")
    val consultaBusca: StateFlow<String> = _consultaBusca.asStateFlow()

    val resultadosBusca: StateFlow<List<ContatoComDistancia>> = _consultaBusca
        .flatMapLatest { consulta ->
            if (consulta.isBlank()) repositorio.obterTodosContatos()
            else repositorio.buscarContatos(consulta)
        }
        .map { contatos ->
            contatos
                .sortedBy { it.nome.lowercase() }
                .map { ContatoComDistancia(it) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Define o termo de busca digitado pelo usuário.
    fun definirConsultaBusca(consulta: String) {
        _consultaBusca.value = consulta
    }
}
