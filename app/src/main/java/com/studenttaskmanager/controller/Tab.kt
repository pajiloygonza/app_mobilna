package com.studenttaskmanager.controller

import android.app.Activity
import androidx.annotation.IdRes
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.studenttaskmanager.R

/** Zakładki dolnej nawigacji. */
enum class Tab(@IdRes val menuId: Int) {
    HOME(R.id.nav_home),
    STUDENTS(R.id.nav_students),
    TASKS(R.id.nav_tasks);

    companion object {
        fun of(@IdRes menuId: Int): Tab = entries.first { it.menuId == menuId }

        /**
         * Dolna nawigacja na ekranach szczegółów: zaznacza [current], a wybór zakładki
         * wraca do MainActivity na tę zakładkę (zamykając ekrany nad nią).
         */
        fun bind(nav: BottomNavigationView, current: Tab, activity: Activity) {
            nav.selectedItemId = current.menuId
            nav.setOnItemSelectedListener { item ->
                activity.startActivity(MainActivity.intent(activity, of(item.itemId)))
                true
            }
        }
    }
}
