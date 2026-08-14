package com.reservasstyle.wear.presentation.citas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material.Text
import androidx.wear.compose.material.Button
import com.reservasstyle.wear.data.WearCitaApi
import com.reservasstyle.wear.data.WearSessionStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Composable
fun CitaDetailScreen(cita: CitaWear, sessions: WearSessionStore) {
    var estado by remember { mutableStateOf(cita.estado ?: "Pendiente") }
    var error by remember { mutableStateOf<String?>(null) }
    fun cambiarEstado(aceptar: Boolean) {
        CoroutineScope(Dispatchers.Main).launch {
            WearCitaApi(sessions).cambiarEstado(cita.id, aceptar)
                .onSuccess { estado = if (aceptar) "Aceptada" else "Declinada" }
                .onFailure { error = it.message ?: "No se pudo actualizar" }
        }
    }
    Column(
        modifier = Modifier.fillMaxSize().padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(cita.cliente)
        Text(cita.servicio)
        Text(cita.hora)
        Text(estado)
        error?.let { Text(it) }
        if (estado.equals("Pendiente", true)) {
            Button(onClick = { cambiarEstado(true) }) { Text("Aceptar") }
            Button(onClick = { cambiarEstado(false) }) { Text("Rechazar") }
        }
    }
}
