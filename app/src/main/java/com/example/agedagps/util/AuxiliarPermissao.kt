package com.example.agedagps.util

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.result.ActivityResultLauncher
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment

object AuxiliarPermissao {

    val PERMISSOES_LOCALIZACAO = arrayOf(
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION
    )

    val PERMISSAO_NOTIFICACAO = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        arrayOf(Manifest.permission.POST_NOTIFICATIONS)
    } else {
        emptyArray()
    }

    // Verifica se o fragmento tem permissão de localização.
    fun temPermissaoLocalizacao(fragmento: Fragment): Boolean {
        return PERMISSOES_LOCALIZACAO.all {
            ContextCompat.checkSelfPermission(fragmento.requireContext(), it) ==
                PackageManager.PERMISSION_GRANTED
        }
    }

    // Verifica se o fragmento tem permissão de notificação.
    fun temPermissaoNotificacao(fragmento: Fragment): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        return ContextCompat.checkSelfPermission(
            fragmento.requireContext(),
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
    }

    // Solicita permissões de localização ao usuário.
    fun solicitarPermissaoLocalizacao(lancador: ActivityResultLauncher<Array<String>>) {
        lancador.launch(PERMISSOES_LOCALIZACAO)
    }

    // Solicita permissão de notificação (Android 13+).
    fun solicitarPermissaoNotificacao(lancador: ActivityResultLauncher<Array<String>>) {
        if (PERMISSAO_NOTIFICACAO.isNotEmpty()) {
            lancador.launch(PERMISSAO_NOTIFICACAO)
        }
    }
}
