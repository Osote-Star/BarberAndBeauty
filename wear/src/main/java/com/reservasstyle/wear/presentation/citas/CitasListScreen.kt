package com.reservasstyle.wear.presentation.citas

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.foundation.lazy.items
import androidx.wear.compose.material.Chip
import androidx.wear.compose.material.ChipDefaults
import androidx.wear.compose.material.Text
import com.reservasstyle.wear.data.WearCitaApi
import com.reservasstyle.wear.data.WearSessionStore

/**
 * Datos de ejemplo (mock) — solo diseño
 */
data class CitaWear(val id: Int, val hora: String, val cliente: String, val servicio: String, val fecha: String, val estado: String?)

@Composable
fun CitasListScreen(sessions: WearSessionStore, onCitaClick: (CitaWear) -> Unit) {
    var citas by remember { mutableStateOf<List<CitaWear>>(emptyList()) }
    var error by remember { mutableStateOf<String?>(null) }
    val session = sessions.get()
    LaunchedEffect(session?.token) {
        if (session == null) return@LaunchedEffect
        WearCitaApi(sessions).getCitas().onSuccess { respuesta ->
            citas = respuesta.filter { it.idEmpleado == session.userId }.map {
                CitaWear(it.idCita, it.horaInicio.take(5), "Cliente #${it.idCliente}", "Servicio #${it.idServicioSucursal}", it.fecha.take(10), it.estado)
            }
        }.onFailure { error = it.message ?: "No se pudieron cargar las citas" }
    }
    ScalingLazyColumn(modifier = Modifier.fillMaxSize()) {
        item { Text(if (session == null) "Inicia sesión en el móvil" else "Mis citas") }
        error?.let { item { Text(it) } }
        if (session != null && citas.isEmpty() && error == null) item { Text("No tienes citas asignadas.") }

        items(citas) { cita ->
            Chip(
                onClick = { onCitaClick(cita) },
                label = { Text("${cita.hora} · ${cita.cliente}") },
                secondaryLabel = { Text(cita.estado ?: "Pendiente") },
                colors = ChipDefaults.primaryChipColors()
            )
        }
    }
}
