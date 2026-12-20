package com.studenttaskmanager.view.common

import android.content.Context
import com.studenttaskmanager.R
import java.io.IOException

/** Превращает исключение из слоя Model в понятный пользователю текст. */
fun Throwable.toUserMessage(context: Context): String = when (this) {
    is IOException -> context.getString(R.string.state_error_network)
    is NoSuchElementException -> context.getString(R.string.state_error_not_found)
    else -> context.getString(R.string.state_error_generic)
}
