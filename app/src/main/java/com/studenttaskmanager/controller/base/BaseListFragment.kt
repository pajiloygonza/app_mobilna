package com.studenttaskmanager.controller.base

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.MenuRes
import androidx.annotation.StringRes
import com.studenttaskmanager.R
import com.studenttaskmanager.databinding.FragmentListBinding
import com.studenttaskmanager.model.entity.Identifiable
import com.studenttaskmanager.view.common.StateView
import com.studenttaskmanager.view.common.UiState
import kotlinx.coroutines.Job

/**
 * Kontroler ekranu-listy. Bierze na siebie: pobieranie, stany (szkielet / pusto /
 * błąd / brak internetu), ponowienie, FAB i Snackbar po powrocie z formularza.
 *
 * Podklasa mówi tylko: CO pobrać ([fetch]), JAK przefiltrować ([visibleItems])
 * i JAK pokazać ([showItems]). Zmiana filtra nie pobiera danych ponownie — [applyFilters].
 */
abstract class BaseListFragment<T : Identifiable> : BaseFragment(R.layout.fragment_list) {

    private var _binding: FragmentListBinding? = null
    protected val binding get() = _binding!!
    protected lateinit var stateView: StateView
    private var loadJob: Job? = null
    private var loaded = false

    protected val results = ResultLauncher(
        caller = this,
        owner = this,
        snackbarHost = { binding.root },
        onChanged = { reload() },
    )

    @get:StringRes
    protected abstract val titleRes: Int

    @get:MenuRes
    protected open val menuRes: Int? = null

    /** Nagłówek nad listą (wyszukiwarka, filtry). */
    protected abstract fun createHeader(inflater: LayoutInflater, container: ViewGroup): View

    protected abstract fun setupList()

    protected abstract suspend fun fetch()

    protected abstract fun visibleItems(): List<T>

    protected abstract fun showItems(items: List<T>)

    /** Konfiguracja stanu „pusto” — zależy od tego, czy są aktywne filtry. */
    protected abstract fun emptyState(): StateView.Empty

    protected abstract fun onAddClicked()

    protected open fun onMenuItemClick(itemId: Int): Boolean = false

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentListBinding.bind(view)
        binding.toolbar.setTitle(titleRes)
        menuRes?.let(binding.toolbar::inflateMenu)
        binding.toolbar.setOnMenuItemClickListener { onMenuItemClick(it.itemId) }
        binding.header.addView(createHeader(layoutInflater, binding.header))

        stateView = StateView(binding.state, binding.recycler, skeleton = binding.skeleton.root)
        stateView.setOnRetryListener { reload() }
        binding.addButton.setOnClickListener { onAddClicked() }
        setupList()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        loaded = false
        _binding = null
    }

    override fun reload() {
        loadJob?.cancel()
        // Szkielet tylko przy pierwszym ładowaniu; przy odświeżeniu zostaje stara lista.
        if (!loaded) stateView.showLoading()
        loadJob = launchSafely(onError = stateView::showError) {
            fetch()
            loaded = true
            applyFilters()
        }
    }

    protected fun applyFilters() {
        if (!loaded || _binding == null) return
        val items = visibleItems()
        stateView.empty = emptyState()
        val state = UiState.ofList(items)
        showItems(items)
        stateView.render(state)
    }
}
