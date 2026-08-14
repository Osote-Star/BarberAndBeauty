package com.reservasstyle.wear

import com.google.android.gms.wearable.DataEventBuffer
import com.google.android.gms.wearable.DataMapItem
import com.google.android.gms.wearable.WearableListenerService
import com.reservasstyle.wear.data.WearSessionStore
import com.reservasstyle.wear.notifications.WearPushRegistration

class WearSessionListenerService : WearableListenerService() {
    override fun onDataChanged(events: DataEventBuffer) {
        try {
            for (event in events) {
                if (event.dataItem.uri.path != SESSION_PATH) continue
                val data = DataMapItem.fromDataItem(event.dataItem).dataMap
                val token = data.getString("token")
                val sessions = WearSessionStore(applicationContext)
                if (token.isNullOrBlank()) {
                    WearPushRegistration(applicationContext).unregisterCurrentDevice()
                    sessions.clear()
                } else {
                    sessions.save(token, data.getInt("userId", -1), data.getInt("roleId", -1))
                    WearPushRegistration(applicationContext).registerCurrentDevice()
                }
            }
        } finally {
            events.release()
        }
    }

    companion object { private const val SESSION_PATH = "/reservasstyle/session" }
}
