package com.studenttaskmanager.view.task

import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.studenttaskmanager.R
import com.studenttaskmanager.model.entity.TaskStatus

/**
 * Wygląd statusu. Kolor nie jest jedynym nośnikiem informacji — każdy status
 * ma też własną ikonę (TODO — kółko, IN_PROGRESS — zegar, DONE — ptaszek).
 */
@get:StringRes
val TaskStatus.labelRes: Int
    get() = when (this) {
        TaskStatus.TODO -> R.string.status_todo
        TaskStatus.IN_PROGRESS -> R.string.status_in_progress
        TaskStatus.DONE -> R.string.status_done
    }

@get:DrawableRes
val TaskStatus.iconRes: Int
    get() = when (this) {
        TaskStatus.TODO -> R.drawable.ic_circle
        TaskStatus.IN_PROGRESS -> R.drawable.ic_schedule
        TaskStatus.DONE -> R.drawable.ic_check
    }

@get:ColorRes
val TaskStatus.containerColorRes: Int
    get() = when (this) {
        TaskStatus.TODO -> R.color.stm_todo_container
        TaskStatus.IN_PROGRESS -> R.color.stm_warning_container
        TaskStatus.DONE -> R.color.stm_success_container
    }

@get:ColorRes
val TaskStatus.contentColorRes: Int
    get() = when (this) {
        TaskStatus.TODO -> R.color.stm_on_todo_container
        TaskStatus.IN_PROGRESS -> R.color.stm_on_warning_container
        TaskStatus.DONE -> R.color.stm_on_success_container
    }
