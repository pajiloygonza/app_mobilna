package com.studenttaskmanager.controller

import android.content.Context
import android.content.res.Configuration
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.edit

/** Jasny/ciemny motyw wybrany przyciskiem na stronie głównej; domyślnie jak w systemie. */
object ThemeSettings {
    private const val PREFS = "settings"
    private const val KEY_NIGHT_MODE = "night_mode"

    fun apply(context: Context) {
        val mode = prefs(context).getInt(KEY_NIGHT_MODE, AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
        AppCompatDelegate.setDefaultNightMode(mode)
    }

    fun isDark(context: Context): Boolean =
        context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES

    fun toggle(context: Context) {
        val mode = if (isDark(context)) AppCompatDelegate.MODE_NIGHT_NO else AppCompatDelegate.MODE_NIGHT_YES
        prefs(context).edit { putInt(KEY_NIGHT_MODE, mode) }
        AppCompatDelegate.setDefaultNightMode(mode)
    }

    private fun prefs(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
}
