package com.reservasstyle.app.ui.servicios

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.reservasstyle.app.data.remote.dto.ServicioDetalleResponse
import com.reservasstyle.app.data.repository.RepoResult
import com.reservasstyle.app.data.repository.ServicioRepository
import com.reservasstyle.app.ui.common.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Ya carga el catálogo real de servicios (con sucursal, horario y precio)
 * desde la API. Falta implementar a futuro: crear/editar servicio.
 */
class ServiciosViewModel(
    private val servicioRepository: ServicioRepository
) : ViewModel() {

    private val _state = MutableStateFlow<UiState<List<ServicioDetalleResponse>>>(UiState.Loading)
    val state: StateFlow<UiState<List<ServicioDetalleResponse>>> = _state.asStateFlow()

    init {
        cargarServicios()
    }

    fun cargarServicios() {
        _state.value = UiState.Loading
        viewModelScope.launch {
            when (val result = servicioRepository.getServiciosDetalle()) {
                is RepoResult.Success -> _state.value = UiState.Success(result.data)
                is RepoResult.Error -> _state.value = UiState.Error(result.message)
            }
        }
    }
}
