package com.reservasstyle.wear.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.wear.compose.navigation.SwipeDismissableNavHost
import androidx.wear.compose.navigation.composable
import androidx.wear.compose.navigation.rememberSwipeDismissableNavController
import com.reservasstyle.wear.presentation.citas.CitaDetailScreen
import com.reservasstyle.wear.presentation.citas.CitasListScreen
import com.reservasstyle.wear.presentation.citas.CitaWear
import com.reservasstyle.wear.data.WearSessionStore
import androidx.compose.ui.platform.LocalContext

private const val ROUTE_LIST = "citas_list"
private const val ROUTE_DETAIL = "citas_detail/{citaId}"

@Composable
fun WearNavGraph() {
    val navController = rememberSwipeDismissableNavController()
    val context = LocalContext.current.applicationContext
    val sessions = remember(context) { WearSessionStore(context) }
    val selectedCita = remember { mutableStateOf<CitaWear?>(null) }

    SwipeDismissableNavHost(navController = navController, startDestination = ROUTE_LIST) {
        composable(ROUTE_LIST) {
            CitasListScreen(sessions, onCitaClick = { cita ->
                selectedCita.value = cita
                navController.navigate("citas_detail/${cita.id}")
            })
        }
        composable(ROUTE_DETAIL) { backStackEntry ->
            val id = backStackEntry.arguments?.getString("citaId")?.toIntOrNull()
            val cita = selectedCita.value?.takeIf { it.id == id }
            if (cita != null) CitaDetailScreen(cita, sessions)
        }
    }
}
