package com.reservasstyle.app.data.repository

import com.reservasstyle.app.data.remote.ApiService
import com.reservasstyle.app.data.remote.dto.UsuarioResponse

/**
 * GET ya está conectado al backend real (api/Auth/Usuarios).
 * Falta CREAR usuario (POST api/Auth/register, multipart) cuando diseñes esa
 * pantalla. El backend, por ahora, no expone UPDATE/DELETE de usuarios: si tu
 * proyecto los necesita, tendrás que agregarlos primero en la API (.NET).
 */
class UsuarioRepository(
    private val apiService: ApiService
) {
    suspend fun getUsuarios(): RepoResult<List<UsuarioResponse>> =
        safeApiCall { apiService.getUsuarios() }

    suspend fun getEmpleadosAsignables(): RepoResult<List<UsuarioResponse>> =
        safeApiCall { apiService.getEmpleadosAsignables() }
}
