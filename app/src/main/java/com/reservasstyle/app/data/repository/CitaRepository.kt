package com.reservasstyle.app.data.repository

import com.reservasstyle.app.data.remote.ApiService
import com.reservasstyle.app.data.remote.dto.CitaResponse

/**
 * GET ya está conectado al backend real (api/Cita). ELIMINAR también.
 * Falta implementar CREAR/EDITAR cuando diseñes el formulario de "nueva cita"
 * (el endpoint ya existe en la API: POST/PUT api/Cita, ver ApiService.kt).
 */
class CitaRepository(
    private val apiService: ApiService
) {
    suspend fun getCitas(): RepoResult<List<CitaResponse>> =
        safeApiCall { apiService.getCitas() }

    suspend fun eliminarCita(id: Int): RepoResult<String> =
        safeApiCall { apiService.deleteCita(id) }
}
