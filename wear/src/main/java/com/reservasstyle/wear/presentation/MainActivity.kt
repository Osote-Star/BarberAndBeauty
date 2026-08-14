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
    companion object { const val EXTRA_CITA_ID = "citaId" }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        com.reservasstyle.wear.notifications.WearPushRegistration(applicationContext).registerCurrentDevice()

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
