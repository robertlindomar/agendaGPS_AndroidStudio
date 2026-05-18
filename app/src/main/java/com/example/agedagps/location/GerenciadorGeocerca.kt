package com.example.agedagps.location

import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.example.agedagps.data.Contato
import com.google.android.gms.location.Geofence
import com.google.android.gms.location.GeofencingClient
import com.google.android.gms.location.GeofencingRequest
import com.google.android.gms.location.LocationServices

class GerenciadorGeocerca(private val contexto: Context) {

    private val clienteGeocerca: GeofencingClient =
        LocationServices.getGeofencingClient(contexto)

    companion object {
        const val RAIO_GEOCERCA_METROS = 200f
    }

    private val intentPendenteGeocerca: PendingIntent by lazy {
        val intent = Intent(contexto, ReceptorBroadcastGeocerca::class.java)
        PendingIntent.getBroadcast(
            contexto,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
        )
    }

    // Adiciona uma geocerca circular em torno do contato.
    @SuppressLint("MissingPermission")
    fun adicionarGeocerca(contato: Contato) {
        val lat = contato.latitude ?: return
        val lon = contato.longitude ?: return

        removerGeocerca(contato.id)

        val geocerca = Geofence.Builder()
            .setRequestId(contato.id.toString())
            .setCircularRegion(lat, lon, RAIO_GEOCERCA_METROS)
            .setExpirationDuration(Geofence.NEVER_EXPIRE)
            .setTransitionTypes(Geofence.GEOFENCE_TRANSITION_ENTER)
            .build()

        val requisicao = GeofencingRequest.Builder()
            .setInitialTrigger(GeofencingRequest.INITIAL_TRIGGER_ENTER)
            .addGeofence(geocerca)
            .build()

        clienteGeocerca.addGeofences(requisicao, intentPendenteGeocerca)
    }

    // Remove a geocerca associada ao id do contato.
    fun removerGeocerca(idContato: Long) {
        clienteGeocerca.removeGeofences(listOf(idContato.toString()))
    }
}
