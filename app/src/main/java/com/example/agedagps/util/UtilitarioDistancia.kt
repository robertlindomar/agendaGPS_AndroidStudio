package com.example.agedagps.util

import com.example.agedagps.data.Contato
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

object UtilitarioDistancia {

    private const val RAIO_TERRA_METROS = 6371000.0

    // Calcula a distância em metros entre dois pontos usando Haversine.
    fun haversineMetros(
        lat1: Double,
        lon1: Double,
        lat2: Double,
        lon2: Double
    ): Double {
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a =
            sin(dLat / 2).pow(2) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLon / 2).pow(2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return RAIO_TERRA_METROS * c
    }

    // Retorna a distância do usuário até o contato, ou null se sem GPS.
    fun distanciaAteContato(latUsuario: Double, lonUsuario: Double, contato: Contato): Double? {
        val lat = contato.latitude ?: return null
        val lon = contato.longitude ?: return null
        return haversineMetros(latUsuario, lonUsuario, lat, lon)
    }

    // Formata metros para exibição (m ou km).
    fun formatarDistancia(metros: Double): String {
        return if (metros < 1000) {
            "${metros.toInt()} m"
        } else {
            String.format("%.1f km", metros / 1000)
        }
    }

    // Ordena contatos do mais próximo ao mais distante.
    fun ordenarPorProximidade(
        contatos: List<Contato>,
        latUsuario: Double,
        lonUsuario: Double
    ): List<Pair<Contato, Double>> {
        return contatos
            .mapNotNull { contato ->
                distanciaAteContato(latUsuario, lonUsuario, contato)?.let { distancia ->
                    contato to distancia
                }
            }
            .sortedBy { it.second }
    }

    // Encontra o contato mais próximo do usuário.
    fun encontrarMaisProximo(
        contatos: List<Contato>,
        latUsuario: Double,
        lonUsuario: Double
    ): Contato? {
        return ordenarPorProximidade(contatos, latUsuario, lonUsuario).firstOrNull()?.first
    }
}
