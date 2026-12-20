package com.studenttaskmanager.controller.base

import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.lifecycle.lifecycleScope
import com.google.android.material.appbar.MaterialToolbar
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * Wspólne dla aktywności: odstępy od pasków systemowych (od targetSdk 35
 * aplikacja rysuje się pod nimi), strzałka „wstecz” i bezpieczne uruchamianie korutyn.
 */
abstract class BaseActivity : AppCompatActivity() {

    /**
     * @param padBottom true — formularze (dół = pasek nawigacji lub klawiatura);
     *   false — ekrany z BottomNavigationView, który sam obsługuje dolny odstęp.
     */
    protected fun applySystemInsets(root: View, padBottom: Boolean) {
        ViewCompat.setOnApplyWindowInsetsListener(root) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            val ime = insets.getInsets(WindowInsetsCompat.Type.ime())
            view.updatePadding(
                left = bars.left,
                top = bars.top,
                right = bars.right,
                bottom = if (padBottom) maxOf(bars.bottom, ime.bottom) else 0,
            )
            insets
        }
    }

    protected fun setupBackNavigation(toolbar: MaterialToolbar) {
        toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }
    }

    /**
     * Uruchamia pracę w lifecycleScope; błędy (poza anulowaniem) trafiają do [onError].
     * Anulowanie korutyny przy wyjściu z ekranu nie jest błędem.
     */
    protected fun launchSafely(onError: (Throwable) -> Unit, block: suspend () -> Unit): Job =
        lifecycleScope.launch {
            try {
                block()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                onError(e)
            }
        }
}
