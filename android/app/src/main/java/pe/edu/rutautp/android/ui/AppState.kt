package pe.edu.rutautp.android.ui

/** Shared state vocabulary for data-backed screens. */
sealed interface ScreenState<out T> {
    data object Ideal : ScreenState<Nothing>
    data object Loading : ScreenState<Nothing>
    data class Success<T>(val value: T) : ScreenState<T>
    data object Empty : ScreenState<Nothing>
    data class Error(val message: String? = null) : ScreenState<Nothing>
    data object Offline : ScreenState<Nothing>
    data object PermissionDenied : ScreenState<Nothing>
}

enum class AppDestination { Map, Routes, Safety, Profile }
