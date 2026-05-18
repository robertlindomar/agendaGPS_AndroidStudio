package com.example.agedagps.viewmodel

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

class FabricaViewModelContato(
    private val application: Application
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ViewModelContato::class.java)) {
            return ViewModelContato(application) as T
        }
        throw IllegalArgumentException("Classe ViewModel desconhecida")
    }
}
