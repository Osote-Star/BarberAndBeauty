package com.reservasstyle.wear.presentation.theme

import androidx.compose.runtime.Composable
import androidx.wear.compose.material.Colors
import androidx.wear.compose.material.MaterialTheme

private val WearColors = Colors(
    primary = androidx.compose.ui.graphics.Color(0xFFC9A24B), // dorado, mismo acento que la app phone
    primaryVariant = androidx.compose.ui.graphics.Color(0xFFE0C27A),
    secondary = androidx.compose.ui.graphics.Color(0xFF9E9E9E),
    background = androidx.compose.ui.graphics.Color(0xFF121212),
    onPrimary = androidx.compose.ui.graphics.Color(0xFF121212),
    onBackground = androidx.compose.ui.graphics.Color(0xFFF5F5F5)
)

@Composable
fun BarberiaWearTheme(content: @Composable () -> Unit) {
    MaterialTheme(colors = WearColors, content = content)
}
