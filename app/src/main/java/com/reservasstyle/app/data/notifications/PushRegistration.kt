package com.reservasstyle.app.data.notifications

import android.content.Context
import com.google.firebase.messaging.FirebaseMessaging
import com.reservasstyle.app.BarberiaApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class PushRegistration(private val context: Context) {
    private val container get() = (context.applicationContext as BarberiaApplication).container

    fun registerCurrentDevice() {
        if (!container.sessionManager.isLoggedIn()) return
        FirebaseMessaging.getInstance().token.addOnSuccessListener { token ->
            CoroutineScope(Dispatchers.IO).launch { container.deviceRepository.register(token, "android") }
        }
    }

    fun unregisterCurrentDevice() {
        val session = container.sessionManager.getSession() ?: return
        FirebaseMessaging.getInstance().token.addOnSuccessListener { token ->
            CoroutineScope(Dispatchers.IO).launch { container.deviceRepository.unregister(token, session.token) }
        }
    }
}
