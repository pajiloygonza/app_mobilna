package com.studenttaskmanager.view.common

import android.util.Patterns
import androidx.annotation.StringRes
import com.google.android.material.textfield.TextInputLayout

val TextInputLayout.text: String
    get() = editText?.text?.toString()?.trim().orEmpty()

fun TextInputLayout.setText(value: String?) {
    editText?.setText(value)
}

/** Sprawdza pole obowiązkowe i pokazuje błąd pod nim. */
fun TextInputLayout.validateRequired(@StringRes errorRes: Int): Boolean =
    check(text.isNotEmpty(), errorRes)

fun TextInputLayout.validateEmail(@StringRes errorRes: Int): Boolean =
    check(text.isNotEmpty() && Patterns.EMAIL_ADDRESS.matcher(text).matches(), errorRes)

fun TextInputLayout.check(ok: Boolean, @StringRes errorRes: Int): Boolean {
    error = if (ok) null else context.getString(errorRes)
    return ok
}

/** Sprawdza wszystkie pola (nie przerywa na pierwszym), żeby błędy były widoczne naraz. */
fun validateAll(vararg checks: () -> Boolean): Boolean =
    checks.map { it() }.all { it }
