package com.studenttaskmanager.view.common

import android.content.res.ColorStateList
import android.view.View
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.studenttaskmanager.R
import com.studenttaskmanager.databinding.ViewStateBinding

/**
 * Pokazuje jeden ze stanów (ładowanie / pusto / błąd / brak internetu / treść)
 * nad treścią ekranu. Układ — res/layout/view_state.xml.
 *
 * @param skeleton szkielet listy zamiast kółka ładowania (listy); null — kółko.
 */
class StateView(
    private val binding: ViewStateBinding,
    private vararg val content: View,
    private val skeleton: View? = null,
) {
    /** Opis stanu „pusto”: ikona, tytuł, tekst i opcjonalny przycisk. */
    data class Empty(
        @DrawableRes val icon: Int,
        @StringRes val title: Int,
        val message: CharSequence,
        @StringRes val actionText: Int? = null,
        @DrawableRes val actionIcon: Int? = null,
        val action: (() -> Unit)? = null,
    )

    var empty: Empty? = null
    private var onRetry: (() -> Unit)? = null

    fun setOnRetryListener(action: () -> Unit) {
        onRetry = action
    }

    fun render(state: UiState<*>) {
        val loading = state is UiState.Loading
        binding.progress.isVisible = loading && skeleton == null
        skeleton?.isVisible = loading
        binding.messageGroup.isVisible = state is UiState.Empty || state is UiState.Error || state is UiState.NoInternet
        content.forEach { it.isVisible = state is UiState.Content<*> }

        when (state) {
            UiState.Empty -> empty?.let(::showEmpty)
            is UiState.Error -> showErrorMessage(state.error)
            UiState.NoInternet -> showOffline()
            UiState.Loading, is UiState.Content<*> -> Unit
        }
    }

    fun showLoading() = render(UiState.Loading)

    fun showContent() = render(UiState.Content(Unit))

    fun showError(error: Throwable) = render(UiState.ofError(error))

    private fun showEmpty(config: Empty) {
        setMessage(config.icon, R.color.stm_primary_container, R.color.stm_on_primary_container, config.title, config.message)
        val action = config.action
        binding.actionButton.isVisible = action != null && config.actionText != null
        if (action != null && config.actionText != null) {
            binding.actionButton.setText(config.actionText)
            config.actionIcon?.let(binding.actionButton::setIconResource) ?: binding.actionButton.setIcon(null)
            binding.actionButton.setOnClickListener { action() }
        }
        binding.linkButton.isVisible = false
    }

    private fun showErrorMessage(error: Throwable) {
        val context = binding.root.context
        setMessage(R.drawable.ic_error, R.color.stm_error_container, R.color.stm_error,
            R.string.state_error_title, error.toUserMessage(context))
        showRetry()
        binding.linkButton.isVisible = true
        binding.linkButton.setOnClickListener {
            MaterialAlertDialogBuilder(context)
                .setTitle(R.string.state_details)
                .setMessage(error.toString())
                .setPositiveButton(android.R.string.ok, null)
                .show()
        }
    }

    private fun showOffline() {
        val context = binding.root.context
        setMessage(R.drawable.ic_wifi_off, R.color.stm_surface_variant, R.color.stm_on_surface_variant,
            R.string.state_offline_title, context.getString(R.string.state_offline_text))
        showRetry()
        binding.linkButton.isVisible = false
    }

    private fun showRetry() {
        binding.actionButton.isVisible = onRetry != null
        binding.actionButton.setText(R.string.state_retry)
        binding.actionButton.setIconResource(R.drawable.ic_refresh)
        binding.actionButton.setOnClickListener { onRetry?.invoke() }
    }

    private fun setMessage(@DrawableRes icon: Int, bg: Int, fg: Int, @StringRes title: Int, message: CharSequence) {
        val context = binding.root.context
        binding.iconCircle.backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(context, bg))
        binding.stateIcon.setImageResource(icon)
        binding.stateIcon.imageTintList = ColorStateList.valueOf(ContextCompat.getColor(context, fg))
        binding.stateTitle.setText(title)
        binding.stateMessage.text = message
    }
}
