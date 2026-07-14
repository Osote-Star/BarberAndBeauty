package com.reservasstyle.app.data.remote.dto

/**
 * Coincide con lo que devuelve GET /api/Cita (serializa la entidad Cita.cs
 * directamente, con camelCase por la config por defecto de ASP.NET Core).
 *
 * fecha, horaInicio y horaFin llegan como String (formato ISO / TimeSpan de
 * .NET). Se dejan como String a propósito: cuando implementes la lógica real
 * de la pantalla, decide ahí el formato/parse que necesites (ej. con
 * kotlinx-datetime o java.time), en vez de asumirlo de antemano aquí.
 */
data class CitaResponse(
    val idCita: Int,
    val idCliente: Int,
    val idEmpleado: Int,
    val idServicioSucursal: Int,
    val fecha: String,
    val horaInicio: String,
    val horaFin: String,
    val estado: String?,
    val fechaCreacion: String
)

/**
 * Coincide con CitaDTO.cs, usado para crear/editar una cita (POST/PUT).
 * Aún no se usa en ningún ViewModel: es el molde listo para cuando
 * implementes el formulario de "nueva cita".
 */
data class CitaRequest(
    val idCliente: Int,
    val idEmpleado: Int,
    val idServicioSucursal: Int,
    val fecha: String,
    val horaInicio: String,
    val horaFin: String,
    val estado: String
)
