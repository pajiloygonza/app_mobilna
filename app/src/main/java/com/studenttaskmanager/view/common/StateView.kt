package com.studenttaskmanager.view.common

import android.view.View
import androidx.annotation.StringRes
import androidx.core.view.isVisible
import com.studenttaskmanager.databinding.ViewStateBinding

/**
 * Показывает одно из состояний (загрузка / пусто / ошибка / содержимое)
 * поверх содержимого экрана. Разметка — res/layout/view_state.xml.
 */
class StateView(
    private val binding: ViewStateBinding,
    private vararg val content: View,
) {
    @StringRes
    var emptyTextRes: Int = 0

    fun setOnRetryListener(action: () -> Unit) {
        binding.retryButton.setOnClickListener { action() }
    }

    fun render(state: UiState<*>) {
        binding.progress.isVisible = state is UiState.Loading
        binding.emptyGroup.isVisible = state is UiState.Empty
        binding.errorGroup.isVisible = state is UiState.Error
        content.forEach { it.isVisible = state is UiState.Content<*> }

        when (state) {
            is UiState.Empty -> if (emptyTextRes != 0) binding.emptyText.setText(emptyTextRes)
            is UiState.Error -> binding.errorText.text = state.error.toUserMessage(binding.root.context)
            UiState.Loading, is UiState.Content<*> -> Unit
        }
    }

    fun showLoading() = render(UiState.Loading)

    fun showContent() = render(UiState.Content(Unit))

    fun showError(error: Throwable) = render(UiState.Error(error))
}
