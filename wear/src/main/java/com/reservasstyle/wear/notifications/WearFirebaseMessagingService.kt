package com.reservasstyle.wear.notifications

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

class WearFirebaseMessagingService : FirebaseMessagingService() {
    override fun onNewToken(token: String) {
        WearPushRegistration(applicationContext).registerCurrentDevice()
    }

    override fun onMessageReceived(message: RemoteMessage) {
        val citaId = message.data["citaId"]?.toIntOrNull() ?: return
        val channelId = "citas_channel"
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) manager.createNotificationChannel(NotificationChannel(channelId, "Citas", NotificationManager.IMPORTANCE_HIGH))
        val intent = Intent(this, MainActivity::class.java).putExtra(MainActivity.EXTRA_CITA_ID, citaId)
        val pendingIntent = PendingIntent.getActivity(this, citaId, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val notification = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(message.notification?.title ?: "Actualización de cita")
            .setContentText(message.notification?.body ?: "Tienes una actualización de cita.")
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()
        manager.notify(citaId, notification)
    }
}
