package com.reservasstyle.app.data.session

import android.content.Context
import com.google.android.gms.wearable.PutDataMapRequest
import com.google.android.gms.wearable.Wearable
import com.reservasstyle.app.domain.model.UserSession

object WearSessionSync {
    private const val PATH = "/reservasstyle/session"

    fun publish(context: Context, session: UserSession?) {
        val request = PutDataMapRequest.create(PATH).apply {
            dataMap.putLong("updatedAt", System.currentTimeMillis())
            dataMap.putString("token", session?.token.orEmpty())
            dataMap.putInt("userId", session?.idUsuario ?: -1)
            dataMap.putInt("roleId", session?.role?.idRol ?: -1)
        }.asPutDataRequest().setUrgent()
        Wearable.getDataClient(context.applicationContext).putDataItem(request)
    }
}
