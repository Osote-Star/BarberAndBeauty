package com.reservasstyle.wear.presentation.citas

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.foundation.lazy.items
import androidx.wear.compose.material.Chip
import androidx.wear.compose.material.ChipDefaults
import androidx.wear.compose.material.Text

/**
 * Datos de ejemplo (mock) — solo diseño
 */
data class CitaWear(val id: Int, val hora: String, val cliente: String, val servicio: String)

val citasWearMock = listOf(
    CitaWear(1, "10:00", "Juan Pérez", "Corte + Barba"),
    CitaWear(2, "11:30", "Luis Rodríguez", "Corte clásico"),
    CitaWear(3, "13:00", "Marco Díaz", "Diseño de barba")
)

@Composable
fun CitasListScreen(onCitaClick: (CitaWear) -> Unit) {
    ScalingLazyColumn(modifier = Modifier.fillMaxSize()) {
        item { Text("Citas de hoy") }

        items(citasWearMock) { cita ->
            Chip(
                onClick = { onCitaClick(cita) },
                label = { Text("${cita.hora} · ${cita.cliente}") },
                colors = ChipDefaults.primaryChipColors()
            )
        }
    }
}
