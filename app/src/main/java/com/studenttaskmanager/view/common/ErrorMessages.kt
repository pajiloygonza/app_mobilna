package com.studenttaskmanager.view.common

import android.content.Context
import com.studenttaskmanager.R
import retrofit2.HttpException
import java.io.IOException

/** Błąd połączenia (brak sieci, nieznany host, timeout) — Retrofit zgłasza je jako IOException. */
fun Throwable.isNetworkError(): Boolean = this is IOException

/** Zamienia wyjątek z warstwy Model na zrozumiały komunikat. */
fun Throwable.toUserMessage(context: Context): String = when (this) {
    is IOException -> context.getString(R.string.state_offline_title)
    is HttpException -> context.getString(R.string.state_error_http, code())
    is NoSuchElementException -> context.getString(R.string.state_not_found)
    else -> context.getString(R.string.state_error_text)
}
