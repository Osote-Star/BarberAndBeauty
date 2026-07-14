package com.reservasstyle.app

import android.app.Application
import com.reservasstyle.app.di.AppContainer

/**
 * Registra esta clase en AndroidManifest.xml con android:name=".BarberiaApplication"
 * (ya viene configurado en el manifest de este esqueleto).
 */
class BarberiaApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(applicationContext)
    }
}
