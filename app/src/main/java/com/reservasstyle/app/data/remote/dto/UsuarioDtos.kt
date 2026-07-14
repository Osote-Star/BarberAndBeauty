package com.reservasstyle.app.data.remote.dto

/**
 * Coincide con lo que devuelve GET /api/Auth/Usuarios (serializa la entidad
 * Usuario.cs directamente). No se declara "contrasenaHash" a propósito:
 * Gson simplemente ignora ese campo del JSON, así nunca llega a memoria
 * en la app como texto plano/hash.
 */
data class UsuarioResponse(
    val idUsuario: Int,
    val nombre: String,
    val apellido: String,
    val email: String,
    val telefono: String?,
    val fotoPerfil: String?,
    val fechaRegistro: String,
    val estado: Boolean,
    val idRol: Int
)
