package com.studenttaskmanager.view.common

import android.util.Patterns
import com.google.android.material.textfield.TextInputLayout
import com.studenttaskmanager.R

val TextInputLayout.text: String
    get() = editText?.text?.toString()?.trim().orEmpty()

fun TextInputLayout.setText(value: String?) {
    editText?.setText(value)
}

/** Проверяет обязательное поле и показывает ошибку под ним. */
fun TextInputLayout.validateRequired(): Boolean {
    val ok = text.isNotEmpty()
    error = if (ok) null else context.getString(R.string.error_required)
    return ok
}

fun TextInputLayout.validateEmail(): Boolean {
    if (!validateRequired()) return false
    val ok = Patterns.EMAIL_ADDRESS.matcher(text).matches()
    error = if (ok) null else context.getString(R.string.error_email)
    return ok
}

/** Проверяет все поля (не останавливаясь на первом), чтобы ошибки были видны сразу везде. */
fun validateAll(vararg checks: () -> Boolean): Boolean =
    checks.map { it() }.all { it }
