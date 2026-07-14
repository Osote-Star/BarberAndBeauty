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
        setContent {
            BarberiaWearTheme {
                WearNavGraph()
            }
        }
    }
}
