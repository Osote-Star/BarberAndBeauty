package com.reservasstyle.app.ui.usuarios

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.reservasstyle.app.data.remote.dto.UsuarioResponse
import com.reservasstyle.app.data.repository.RepoResult
import com.reservasstyle.app.data.repository.UsuarioRepository
import com.reservasstyle.app.ui.common.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Ya carga la lista real de usuarios desde la API. Falta implementar a
 * futuro: crear usuario (formulario + POST multipart api/Auth/register).
 * Editar/eliminar usuario requieren primero agregar esos endpoints en la API
 * (.NET), ya que hoy no existen.
 */
class UsuariosViewModel(
    private val usuarioRepository: UsuarioRepository
) : ViewModel() {

    private val _state = MutableStateFlow<UiState<List<UsuarioResponse>>>(UiState.Loading)
    val state: StateFlow<UiState<List<UsuarioResponse>>> = _state.asStateFlow()

    init {
        cargarUsuarios()
    }

    fun cargarUsuarios() {
        _state.value = UiState.Loading
        viewModelScope.launch {
            when (val result = usuarioRepository.getUsuarios()) {
                is RepoResult.Success -> _state.value = UiState.Success(result.data)
                is RepoResult.Error -> _state.value = UiState.Error(result.message)
            }
        }
    }
}
