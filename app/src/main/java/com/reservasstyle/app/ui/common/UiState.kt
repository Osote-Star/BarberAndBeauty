package com.reservasstyle.app.ui.common

/**
 * Estado genérico para cualquier pantalla que carga datos de la API.
 * Reutilízalo en cada ViewModel nuevo en vez de repetir isLoading/error a mano.
 *
 * Ejemplo de uso en un ViewModel:
 *   private val _state = MutableStateFlow<UiState<List<Cosa>>>(UiState.Loading)
 *   val state: StateFlow<UiState<List<Cosa>>> = _state.asStateFlow()
 *
 * Ejemplo de uso en un Composable:
 *   when (val s = state) {
 *       is UiState.Loading -> CircularProgressIndicator()
 *       is UiState.Success -> ListaDeCosas(s.data)
 *       is UiState.Error   -> ErrorConReintento(s.message, onRetry = ...)
 *   }
 */
sealed class UiState<out T> {
    data object Loading : UiState<Nothing>()
    data class Success<T>(val data: T) : UiState<T>()
    data class Error(val message: String) : UiState<Nothing>()
}
