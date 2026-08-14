package com.reservasstyle.app.ui.reservar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.reservasstyle.app.data.remote.dto.CitaRequest
import com.reservasstyle.app.data.repository.CitaRepository
import com.reservasstyle.app.data.repository.RepoResult
import com.reservasstyle.app.ui.common.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ReservarCitaViewModel(
    private val citaRepository: CitaRepository
) : ViewModel() {

    private val _horariosState = MutableStateFlow<UiState<List<String>>>(UiState.Loading)
    val horariosState: StateFlow<UiState<List<String>>> = _horariosState

    private val _reservaState = MutableStateFlow<UiState<Boolean>?>(null)
    val reservaState: StateFlow<UiState<Boolean>?> = _reservaState

    fun obtenerHorariosDisponibles(idBarbero: Int, fecha: String) {
        viewModelScope.launch {
            _horariosState.value = UiState.Loading
            // Aquí luego conectarás: citaRepository.obtenerHorariosDisponibles(idBarbero, fecha)
            val horariosSimulados = listOf("09:00", "09:30", "10:00", "10:30", "11:00", "11:30")
            _horariosState.value = UiState.Success(horariosSimulados)
        }
    }

    // Nota: Cambiamos servicio y barbero de String a Int para mandarle los IDs a la API
    fun crearReserva(idServicio: Int, idBarbero: Int, fecha: String, horaInicio: String) {
        viewModelScope.launch {
            _reservaState.value = UiState.Loading

            // Calculamos la hora de fin (ej. 30 minutos después)
            val horaFin = calcularHoraFin(horaInicio)

            // SOLUCIÓN: Agregamos los segundos para que C# (System.TimeSpan) lo acepte felizmente
            val horaInicioConSegundos = "$horaInicio:00"
            val horaFinConSegundos = "$horaFin:00"

            val peticion = CitaRequest(
                idCliente = 5, // Recuerda que este ID debe existir en tu base de datos real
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
    private fun calcularHoraFin(horaInicio: String): String {
        return try {
            val partes = horaInicio.split(":")
            var horas = partes[0].toInt()
            var minutos = partes[1].toInt()

            minutos += 30
            if (minutos >= 60) {
                horas += 1
                minutos -= 60
            }
            String.format("%02d:%02d", horas, minutos)
        } catch (e: Exception) {
            "00:00"
        }
    }
}