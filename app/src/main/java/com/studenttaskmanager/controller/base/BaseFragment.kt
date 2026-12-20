package com.studenttaskmanager.controller.base

import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.studenttaskmanager.controller.MainActivity
import com.studenttaskmanager.controller.Tab
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * Kontroler ekranu głównego (zakładki). Odświeża dane przy każdym pokazaniu:
 * po powrocie z innego ekranu (onStart) i po przełączeniu zakładki (onHiddenChanged).
 */
abstract class BaseFragment(layoutRes: Int) : Fragment(layoutRes) {

    protected abstract fun reload()

    override fun onStart() {
        super.onStart()
        if (!isHidden) reload()
    }

    override fun onHiddenChanged(hidden: Boolean) {
        super.onHiddenChanged(hidden)
        if (!hidden && isResumed) reload()
    }

    protected fun openTab(tab: Tab) {
        (activity as? MainActivity)?.select(tab)
    }

    protected fun launchSafely(onError: (Throwable) -> Unit, block: suspend () -> Unit): Job =
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                block()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                onError(e)
            }
        }
}
