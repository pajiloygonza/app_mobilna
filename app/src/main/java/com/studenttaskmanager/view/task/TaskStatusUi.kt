package com.studenttaskmanager.view.task

import androidx.annotation.ColorRes
import androidx.annotation.StringRes
import com.studenttaskmanager.R
import com.studenttaskmanager.model.entity.TaskStatus

/** Как статус выглядит на экране. Держим в слое View, чтобы модель не зависела от ресурсов. */
@get:StringRes
val TaskStatus.labelRes: Int
    get() = when (this) {
        TaskStatus.TODO -> R.string.status_todo
        TaskStatus.IN_PROGRESS -> R.string.status_in_progress
        TaskStatus.DONE -> R.string.status_done
    }

@get:ColorRes
val TaskStatus.colorRes: Int
    get() = when (this) {
        TaskStatus.TODO -> R.color.status_todo
        TaskStatus.IN_PROGRESS -> R.color.status_in_progress
        TaskStatus.DONE -> R.color.status_done
    }
