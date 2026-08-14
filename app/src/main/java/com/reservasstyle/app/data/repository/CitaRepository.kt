package com.reservasstyle.app.data.repository

import com.reservasstyle.app.data.remote.ApiService
import com.reservasstyle.app.data.remote.dto.CitaRequest
import com.reservasstyle.app.data.remote.dto.CitaResponse

class CitaRepository(
    private val apiService: ApiService
) {
    suspend fun getCitas(): RepoResult<List<CitaResponse>> =
        safeApiCall { apiService.getCitas() }

    suspend fun eliminarCita(id: Int): RepoResult<String> =
        safeApiCall { apiService.deleteCita(id) }

    // 2. NUEVA FUNCIÓN PARA ENVIAR LA RESERVA AL SERVIDOR
    suspend fun crearCita(nuevaCita: CitaRequest): RepoResult<Unit> =
        safeApiCall { apiService.crearCita(nuevaCita) }

    suspend fun getHorariosDisponibles(empleadoId: Int, servicioSucursalId: Int, fecha: String): RepoResult<List<String>> =
        safeApiCall { apiService.getHorariosDisponibles(empleadoId, servicioSucursalId, fecha) }
}
