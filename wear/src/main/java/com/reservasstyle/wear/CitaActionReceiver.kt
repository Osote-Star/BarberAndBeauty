package com.reservasstyle.wear

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.widget.Toast
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.net.HttpURLConnection
import java.net.URL

class CitaActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val citaId = intent.getIntExtra("CITA_ID", -1)
        if (citaId == -1) return

        val action = intent.action
        
        CoroutineScope(Dispatchers.IO).launch {
            try {
                // Nota: Reemplaza "http://10.0.2.2:10000/" con la URL base de tu API o usa RetrofitClient
                val baseUrl = "http://10.0.2.2:10000/api/Cita/"
                val endpoint = if (action == "ACTION_ACEPTAR") "aceptar" else "declinar"
                
                val url = URL("$baseUrl$citaId/$endpoint")
                val connection = url.openConnection() as HttpURLConnection
                connection.requestMethod = "PATCH"
                // Ojo: Si el endpoint requiere JWT, añade:
                // connection.setRequestProperty("Authorization", "Bearer $token")
                
                val responseCode = connection.responseCode
                
                launch(Dispatchers.Main) {
                    if (responseCode in 200..299) {
                        val msg = if (action == "ACTION_ACEPTAR") "Cita Aceptada" else "Cita Declinada"
                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(context, "Error en el servidor: $responseCode", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                launch(Dispatchers.Main) {
                    Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }

        // Cerrar la notificación
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
        notificationManager.cancel(citaId)
    }
}
