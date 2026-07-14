package com.reservasstyle.wear.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.wear.compose.navigation.SwipeDismissableNavHost
import androidx.wear.compose.navigation.composable
import androidx.wear.compose.navigation.rememberSwipeDismissableNavController
import com.reservasstyle.wear.presentation.citas.CitaDetailScreen
import com.reservasstyle.wear.presentation.citas.CitasListScreen
import com.reservasstyle.wear.presentation.citas.citasWearMock

private const val ROUTE_LIST = "citas_list"
private const val ROUTE_DETAIL = "citas_detail/{citaId}"

@Composable
fun WearNavGraph() {
    val navController = rememberSwipeDismissableNavController()

    SwipeDismissableNavHost(navController = navController, startDestination = ROUTE_LIST) {
        composable(ROUTE_LIST) {
            CitasListScreen(onCitaClick = { cita ->
                navController.navigate("citas_detail/${cita.id}")
            })
        }
        composable(ROUTE_DETAIL) { backStackEntry ->
            val id = backStackEntry.arguments?.getString("citaId")?.toIntOrNull()
            val cita = citasWearMock.firstOrNull { it.id == id } ?: citasWearMock.first()
            CitaDetailScreen(cita)
        }
    }
}
