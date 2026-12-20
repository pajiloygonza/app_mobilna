package com.studenttaskmanager.view.common

import android.content.Context
import com.studenttaskmanager.R
import com.studenttaskmanager.model.remote.ApiException
import java.io.IOException

/** Błąd połączenia (brak sieci, nieznany host, timeout) — OkHttp zgłasza je jako IOException. */
fun Throwable.isNetworkError(): Boolean = this is IOException

/**
 * Zamienia wyjątek z warstwy Model na komunikat po polsku.
 * Treści z serwera (po angielsku) nie pokazujemy — są tylko w „Pokaż szczegóły”.
 */
fun Throwable.toUserMessage(context: Context): String = when (this) {
    is IOException -> context.getString(R.string.state_offline_title)
    is ApiException.BadRequest -> context.getString(R.string.error_bad_request)
    is ApiException.NotFound -> context.getString(R.string.error_not_found)
    is ApiException.Conflict -> context.getString(R.string.error_conflict)
    is ApiException.Server -> context.getString(R.string.error_server)
    is ApiException.Unexpected -> context.getString(R.string.state_error_http, code)
    else -> context.getString(R.string.state_error_text)
}
