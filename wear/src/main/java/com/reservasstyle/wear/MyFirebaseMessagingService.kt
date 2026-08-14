package com.reservasstyle.wear

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.reservasstyle.wear.presentation.MainActivity

class MyFirebaseMessagingService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        // Aquí se debe enviar el nuevo token de Firebase al backend usando Retrofit
        // (Llamando a ApiService.updateFcmToken) cuando el reloj inicie sesión.
    }

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)

        val title = remoteMessage.notification?.title ?: "Nueva Cita"
        val body = remoteMessage.notification?.body ?: "Tienes una nueva cita asignada."
        val citaId = remoteMessage.data["citaId"]?.toIntOrNull() ?: return

        mostrarNotificacionInteractiva(title, body, citaId)
    }

    private fun mostrarNotificacionInteractiva(title: String, body: String, citaId: Int) {
        val channelId = "citas_channel"
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(channelId, "Citas", NotificationManager.IMPORTANCE_HIGH)
            notificationManager.createNotificationChannel(channel)
        }

        // Acción ACEPTAR
        val acceptIntent = Intent(this, CitaActionReceiver::class.java).apply {
            action = "ACTION_ACEPTAR"
            putExtra("CITA_ID", citaId)
        }
        val acceptPendingIntent = PendingIntent.getBroadcast(
            this, citaId * 10 + 1, acceptIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Acción DECLINAR
        val declineIntent = Intent(this, CitaActionReceiver::class.java).apply {
            action = "ACTION_DECLINAR"
            putExtra("CITA_ID", citaId)
        }
        val declinePendingIntent = PendingIntent.getBroadcast(
            this, citaId * 10 + 2, declineIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Intent para abrir la app al tocar la notificación
        val mainIntent = Intent(this, MainActivity::class.java)
        val mainPendingIntent = PendingIntent.getActivity(
            this, 0, mainIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notificationBuilder = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info) 
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(mainPendingIntent)
            .setAutoCancel(true)
            .addAction(android.R.drawable.ic_input_add, "Aceptar", acceptPendingIntent)
            .addAction(android.R.drawable.ic_delete, "Declinar", declinePendingIntent)

        notificationManager.notify(citaId, notificationBuilder.build())
    }
}
