package com.example.agedagps.util

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.agedagps.AtividadePrincipal
import com.example.agedagps.R

object AuxiliarNotificacao {

    const val CANAL_PROXIMIDADE = "canal_proximidade"
    const val ID_NOTIFICACAO_PROXIMIDADE = 1001

    // Cria o canal de notificação de proximidade (Android 8+).
    fun criarCanais(contexto: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val canal = NotificationChannel(
                CANAL_PROXIMIDADE,
                contexto.getString(R.string.notification_channel_proximity),
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = contexto.getString(R.string.notification_channel_proximity_desc)
            }
            val gerenciador = contexto.getSystemService(NotificationManager::class.java)
            gerenciador.createNotificationChannel(canal)
        }
    }

    // Exibe notificação quando o usuário entra na geocerca de um contato.
    fun exibirNotificacaoProximidade(contexto: Context, nomeContato: String) {
        val intent = Intent(contexto, AtividadePrincipal::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val intentPendente = PendingIntent.getActivity(
            contexto,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notificacao = NotificationCompat.Builder(contexto, CANAL_PROXIMIDADE)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(contexto.getString(R.string.notification_proximity_title))
            .setContentText(contexto.getString(R.string.notification_proximity_body, nomeContato))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(intentPendente)
            .setAutoCancel(true)
            .build()

        val gerenciador = contexto.getSystemService(NotificationManager::class.java)
        gerenciador.notify(ID_NOTIFICACAO_PROXIMIDADE + nomeContato.hashCode(), notificacao)
    }
}
