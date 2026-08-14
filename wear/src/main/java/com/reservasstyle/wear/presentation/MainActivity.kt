package com.reservasstyle.wear.presentation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.reservasstyle.wear.presentation.navigation.WearNavGraph
import com.reservasstyle.wear.presentation.theme.BarberiaWearTheme

/**
 * Solo diseño ejecutable: lista de citas + detalle, con datos mock.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // SUSCRIPCIÓN FORZADA PARA PRUEBAS (Evita el problema de emparejamiento de emuladores)
        com.google.firebase.messaging.FirebaseMessaging.getInstance().subscribeToTopic("empleado_16")

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 101)
            }
        }

        setContent {
            BarberiaWearTheme {
                WearNavGraph()
            }
        }
    }
}
