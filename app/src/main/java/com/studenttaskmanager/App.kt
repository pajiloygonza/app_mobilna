package com.studenttaskmanager

import android.app.Application
import com.studenttaskmanager.controller.ThemeSettings

class App : Application() {
    override fun onCreate() {
        super.onCreate()
        ThemeSettings.apply(this)
    }
}
