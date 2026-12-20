package com.studenttaskmanager.controller.base

import android.app.Activity
import android.view.View
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.button.MaterialButton
import com.google.android.material.snackbar.Snackbar
import com.studenttaskmanager.R
import com.studenttaskmanager.controller.Tab
import com.studenttaskmanager.model.entity.SoftDeletable
import com.studenttaskmanager.model.repository.CrudRepository
import com.studenttaskmanager.view.common.DeleteDialogs
import com.studenttaskmanager.view.common.StateView
import com.studenttaskmanager.view.common.toUserMessage
import kotlinx.coroutines.Job

/**
 * Kontroler ekranu szczegółów (studenta albo zadania). Wspólne:
 * - ładowanie przy każdym pokazaniu (po edycji dane muszą być świeże),
 * - dolna nawigacja z zaznaczoną zakładką,
 * - usuwanie dwustopniowe: „Usuń” → archiwum, z dialogu „Usuń trwale…” → potwierdzenie z checkboxem,
 * - rekord w archiwum: „Przywróć” zamiast „Edytuj”, „Usuń” od razu trwale.
 */
abstract class BaseDetailsActivity<T : SoftDeletable> : BaseActivity() {

    protected abstract val kind: OperationResult.Kind
    protected abstract val tab: Tab
    protected abstract val repository: CrudRepository<T>
    protected abstract val stateView: StateView
    protected abstract val primaryButton: MaterialButton
    protected abstract val deleteButton: MaterialButton
    protected abstract val bottomNav: BottomNavigationView

    protected val itemId: Long by lazy { intent.getLongExtra(EXTRA_ID, -1) }
    protected var item: T? = null
        private set
    private var loadJob: Job? = null

    protected val results by lazy {
        ResultLauncher(
            caller = this,
            owner = this,
            snackbarHost = { primaryButton.rootView },
            snackbarAnchor = { bottomNav },
            onChanged = { load() },
        )
    }

    /** Pobiera rekord i wszystko, czego ekran potrzebuje; zwraca rekord. */
    protected abstract suspend fun fetch(id: Long): T

    protected abstract fun show(item: T)

    protected abstract fun onEdit(item: T)

    protected abstract fun archiveMessage(item: T): CharSequence

    protected abstract fun hardDeleteMessage(item: T): CharSequence

    /** Wywołać w onCreate podklasy po setContentView. */
    protected fun setupDetails(root: View, toolbar: MaterialToolbar) {
        results // rejestracja launchera przed STARTED
        applySystemInsets(root, padBottom = false)
        setupBackNavigation(toolbar)
        Tab.bind(bottomNav, tab, this)
        stateView.setOnRetryListener { load() }
        primaryButton.setOnClickListener {
            val current = item ?: return@setOnClickListener
            if (current.isArchived) restore() else onEdit(current)
        }
        deleteButton.setOnClickListener {
            val current = item ?: return@setOnClickListener
            if (current.isArchived) confirmHardDelete(current) else confirmArchive(current)
        }
    }

    override fun onStart() {
        super.onStart()
        bottomNav.selectedItemId = tab.menuId
        load()
    }

    protected fun load() {
        loadJob?.cancel()
        if (item == null) stateView.showLoading()
        loadJob = launchSafely(onError = stateView::showError) {
            val loaded = fetch(itemId)
            item = loaded
            show(loaded)
            primaryButton.setText(if (loaded.isArchived) R.string.action_restore else R.string.action_edit)
            primaryButton.setIconResource(if (loaded.isArchived) R.drawable.ic_unarchive else R.drawable.ic_edit)
            stateView.showContent()
        }
    }

    private fun confirmArchive(current: T) = DeleteDialogs.showArchive(
        context = this,
        message = archiveMessage(current),
        onArchive = { finishWith(OperationResult.Operation.ARCHIVED) { repository.archive(itemId) } },
        onDeleteForever = { confirmHardDelete(current) },
    )

    private fun confirmHardDelete(current: T) = DeleteDialogs.showHardDelete(
        context = this,
        message = hardDeleteMessage(current),
        onConfirm = { finishWith(OperationResult.Operation.DELETED) { repository.deletePermanently(itemId) } },
    )

    private fun restore() {
        primaryButton.isEnabled = false
        launchSafely(onError = ::showActionError) {
            repository.restore(itemId)
            primaryButton.isEnabled = true
            results.show(OperationResult(kind, OperationResult.Operation.RESTORED, itemId))
        }
    }

    /** Wykonuje operację i wraca na poprzedni ekran, który pokaże Snackbar (z „Cofnij” dla archiwum). */
    private fun finishWith(operation: OperationResult.Operation, action: suspend () -> Unit) {
        deleteButton.isEnabled = false
        launchSafely(onError = ::showActionError) {
            action()
            setResult(Activity.RESULT_OK, OperationResult(kind, operation, itemId).toIntent())
            finish()
        }
    }

    private fun showActionError(error: Throwable) {
        primaryButton.isEnabled = true
        deleteButton.isEnabled = true
        Snackbar.make(primaryButton, error.toUserMessage(this), Snackbar.LENGTH_LONG)
            .setAnchorView(bottomNav)
            .show()
    }

    companion object {
        const val EXTRA_ID = "id"
    }
}
