package com.example.agedagps

import android.app.Application
import com.example.agedagps.util.AuxiliarNotificacao

class AplicacaoAgedaGps : Application() {

    override fun onCreate() {
        super.onCreate()
        AuxiliarNotificacao.criarCanais(this)
    }
}
