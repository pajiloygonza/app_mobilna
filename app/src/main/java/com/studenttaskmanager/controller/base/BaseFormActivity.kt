package com.studenttaskmanager.controller.base

import android.app.Activity
import android.view.View
import android.widget.Button
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputLayout
import com.studenttaskmanager.R
import com.studenttaskmanager.model.remote.ApiException
import com.studenttaskmanager.view.common.StateView
import com.studenttaskmanager.view.common.toUserMessage

/**
 * Kontroler formularza (metoda szablonowa):
 * 1. [loadInitialData] — przygotować formularz (przy edycji pobrać rekord),
 * 2. [validate] — sprawdzić pola,
 * 3. [save] — zapisać przez repozytorium, zwrócić wynik i zamknąć ekran.
 * Błąd 400 z backendu podświetla pola z `fieldErrors` ([serverFields]), 409 — [onConflict].
 * Ładowanie, błąd, ponowienie i przyciski Anuluj/Zapisz — tutaj, nie w każdej podklasie.
 */
abstract class BaseFormActivity : BaseActivity() {

    protected abstract val stateView: StateView
    protected abstract val saveButton: Button
    protected abstract val cancelButton: Button

    /** Domyślnie nie ma czego ładować (formularz dodawania). */
    protected open suspend fun loadInitialData() = Unit

    protected abstract fun validate(): Boolean

    protected abstract suspend fun save(): OperationResult

    /** Nazwy pól DTO z backendu → pola formularza, pod którymi pokazać błąd 400. */
    protected abstract val serverFields: Map<String, TextInputLayout>

    /** Konflikt 409 (np. zajęty e-mail). Zwraca true, jeśli błąd pokazano przy polu. */
    protected open fun onConflict(): Boolean = false

    /** Wywołać w onCreate podklasy po setContentView. */
    protected fun setupForm(root: View, toolbar: MaterialToolbar, title: CharSequence) {
        applySystemInsets(root, padBottom = true)
        toolbar.title = title
        setupBackNavigation(toolbar)
        stateView.setOnRetryListener { loadForm() }
        cancelButton.setOnClickListener { finish() }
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
            val result = save()
            setResult(Activity.RESULT_OK, result.toIntent())
            finish()
        }
    }

    private fun onSaveFailed(error: Throwable) {
        saveButton.isEnabled = true
        val shownAtField = when (error) {
            is ApiException.BadRequest -> showFieldErrors(error.fieldErrors)
            is ApiException.Conflict -> onConflict()
            else -> false
        }
        if (!shownAtField) Snackbar.make(saveButton, error.toUserMessage(this), Snackbar.LENGTH_LONG).show()
    }

    /** Komunikaty serwera są po angielsku — pod polem pokazujemy własny, po polsku. */
    private fun showFieldErrors(fieldErrors: Map<String, String>): Boolean {
        val layouts = fieldErrors.keys.mapNotNull(serverFields::get)
        layouts.forEach { it.error = getString(R.string.error_field_invalid) }
        layouts.firstOrNull()?.requestFocus()
        return layouts.isNotEmpty()
    }
}
