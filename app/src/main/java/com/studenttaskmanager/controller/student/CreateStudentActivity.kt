package com.studenttaskmanager.controller.student

import android.content.Context
import android.content.Intent
import com.studenttaskmanager.R
import com.studenttaskmanager.controller.base.OperationResult
import com.studenttaskmanager.model.repository.Repositories

class CreateStudentActivity : StudentFormActivity() {

    override val titleRes = R.string.student_create_title

    override suspend fun save(): OperationResult {
        val created = Repositories.students.create(readForm(id = null))
        return OperationResult(OperationResult.Kind.STUDENT, OperationResult.Operation.CREATED, created.id!!)
    }

    companion object {
        fun intent(context: Context) = Intent(context, CreateStudentActivity::class.java)
    }
}
