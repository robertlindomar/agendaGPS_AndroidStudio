package com.example.agedagps.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import com.example.agedagps.R

object NavegacaoMapas {

  private const val PACOTE_GOOGLE_MAPS = "com.google.android.apps.maps"

  // Abre o app de mapas com navegação até as coordenadas do contato.
  fun navegarAteContato(contexto: Context, latitude: Double, longitude: Double) {
    val tentativas =
        listOf(
            // 1) Navegação turn-by-turn no Google Maps
            Intent(Intent.ACTION_VIEW, Uri.parse("google.navigation:q=$latitude,$longitude"))
                .apply { setPackage(PACOTE_GOOGLE_MAPS) },
            // 2) Google Maps sem forçar pacote (chooser interno do Maps)
            Intent(Intent.ACTION_VIEW, Uri.parse("google.navigation:q=$latitude,$longitude")),
            // 3) Intent geo genérico (qualquer app de mapas)
            Intent(Intent.ACTION_VIEW, Uri.parse("geo:$latitude,$longitude?q=$latitude,$longitude")),
            // 4) Link HTTPS do Google Maps
            Intent(
                Intent.ACTION_VIEW,
                Uri.parse(
                    "https://www.google.com/maps/dir/?api=1&destination=$latitude,$longitude"
                ),
            ),
        )

    for (intent in tentativas) {
      try {
        contexto.startActivity(intent)
        return
      } catch (_: ActivityNotFoundException) {
        // tenta o próximo
      }
    }

    Toast.makeText(contexto, R.string.maps_not_available, Toast.LENGTH_LONG).show()
  }
}
