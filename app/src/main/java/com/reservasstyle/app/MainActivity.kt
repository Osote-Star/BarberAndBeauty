package com.reservasstyle.app

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.fragment.NavHostFragment
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.reservasstyle.app.di.AppContainer
import com.reservasstyle.app.ui.servicios.ServiciosFragment
import androidx.navigation.ui.setupWithNavController

/**
 * Activity única (Single-Activity + Navigation Component con layouts XML).
 * Todo el flujo (login -> menú principal -> pantallas) vive dentro del
 * NavHostFragment alojado en activity_main.xml, controlado por
 * res/navigation/nav_graph_root.xml.
 * Las dependencias (repositorios, sesión) vienen del AppContainer de la Application.
 */
class MainActivity : AppCompatActivity() {

    companion object { const val EXTRA_CITA_ID = "citaId" }

    val container: AppContainer
        get() = (application as BarberiaApplication).container

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHostFragment.navController

        // Decide el punto de entrada (Login o Main) según si ya existe sesión
        // guardada, igual que hacía AppNavGraph.kt con Compose Navigation.
        val navGraph = navController.navInflater.inflate(R.navigation.nav_graph_root)
        navGraph.setStartDestination(
            if (container.sessionManager.isLoggedIn()) R.id.mainContainerFragment else R.id.loginFragment
        )
        navController.graph = navGraph
        requestNotificationPermission()

    }

    private fun requestNotificationPermission() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU &&
            checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 100)
        }
    }
}
