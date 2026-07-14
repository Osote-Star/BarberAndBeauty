package com.reservasstyle.app.ui.citas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.reservasstyle.app.data.remote.dto.CitaResponse
import com.reservasstyle.app.data.repository.CitaRepository
import com.reservasstyle.app.data.repository.RepoResult
import com.reservasstyle.app.ui.common.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Ya carga la lista real de citas desde la API al abrir la pantalla.
 * Lo que falta implementar a futuro: crear/editar cita (formulario) y las
 * acciones de negocio sobre cada cita (confirmar, cancelar, reprogramar).
 */
class CitasViewModel(
    private val citaRepository: CitaRepository
) : ViewModel() {

    private val _state = MutableStateFlow<UiState<List<CitaResponse>>>(UiState.Loading)
    val state: StateFlow<UiState<List<CitaResponse>>> = _state.asStateFlow()

    init {
        cargarCitas()
    }

    fun cargarCitas() {
        _state.value = UiState.Loading
        viewModelScope.launch {
            when (val result = citaRepository.getCitas()) {
                is RepoResult.Success -> _state.value = UiState.Success(result.data)
                is RepoResult.Error -> _state.value = UiState.Error(result.message)
            }
        }
    }

    // TODO (a futuro): eliminarCita(id) ya tiene su método listo en CitaRepository,
    // solo falta invocarlo desde un botón/gesto en CitasScreen y refrescar la lista.
}
