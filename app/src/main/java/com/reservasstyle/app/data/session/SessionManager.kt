package com.reservasstyle.app.data.session

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import com.reservasstyle.app.domain.model.UserRole
import com.reservasstyle.app.domain.model.UserSession

/**
 * Guarda la sesión del usuario (token JWT + email + rol) usando SharedPreferences.
 * Simple y suficiente para el alcance del proyecto escolar.
 * (A futuro se puede migrar a DataStore o EncryptedSharedPreferences).
 */
class SessionManager(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun saveSession(session: UserSession) {
        prefs.edit {
            putString(KEY_TOKEN, session.token)
            putString(KEY_EMAIL, session.email)
            putInt(KEY_ROLE, session.role.ordinal)
            putInt(KEY_ID_USUARIO, session.idUsuario)
        }
    }

    fun getSession(): UserSession? {
        val token = prefs.getString(KEY_TOKEN, null) ?: return null
        val email = prefs.getString(KEY_EMAIL, null) ?: return null
        val roleOrdinal = prefs.getInt(KEY_ROLE, -1)
        val role = UserRole.entries.getOrNull(roleOrdinal) ?: UserRole.DESCONOCIDO
        val idUsuario = prefs.getInt(KEY_ID_USUARIO, -1)
        return UserSession(email = email, token = token, role = role, idUsuario = idUsuario)
    }

    fun clearSession() {
        prefs.edit { clear() }
    }

    fun isLoggedIn(): Boolean = getSession() != null

    companion object {
        private const val PREFS_NAME = "barberia_session_prefs"
        private const val KEY_TOKEN = "token"
        private const val KEY_EMAIL = "email"
        private const val KEY_ROLE = "role"
        private const val KEY_ID_USUARIO = "idUsuario"
    }
}
