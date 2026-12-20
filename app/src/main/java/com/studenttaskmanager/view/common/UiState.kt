package com.studenttaskmanager.view.common

/**
 * Stan ekranu. Hierarchia zamknięta: `when` w [StateView.render] musi obsłużyć
 * każdy wariant, kompilator nie pozwoli zapomnieć o nowym.
 */
sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data object Empty : UiState<Nothing>
    data class Content<T>(val data: T) : UiState<T>
    data class Error(val error: Throwable) : UiState<Nothing>
    data object NoInternet : UiState<Nothing>

    companion object {
        fun <T> ofList(items: List<T>): UiState<List<T>> =
            if (items.isEmpty()) Empty else Content(items)

        /** IOException (brak sieci, timeout) → NoInternet, reszta → Error. */
        fun ofError(error: Throwable): UiState<Nothing> =
            if (error.isNetworkError()) NoInternet else Error(error)
    }
}
