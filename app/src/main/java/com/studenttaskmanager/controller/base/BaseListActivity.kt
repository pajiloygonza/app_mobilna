package com.studenttaskmanager.controller.base

import android.os.Bundle
import androidx.annotation.StringRes
import com.studenttaskmanager.databinding.ActivityListBinding
import com.studenttaskmanager.model.entity.Identifiable
import com.studenttaskmanager.view.common.StateView
import com.studenttaskmanager.view.common.UiState
import kotlinx.coroutines.Job

/**
 * Контроллер экрана-списка. Берёт на себя загрузку, состояния loading/empty/error,
 * повтор и обновление при возврате на экран. Наследник говорит только,
 * ЧТО загрузить ([loadItems]) и КАК показать ([showItems]).
 */
abstract class BaseListActivity<T : Identifiable> : BaseActivity() {

    protected lateinit var binding: ActivityListBinding
    private lateinit var stateView: StateView
    private var loadJob: Job? = null

    @get:StringRes
    protected abstract val emptyTextRes: Int

    @get:StringRes
    protected abstract val addButtonDescriptionRes: Int

    protected abstract fun screenTitle(): CharSequence

    /** Подключить адаптер к binding.recycler. */
    protected abstract fun setupList()

    protected abstract suspend fun loadItems(): List<T>

    protected abstract fun showItems(items: List<T>)

    protected abstract fun onAddClicked()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityListBinding.inflate(layoutInflater)
        setContentRoot(binding.root, binding.appBar.toolbar, screenTitle())

        stateView = StateView(binding.state, binding.recycler).apply {
            emptyTextRes = this@BaseListActivity.emptyTextRes
            setOnRetryListener { reload() }
        }
        binding.addButton.contentDescription = getString(addButtonDescriptionRes)
        binding.addButton.setOnClickListener { onAddClicked() }
        setupList()
    }

    /** Обновляем при каждом возврате: запись могли создать, изменить или удалить. */
    override fun onStart() {
        super.onStart()
        reload()
    }

    protected fun reload() {
        loadJob?.cancel()
        stateView.showLoading()
        loadJob = launchSafely(onError = stateView::showError) {
            val items = loadItems()
            val state = UiState.ofList(items)
            if (state is UiState.Content) showItems(state.data)
            stateView.render(state)
        }
    }
}
