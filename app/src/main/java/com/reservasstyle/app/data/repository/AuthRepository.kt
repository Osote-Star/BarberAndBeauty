package com.reservasstyle.app.data.repository

import com.reservasstyle.app.data.remote.ApiService
import com.reservasstyle.app.data.remote.dto.LoginRequest
import com.reservasstyle.app.domain.model.UserRole
import com.reservasstyle.app.domain.model.UserSession
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody.Companion.toRequestBody

sealed class RegisterResult {
    data class Success(val message: String) : RegisterResult()
    data class Error(val message: String) : RegisterResult()
}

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
                        role = UserRole.fromIdRol(body.idRol),
                        idUsuario = body.idUsuario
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

    suspend fun register(
        nombre: String,
        apellido: String,
        email: String,
        password: String,
        idRol: Int,
        telefono: String?
    ): RegisterResult {
        fun String.toPart() = toRequestBody("text/plain".toMediaTypeOrNull())

        return try {
            val response = apiService.register(
                nombre = nombre.toPart(),
                apellido = apellido.toPart(),
                email = email.toPart(),
                password = password.toPart(),
                idRol = idRol.toString().toPart(),
                telefono = telefono?.toPart(),
                foto = null
            )

            if (response.isSuccessful) {
                RegisterResult.Success("Usuario registrado correctamente")
            } else if (response.code() == 500) {
                // AuthService.Register lanza Exception("El usuario ya existe") sin capturarla,
                // así que un correo repetido normalmente cae aquí como error 500.
                RegisterResult.Error("No se pudo registrar. Verifica que el correo no esté ya en uso.")
            } else {
                RegisterResult.Error("Error del servidor (${response.code()})")
            }
        } catch (e: Exception) {
            RegisterResult.Error("No se pudo conectar con el servidor: ${e.message}")
        }
    }
}
