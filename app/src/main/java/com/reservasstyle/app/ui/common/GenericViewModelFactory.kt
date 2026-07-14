package com.reservasstyle.app.ui.common

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

/**
 * Una sola Factory genérica para TODOS los ViewModels de la app.
 * Reemplaza la necesidad de escribir una *Factory por cada pantalla nueva.
 *
 * Uso en un Composable:
 *   val viewModel: CitasViewModel = viewModel(
 *       factory = GenericViewModelFactory { CitasViewModel(container.citaRepository) }
 *   )
 */
class GenericViewModelFactory<T : ViewModel>(
    private val creator: () -> T
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <VM : ViewModel> create(modelClass: Class<VM>): VM = creator() as VM
}
