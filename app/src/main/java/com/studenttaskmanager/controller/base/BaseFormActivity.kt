package com.studenttaskmanager.controller.base

import android.widget.Button
import android.widget.Toast
import androidx.annotation.StringRes
import com.google.android.material.snackbar.Snackbar
import com.studenttaskmanager.view.common.StateView
import com.studenttaskmanager.view.common.toUserMessage

/**
 * Контроллер формы (шаблонный метод):
 * 1. [loadInitialData] — подготовить форму (для редактирования — загрузить запись);
 * 2. [validate] — проверить поля;
 * 3. [save] — сохранить через репозиторий и закрыть экран.
 * Состояния загрузки, ошибки и повтора — здесь, а не в каждом наследнике.
 */
abstract class BaseFormActivity : BaseActivity() {

    protected abstract val stateView: StateView
    protected abstract val saveButton: Button

    @get:StringRes
    protected abstract val savedMessageRes: Int

    /** По умолчанию загружать нечего (форма создания). */
    protected open suspend fun loadInitialData() = Unit

    protected abstract fun validate(): Boolean

    protected abstract suspend fun save()

    /** Вызывать из onCreate наследника после setContentRoot. */
    protected fun setupForm() {
        stateView.setOnRetryListener { loadForm() }
        saveButton.setOnClickListener { onSaveClicked() }
        loadForm()
    }

    private fun loadForm() {
        stateView.showLoading()
        saveButton.isEnabled = false
        launchSafely(onError = stateView::showError) {
            loadInitialData()
            stateView.showContent()
            saveButton.isEnabled = true
        }
    }

    private fun onSaveClicked() {
        if (!validate()) return
        saveButton.isEnabled = false
        launchSafely(onError = ::onSaveFailed) {
            save()
            Toast.makeText(this, savedMessageRes, Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun onSaveFailed(error: Throwable) {
        saveButton.isEnabled = true
        Snackbar.make(saveButton, error.toUserMessage(this), Snackbar.LENGTH_LONG).show()
    }
}
