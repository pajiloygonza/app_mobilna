package com.studenttaskmanager.controller.base

import android.app.Activity
import android.content.Intent
import android.view.View
import androidx.activity.result.ActivityResultCaller
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.google.android.material.snackbar.Snackbar
import com.studenttaskmanager.R
import com.studenttaskmanager.view.common.toUserMessage
import kotlinx.coroutines.launch

/**
 * Otwiera formularz/szczegóły i po powrocie pokazuje Snackbar z wynikiem
 * („Student został dodany · Cofnij”). Tworzyć jako pole (przed onCreate).
 *
 * @param snackbarHost widok, w którym pokazać Snackbar
 * @param snackbarAnchor widok, nad którym go pokazać (np. dolna nawigacja); null — dół hosta
 * @param onChanged odświeżenie ekranu po zmianie danych
 */
class ResultLauncher(
    caller: ActivityResultCaller,
    private val owner: LifecycleOwner,
    private val snackbarHost: () -> View,
    private val snackbarAnchor: () -> View? = { null },
    private val onChanged: () -> Unit,
) {
    private val launcher = caller.registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            OperationResult.fromIntent(result.data)?.let(::show)
        }
    }

    fun launch(intent: Intent) = launcher.launch(intent)

    fun show(result: OperationResult) {
        onChanged()
        val host = snackbarHost()
        val snackbar = Snackbar.make(host, result.messageRes, Snackbar.LENGTH_LONG)
        snackbarAnchor()?.let(snackbar::setAnchorView)
        result.undo?.let { undo ->
            snackbar.setAction(R.string.action_undo) {
                owner.lifecycleScope.launch {
                    try {
                        undo()
                    } catch (e: Exception) {
                        Snackbar.make(host, e.toUserMessage(host.context), Snackbar.LENGTH_LONG).show()
                    }
                    onChanged()
                }
            }
        }
        snackbar.show()
    }
}
