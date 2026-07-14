package com.reservasstyle.app.data.repository

/**
 * Igual que AuthResult pero genérico, para no repetir el mismo sealed class
 * en cada repositorio nuevo (Citas, Servicios, Usuarios, y los que agregues
 * después).
 */
sealed class RepoResult<out T> {
    data class Success<T>(val data: T) : RepoResult<T>()
    data class Error(val message: String) : RepoResult<Nothing>()
}

/**
 * Envuelve una llamada Retrofit `suspend` y la traduce a RepoResult,
 * centralizando el manejo de errores HTTP/red que antes se repetía a mano
 * en cada repositorio (ver AuthRepository.login para el mismo patrón).
 */
suspend fun <T> safeApiCall(call: suspend () -> retrofit2.Response<T>): RepoResult<T> {
    return try {
        val response = call()
        val body = response.body()
        if (response.isSuccessful && body != null) {
            RepoResult.Success(body)
        } else {
            RepoResult.Error("Error del servidor (${response.code()})")
        }
    } catch (e: Exception) {
        RepoResult.Error("No se pudo conectar con el servidor: ${e.message}")
    }
}
