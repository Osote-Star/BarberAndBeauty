package com.reservasstyle.wear.data

import android.content.Context

data class WearSession(val token: String, val userId: Int, val roleId: Int)

class WearSessionStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("wear_session", Context.MODE_PRIVATE)

    fun save(token: String, userId: Int, roleId: Int) {
        prefs.edit().putString("token", token).putInt("userId", userId).putInt("roleId", roleId).apply()
    }

    fun clear() = prefs.edit().clear().apply()

    fun get(): WearSession? {
        val token = prefs.getString("token", null) ?: return null
        val userId = prefs.getInt("userId", -1)
        if (userId < 0) return null
        return WearSession(token, userId, prefs.getInt("roleId", -1))
    }
}
