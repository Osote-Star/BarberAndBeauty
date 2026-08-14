package com.reservasstyle.app.domain.model

/**
 * Roles del sistema, mapeados 1:1 contra la tabla Rol de la base de datos:
 * 1 = Admin, 2 = Cliente, 3 = Empleado.
 */
enum class UserRole(val idRol: Int, val etiqueta: String) {
    ADMINISTRADOR(1, "Administrador"),
    CLIENTE(2, "Cliente"),
    EMPLEADO(3, "Empleado"),
    DESCONOCIDO(-1, "Desconocido");

    companion object {
        fun fromIdRol(idRol: Int): UserRole = entries.firstOrNull { it.idRol == idRol } ?: DESCONOCIDO

        /** Roles que se pueden elegir en el formulario de registro. */
        fun seleccionables(): List<UserRole> = listOf(ADMINISTRADOR, CLIENTE, EMPLEADO)
    }
}

data class UserSession(
    val email: String,
    val token: String,
    val role: UserRole,
    val idUsuario: Int
)
