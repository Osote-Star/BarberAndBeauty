package com.reservasstyle.app.data.remote.dto

/**
 * Coincide con ServicioDetalleDTO.cs, devuelto por GET /api/Servicios/detalle.
 * Es el endpoint "listo para usarse tal cual" para la pantalla de Servicios:
 * ya trae nombre, sucursal, dirección, horario y precio en un solo objeto.
 */
data class ServicioDetalleResponse(
    val idServicioSucursal: Int,
    val duracionMinutos: Int,
    val nombreServicio: String,
    val sucursal: String,
    val direccion: String,
    val diaSemana: String,
    val horaApertura: String,
    val horaCierre: String,
    val precio: Double,
    val imagen: String?
)
