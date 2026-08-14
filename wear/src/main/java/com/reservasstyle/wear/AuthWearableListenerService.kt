package com.reservasstyle.wear

import android.util.Log
import com.google.android.gms.wearable.MessageEvent
import com.google.android.gms.wearable.WearableListenerService
import com.google.firebase.messaging.FirebaseMessaging

class AuthWearableListenerService : WearableListenerService() {

    override fun onMessageReceived(messageEvent: MessageEvent) {
        super.onMessageReceived(messageEvent)

        if (messageEvent.path == "/sync_login") {
            val idUsuarioStr = String(messageEvent.data, Charsets.UTF_8)
            val idUsuario = idUsuarioStr.toIntOrNull()

            if (idUsuario != null) {
                Log.d("WearSync", "Mensaje de login recibido para empleado ID: $idUsuario")
                
                // Suscribir este smartwatch al topic de Firebase
                FirebaseMessaging.getInstance().subscribeToTopic("empleado_$idUsuario")
                    .addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            Log.d("WearSync", "Suscrito exitosamente al topic: empleado_$idUsuario")
                        } else {
                            Log.e("WearSync", "Error suscribiendo al topic", task.exception)
                        }
                    }
            }
        }
    }
}
