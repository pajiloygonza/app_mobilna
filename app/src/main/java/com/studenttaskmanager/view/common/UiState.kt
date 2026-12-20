package com.studenttaskmanager.view.common

/**
 * Состояние экрана. Запечатанная иерархия: `when` в [StateView.render]
 * обязан обработать каждый вариант, компилятор не даст забыть новый.
 */
sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data object Empty : UiState<Nothing>
    data class Content<T>(val data: T) : UiState<T>
    data class Error(val error: Throwable) : UiState<Nothing>

    companion object {
        fun <T> ofList(items: List<T>): UiState<List<T>> =
            if (items.isEmpty()) Empty else Content(items)
    }
}
