package com.example.agedagps.util

import android.content.Context
import android.location.Geocoder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale

object AuxiliarGeocodificacao {

    // Converte um endereço em coordenadas latitude/longitude.
    @Suppress("DEPRECATION")
    suspend fun geocodificarEndereco(contexto: Context, endereco: String): Pair<Double, Double>? =
        withContext(Dispatchers.IO) {
            if (endereco.isBlank()) return@withContext null
            try {
                if (!Geocoder.isPresent()) return@withContext null
                val geocoder = Geocoder(contexto, Locale.getDefault())
                val enderecos = geocoder.getFromLocationName(endereco, 1)
                enderecos?.firstOrNull()?.let { it.latitude to it.longitude }
            } catch (_: Exception) {
                null
            }
        }
}
