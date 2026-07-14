package com.reservasstyle.app.domain.model

/**
 * Roles contemplados por el sistema.
 *
 * ASUNCIÓN A VALIDAR: el backend no envía el nombre del rol en el login
 * (solo `idRol`), así que aquí se mapea el id -> rol.
 * Verifica en tu tabla "Roles" de la base de datos qué IdRol corresponde
 * a "Administrador" y cuál a "Operador", y ajusta el mapeo si es necesario.
 */
enum class UserRole {
    ADMINISTRADOR,
    OPERADOR,
    DESCONOCIDO;

    companion object {
        fun fromIdRol(idRol: Int): UserRole = when (idRol) {
            1 -> ADMINISTRADOR
            2 -> OPERADOR
            else -> DESCONOCIDO
        }
    }
}

/**
 * Representa la sesión activa del usuario autenticado.
 */
data class UserSession(
    val email: String,
    val token: String,
    val role: UserRole
)
