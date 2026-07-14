package com.reservasstyle.app.data.remote

import com.reservasstyle.app.data.session.SessionManager
import okhttp3.Interceptor
import okhttp3.Response

/**
 * Agrega automáticamente "Authorization: <token>" a cada request si hay
 * sesión activa. Así, cuando implementes endpoints protegidos con [Authorize]
 * (crear cita, crear servicio, etc.) NO necesitas tocar nada aquí: ya viaja
 * el token en cada llamada.
 *
 * Nota: el backend espera el token SIN el prefijo "Bearer " (ver Program.cs,
 * comentario "Escribe SOLO el token (sin Bearer)" en la config de Swagger).
 */
class AuthInterceptor(
    private val sessionManager: SessionManager
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val token = sessionManager.getSession()?.token

        val request = if (token != null) {
            original.newBuilder()
                .addHeader("Authorization", token)
                .build()
        } else {
            original
        }

        return chain.proceed(request)
    }
}
