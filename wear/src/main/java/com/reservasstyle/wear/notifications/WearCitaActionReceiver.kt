package com.reservasstyle.wear.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationManagerCompat
import com.reservasstyle.wear.data.WearCitaApi
import com.reservasstyle.wear.data.WearSessionStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class WearCitaActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val citaId = intent.getIntExtra(EXTRA_CITA_ID, -1)
        if (citaId < 0) return
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                WearCitaApi(WearSessionStore(context)).cambiarEstado(citaId, intent.action == ACTION_ACCEPT).getOrThrow()
                NotificationManagerCompat.from(context).cancel(citaId)
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        const val ACTION_ACCEPT = "com.reservasstyle.wear.ACCEPT_CITA"
        const val ACTION_DECLINE = "com.reservasstyle.wear.DECLINE_CITA"
        const val EXTRA_CITA_ID = "citaId"
    }
}
