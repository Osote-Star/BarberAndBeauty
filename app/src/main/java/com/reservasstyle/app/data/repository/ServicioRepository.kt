package com.reservasstyle.app.data.repository

import com.reservasstyle.app.data.remote.ApiService
import com.reservasstyle.app.data.remote.dto.ServicioDetalleResponse

/**
 * GET ya está conectado al backend real (api/Servicios/detalle).
 * Falta CREAR/EDITAR/ELIMINAR cuando diseñes esas pantallas (los endpoints
 * ya existen en la API, usan multipart/form-data para la imagen).
 */
class ServicioRepository(
    private val apiService: ApiService
) {
    suspend fun getServiciosDetalle(): RepoResult<List<ServicioDetalleResponse>> =
        safeApiCall { apiService.getServiciosDetalle() }
}
