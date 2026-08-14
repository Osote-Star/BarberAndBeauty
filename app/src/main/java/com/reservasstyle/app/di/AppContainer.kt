package com.reservasstyle.app.di

import android.content.Context
import com.reservasstyle.app.data.remote.ApiService
import com.reservasstyle.app.data.remote.RetrofitClient
import com.reservasstyle.app.data.repository.AuthRepository
import com.reservasstyle.app.data.repository.CitaRepository
import com.reservasstyle.app.data.repository.DeviceRepository
import com.reservasstyle.app.data.repository.ServicioRepository
import com.reservasstyle.app.data.repository.UsuarioRepository
import com.reservasstyle.app.data.session.SessionManager

/**
 * Contenedor manual de dependencias (sin Hilt/Koin): crea una sola vez cada
 * pieza (SessionManager, ApiService, Repositorios) y las reparte a quien las
 * necesite, en vez de que cada pantalla construya las suyas por su cuenta.
 *
 * Se instancia una única vez en BarberiaApplication y se obtiene desde
 * cualquier Activity/Composable vía `(application as BarberiaApplication).container`.
 *
 * Cuando el proyecto crezca mucho, este es el punto exacto donde migrar a
 * Hilt: cada `val xRepository` de aquí se vuelve un `@Provides` en un Module.
 */
class AppContainer(context: Context) {

    val sessionManager: SessionManager = SessionManager(context)

    private val apiService: ApiService = RetrofitClient.create(sessionManager)

    val authRepository: AuthRepository by lazy { AuthRepository(apiService) }
    val citaRepository: CitaRepository by lazy { CitaRepository(apiService) }
    val servicioRepository: ServicioRepository by lazy { ServicioRepository(apiService) }
    val usuarioRepository: UsuarioRepository by lazy { UsuarioRepository(apiService) }
    val deviceRepository: DeviceRepository by lazy { DeviceRepository(apiService) }
}
