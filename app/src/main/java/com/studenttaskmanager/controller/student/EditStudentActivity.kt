package com.studenttaskmanager.controller.student

import android.content.Context
import android.content.Intent
import com.studenttaskmanager.R
import com.studenttaskmanager.controller.base.OperationResult
import com.studenttaskmanager.model.repository.Repositories

class EditStudentActivity : StudentFormActivity() {

    override val titleRes = R.string.student_edit_title

    private val studentId: Long by lazy { intent.getLongExtra(EXTRA_STUDENT_ID, -1) }

    override suspend fun loadInitialData() {
        fillForm(Repositories.students.getById(studentId))
    }

    override suspend fun save(): OperationResult {
        Repositories.students.update(readForm(id = studentId))
        return OperationResult(OperationResult.Kind.STUDENT, OperationResult.Operation.UPDATED, studentId)
    }

    companion object {
        private const val EXTRA_STUDENT_ID = "student_id"

        fun intent(context: Context, studentId: Long) =
            Intent(context, EditStudentActivity::class.java).putExtra(EXTRA_STUDENT_ID, studentId)
    }
}
