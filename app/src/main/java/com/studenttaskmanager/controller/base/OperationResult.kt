package com.studenttaskmanager.controller.base

import android.content.Context
import android.content.Intent
import androidx.annotation.StringRes
import com.studenttaskmanager.R
import com.studenttaskmanager.model.repository.CrudRepository
import com.studenttaskmanager.model.repository.Repositories

/**
 * Wynik operacji na formularzu lub ekranie szczegółów, przekazywany ekranowi,
 * z którego go otwarto. Ten pokazuje Snackbar, a po dodaniu — „Cofnij”.
 */
data class OperationResult(val kind: Kind, val operation: Operation, val id: Long) {

    enum class Kind { STUDENT, TASK }

    enum class Operation { CREATED, UPDATED, ARCHIVED, DELETED }

    @get:StringRes
    val messageRes: Int
        get() = when (kind) {
            Kind.STUDENT -> when (operation) {
                Operation.CREATED -> R.string.student_added
                Operation.UPDATED -> R.string.student_updated
                Operation.ARCHIVED -> R.string.student_archived
                Operation.DELETED -> R.string.student_deleted
            }
            Kind.TASK -> when (operation) {
                Operation.CREATED -> R.string.task_added
                Operation.UPDATED -> R.string.task_updated
                Operation.ARCHIVED -> R.string.task_archived
                Operation.DELETED -> R.string.task_deleted
            }
        }

    /**
     * Odwrócenie operacji albo null, gdy cofnąć się nie da. API nie ma przywracania
     * z archiwum, więc „Cofnij” jest tylko po dodaniu (trwałe usunięcie nowego rekordu).
     */
    val undo: (suspend () -> Unit)?
        get() = when (operation) {
            Operation.CREATED -> suspend { repository.deletePermanently(id) }
            Operation.UPDATED, Operation.ARCHIVED, Operation.DELETED -> null
        }

    private val repository: CrudRepository<*>
        get() = when (kind) {
            Kind.STUDENT -> Repositories.students
            Kind.TASK -> Repositories.tasks
        }

    fun toIntent(): Intent = Intent()
        .putExtra(EXTRA_KIND, kind.name)
        .putExtra(EXTRA_OPERATION, operation.name)
        .putExtra(EXTRA_ID, id)

    fun message(context: Context): String = context.getString(messageRes)

    companion object {
        private const val EXTRA_KIND = "result_kind"
        private const val EXTRA_OPERATION = "result_operation"
        private const val EXTRA_ID = "result_id"

        fun fromIntent(intent: Intent?): OperationResult? {
            intent ?: return null
            val kind = intent.getStringExtra(EXTRA_KIND)?.let(Kind::valueOf) ?: return null
            val operation = intent.getStringExtra(EXTRA_OPERATION)?.let(Operation::valueOf) ?: return null
            return OperationResult(kind, operation, intent.getLongExtra(EXTRA_ID, -1))
        }
    }
}
