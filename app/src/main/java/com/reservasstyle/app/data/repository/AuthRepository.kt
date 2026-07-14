package com.reservasstyle.app.data.repository

import com.reservasstyle.app.data.remote.ApiService
import com.reservasstyle.app.data.remote.dto.LoginRequest
import com.reservasstyle.app.domain.model.UserRole
import com.reservasstyle.app.domain.model.UserSession

/**
 * Resultado genérico simple para no acoplar la UI a excepciones/Retrofit directamente.
 */
sealed class AuthResult {
    data class Success(val session: UserSession) : AuthResult()
    data class Error(val message: String) : AuthResult()
}

/**
 * Capa que aísla el origen de datos (API) del resto de la app.
 * El ViewModel solo conoce este repositorio, nunca a Retrofit directamente.
 */
class AuthRepository(
    private val apiService: ApiService
) {

    suspend fun login(email: String, password: String): AuthResult {
        return try {
            val response = apiService.login(LoginRequest(Email = email, Password = password))

            if (response.isSuccessful) {
                val body = response.body()
                if (body != null) {
                    val session = UserSession(
                        email = body.email,
                        token = body.token,
                        role = UserRole.fromIdRol(body.idRol)
                    )
                    AuthResult.Success(session)
                } else {
                    AuthResult.Error("Respuesta vacía del servidor")
                }
            } else if (response.code() == 401) {
                AuthResult.Error("Credenciales incorrectas")
            } else {
                AuthResult.Error("Error del servidor (${response.code()})")
            }
        } catch (e: Exception) {
            AuthResult.Error("No se pudo conectar con el servidor: ${e.message}")
        }
    }
}
