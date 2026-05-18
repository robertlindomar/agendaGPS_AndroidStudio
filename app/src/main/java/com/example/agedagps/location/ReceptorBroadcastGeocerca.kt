package com.example.agedagps.location

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.agedagps.data.BancoDadosApp
import com.example.agedagps.util.AuxiliarNotificacao
import com.google.android.gms.location.Geofence
import com.google.android.gms.location.GeofencingEvent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ReceptorBroadcastGeocerca : BroadcastReceiver() {

    override fun onReceive(contexto: Context, intent: Intent) {
        val evento = GeofencingEvent.fromIntent(intent) ?: return
        if (evento.hasError()) return

        if (evento.geofenceTransition == Geofence.GEOFENCE_TRANSITION_ENTER) {
            val resultadoPendente = goAsync()
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val idsDisparados = evento.triggeringGeofences?.map { it.requestId } ?: emptyList()
                    val dao = BancoDadosApp.obterInstancia(contexto).contatoDao()
                    for (idStr in idsDisparados) {
                        val id = idStr.toLongOrNull() ?: continue
                        val contato = dao.obterPorId(id) ?: continue
                        AuxiliarNotificacao.exibirNotificacaoProximidade(contexto, contato.nome)
                    }
                } finally {
                    resultadoPendente.finish()
                }
            }
        }
    }
}
