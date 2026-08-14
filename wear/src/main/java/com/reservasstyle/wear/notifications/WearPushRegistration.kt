package com.reservasstyle.wear.notifications

import android.content.Context
import com.google.firebase.messaging.FirebaseMessaging
import com.reservasstyle.wear.data.WearDeviceApi
import com.reservasstyle.wear.data.WearSessionStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class WearPushRegistration(private val context: Context) {
    private val sessions = WearSessionStore(context)
    private val api = WearDeviceApi(sessions)

    fun registerCurrentDevice() {
        if (sessions.get() == null) return
        FirebaseMessaging.getInstance().token.addOnSuccessListener { token ->
            CoroutineScope(Dispatchers.IO).launch { api.register(token) }
        }
    }

    fun unregisterCurrentDevice() {
        val session = sessions.get() ?: return
        FirebaseMessaging.getInstance().token.addOnSuccessListener { token ->
            CoroutineScope(Dispatchers.IO).launch { api.remove(token, session.token) }
        }
    }
}
