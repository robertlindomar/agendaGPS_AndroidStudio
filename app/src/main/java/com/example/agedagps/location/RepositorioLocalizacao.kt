package com.example.agedagps.location

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.os.Looper
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.tasks.await
import kotlin.coroutines.resume

class RepositorioLocalizacao(contexto: Context) {

    private val clienteFusao = LocationServices.getFusedLocationProviderClient(contexto)

    // Obtém a localização atual do dispositivo.
    @SuppressLint("MissingPermission")
    suspend fun obterLocalizacaoAtual(): Location? {
        return try {
            clienteFusao.lastLocation.await()
                ?: solicitarAtualizacaoUnica()
        } catch (_: Exception) {
            null
        }
    }

    // Solicita uma única leitura de GPS de alta precisão.
    @SuppressLint("MissingPermission")
    private suspend fun solicitarAtualizacaoUnica(): Location? = suspendCancellableCoroutine { cont ->
        val requisicao = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 1000L)
            .setMaxUpdates(1)
            .build()

        val callback = object : LocationCallback() {
            override fun onLocationResult(resultado: LocationResult) {
                clienteFusao.removeLocationUpdates(this)
                cont.resume(resultado.lastLocation)
            }
        }

        clienteFusao.requestLocationUpdates(requisicao, callback, Looper.getMainLooper())
        cont.invokeOnCancellation { clienteFusao.removeLocationUpdates(callback) }
    }

    // Emite atualizações contínuas de localização.
    @SuppressLint("MissingPermission")
    fun atualizacoesLocalizacao(): Flow<Location> = callbackFlow {
        val requisicao = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 5000L)
            .setMinUpdateIntervalMillis(3000L)
            .build()

        val callback = object : LocationCallback() {
            override fun onLocationResult(resultado: LocationResult) {
                resultado.lastLocation?.let { trySend(it) }
            }
        }

        clienteFusao.requestLocationUpdates(requisicao, callback, Looper.getMainLooper())
        awaitClose { clienteFusao.removeLocationUpdates(callback) }
    }
}
