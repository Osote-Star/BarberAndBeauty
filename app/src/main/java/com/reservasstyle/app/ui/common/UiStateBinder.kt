package com.reservasstyle.app.ui.common

import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView

/**
 * Reemplaza a UiStateContent.kt (Compose): en vez de un @Composable que
 * decide qué dibujar según el estado, este helper alterna la visibilidad de
 * las vistas ya infladas del layout XML (progressBar / layoutError /
 * contenido), y deja que cada Fragment le pase el contenido a mostrar.
 *
 * Uso típico en un Fragment:
 *   renderUiState(
 *       state = uiState,
 *       progressBar = binding.progressBar,
 *       errorContainer = binding.layoutError,
 *       errorText = binding.textError,
 *       retryButton = binding.buttonReintentar,
 *       onRetry = viewModel::cargarCitas,
 *       contentViews = listOf(binding.recyclerCitas, binding.textVacio)
 *   ) { data -> mostrarContenido(data) }
 */
fun <T> renderUiState(
    state: UiState<T>,
    progressBar: ProgressBar,
    errorContainer: View,
    errorText: TextView,
    retryButton: Button,
    onRetry: () -> Unit,
    contentViews: List<View>,
    onSuccess: (T) -> Unit
) {
    retryButton.setOnClickListener { onRetry() }

    when (state) {
        is UiState.Loading -> {
            progressBar.visibility = View.VISIBLE
            errorContainer.visibility = View.GONE
            contentViews.forEach { it.visibility = View.GONE }
        }

        is UiState.Error -> {
            progressBar.visibility = View.GONE
            errorContainer.visibility = View.VISIBLE
            errorText.text = state.message
            contentViews.forEach { it.visibility = View.GONE }
        }

        is UiState.Success -> {
            progressBar.visibility = View.GONE
            errorContainer.visibility = View.GONE
            onSuccess(state.data)
        }
    }
}
