package com.reservasstyle.app.ui.reservar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.reservasstyle.app.data.remote.dto.CitaRequest
import com.reservasstyle.app.data.repository.CitaRepository
import com.reservasstyle.app.data.repository.ServicioRepository
import com.reservasstyle.app.data.repository.UsuarioRepository
import com.reservasstyle.app.data.repository.RepoResult
import com.reservasstyle.app.data.remote.dto.ServicioDetalleResponse
import com.reservasstyle.app.data.remote.dto.UsuarioResponse
import com.reservasstyle.app.ui.common.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ReservarCitaViewModel(
    private val citaRepository: CitaRepository,
    private val servicioRepository: ServicioRepository,
    private val usuarioRepository: UsuarioRepository,
    private val clienteId: Int
) : ViewModel() {

    private val _horariosState = MutableStateFlow<UiState<List<String>>>(UiState.Loading)
    val horariosState: StateFlow<UiState<List<String>>> = _horariosState

    private val _reservaState = MutableStateFlow<UiState<Boolean>?>(null)
    val reservaState: StateFlow<UiState<Boolean>?> = _reservaState

    private val _serviciosState = MutableStateFlow<UiState<List<ServicioDetalleResponse>>>(UiState.Loading)
    val serviciosState: StateFlow<UiState<List<ServicioDetalleResponse>>> = _serviciosState

    private val _empleadosState = MutableStateFlow<UiState<List<UsuarioResponse>>>(UiState.Loading)
    val empleadosState: StateFlow<UiState<List<UsuarioResponse>>> = _empleadosState

    init {
        cargarServicios()
        cargarEmpleados()
    }

    private fun cargarServicios() = viewModelScope.launch {
        _serviciosState.value = UiState.Loading
        _serviciosState.value = when (val result = servicioRepository.getServiciosDetalle()) {
            is RepoResult.Success -> UiState.Success(result.data)
            is RepoResult.Error -> UiState.Error(result.message)
        }
    }

    private fun cargarEmpleados() = viewModelScope.launch {
        _empleadosState.value = UiState.Loading
        _empleadosState.value = when (val result = usuarioRepository.getEmpleadosAsignables()) {
            is RepoResult.Success -> UiState.Success(result.data)
            is RepoResult.Error -> UiState.Error(result.message)
        }
    }

    fun obtenerHorariosDisponibles(idBarbero: Int, idServicioSucursal: Int, fecha: String) {
        viewModelScope.launch {
            _horariosState.value = UiState.Loading
            _horariosState.value = when (val result = citaRepository.getHorariosDisponibles(idBarbero, idServicioSucursal, fecha)) {
                is RepoResult.Success -> UiState.Success(result.data)
                is RepoResult.Error -> UiState.Error(result.message)
            }
        }
    }

    // Nota: Cambiamos servicio y barbero de String a Int para mandarle los IDs a la API
    fun crearReserva(idServicio: Int, idBarbero: Int, fecha: String, horaInicio: String, duracionMinutos: Int) {
        viewModelScope.launch {
            _reservaState.value = UiState.Loading

            // Calculamos la hora de fin (ej. 30 minutos después)
            val horaFin = calcularHoraFin(horaInicio, duracionMinutos)

            // SOLUCIÓN: Agregamos los segundos para que C# (System.TimeSpan) lo acepte felizmente
            val horaInicioConSegundos = "$horaInicio:00"
            val horaFinConSegundos = "$horaFin:00"

            val peticion = CitaRequest(
                idCliente = clienteId,
                idEmpleado = idBarbero,
                idServicioSucursal = idServicio,
                fecha = "${fecha}T00:00:00.000Z",
                horaInicio = horaInicioConSegundos,
                horaFin = horaFinConSegundos,
                estado = "Pendiente"
            )

            when (val resultado = citaRepository.crearCita(peticion)) {
                is RepoResult.Success -> {
                    _reservaState.value = UiState.Success(true)
                }
                is RepoResult.Error -> {
                    _reservaState.value = UiState.Error(resultado.message)
                }
            }
        }
    }

    // NUEVA: Función para limpiar el estado y prevenir múltiples emisiones de éxito
    fun limpiarEstadoReserva() {
        _reservaState.value = null
    }

    // Función auxiliar para sumar 30 minutos a la hora de inicio
    private fun calcularHoraFin(horaInicio: String, duracionMinutos: Int): String {
        return try {
            val partes = horaInicio.split(":")
            var horas = partes[0].toInt()
            var minutos = partes[1].toInt()

            minutos += duracionMinutos
            horas += minutos / 60
            minutos %= 60
            String.format("%02d:%02d", horas, minutos)
        } catch (e: Exception) {
            "00:00"
        }
    }
}
