package com.reservasstyle.app.ui.register

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.reservasstyle.app.data.repository.AuthRepository
import com.reservasstyle.app.data.repository.RegisterResult
import com.reservasstyle.app.domain.model.UserRole
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class RegisterUiState(
    val nombre: String = "",
    val apellido: String = "",
    val email: String = "",
    val password: String = "",
    val telefono: String = "",
    val rolSeleccionado: UserRole = UserRole.CLIENTE,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val registroExitoso: Boolean = false
)

class RegisterViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun onNombreChange(v: String) { _uiState.value = _uiState.value.copy(nombre = v, errorMessage = null) }
    fun onApellidoChange(v: String) { _uiState.value = _uiState.value.copy(apellido = v, errorMessage = null) }
    fun onEmailChange(v: String) { _uiState.value = _uiState.value.copy(email = v, errorMessage = null) }
    fun onPasswordChange(v: String) { _uiState.value = _uiState.value.copy(password = v, errorMessage = null) }
    fun onTelefonoChange(v: String) { _uiState.value = _uiState.value.copy(telefono = v, errorMessage = null) }

    fun onRolSeleccionado(rol: UserRole) {
        _uiState.value = _uiState.value.copy(rolSeleccionado = rol, errorMessage = null)
    }

    fun registrar() {
        val s = _uiState.value

        if (s.nombre.isBlank() || s.apellido.isBlank() || s.email.isBlank() || s.password.isBlank()) {
            _uiState.value = s.copy(errorMessage = "Completa nombre, apellido, correo y contraseña")
            return
        }
        if (s.password.length < 8) {
            _uiState.value = s.copy(errorMessage = "La contraseña debe tener al menos 8 caracteres")
            return
        }

        _uiState.value = s.copy(isLoading = true, errorMessage = null)

        viewModelScope.launch {
            when (val result = authRepository.register(
                nombre = s.nombre.trim(),
                apellido = s.apellido.trim(),
                email = s.email.trim(),
                password = s.password,
                idRol = s.rolSeleccionado.idRol,
                telefono = s.telefono.trim().ifBlank { null }
            )) {
                is RegisterResult.Success -> {
                    _uiState.value = _uiState.value.copy(isLoading = false, registroExitoso = true)
                }
                is RegisterResult.Error -> {
                    _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = result.message)
                }
            }
        }
    }
}