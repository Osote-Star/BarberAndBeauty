package com.reservasstyle.app.data.remote.dto

/**
 * Coincide exactamente con LoginDTO del backend (.NET):
 * Aplicacion-ReservasStyle/DTOs/LoginDTO.cs
 */
data class LoginRequest(
    val Email: String,
    val Password: String
)

/**
 * Coincide con la respuesta del endpoint POST /api/Auth/login
 * (AuthController.Login -> Ok(new { token, user.Email, user.IdRol }))
 */
data class LoginResponse(
    val token: String,
    val email: String,
    val idRol: Int,
    val idUsuario: Int
)
