package com.studenttaskmanager.controller.base

import android.os.Bundle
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
 * Общее для всех контроллеров: тулбар, кнопка «назад», отступы от системных панелей
 * (с targetSdk 35+ приложение рисуется под ними) и запуск фоновой работы.
 */
abstract class BaseActivity : AppCompatActivity() {

    protected fun setContentRoot(root: View, toolbar: MaterialToolbar, title: CharSequence, showUp: Boolean = true) {
        setContentView(root)
        ViewCompat.setOnApplyWindowInsetsListener(root) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime())
            view.updatePadding(left = bars.left, right = bars.right, bottom = bars.bottom)
            insets // верхний отступ берёт на себя AppBarLayout (fitsSystemWindows)
        }
        setSupportActionBar(toolbar)
        supportActionBar?.title = title
        supportActionBar?.setDisplayHomeAsUpEnabled(showUp)
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    /**
     * Запускает работу в lifecycleScope; ошибки (кроме отмены) уходят в [onError].
     * Отмена корутины при уходе с экрана не считается ошибкой.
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
