package com.example.agedagps.viewmodel

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

class FabricaViewModelBusca(
    private val application: Application
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ViewModelBusca::class.java)) {
            return ViewModelBusca(application) as T
        }
        throw IllegalArgumentException("Classe ViewModel desconhecida")
    }
}
