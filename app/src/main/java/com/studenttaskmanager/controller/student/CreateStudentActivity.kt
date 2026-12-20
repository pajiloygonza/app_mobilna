package com.studenttaskmanager.controller.student

import android.content.Context
import android.content.Intent
import com.studenttaskmanager.R
import com.studenttaskmanager.model.repository.Repositories

class CreateStudentActivity : StudentFormActivity() {

    override val titleRes = R.string.student_create_title

    override suspend fun save() {
        Repositories.students.create(readForm(id = null))
    }

    companion object {
        fun intent(context: Context) = Intent(context, CreateStudentActivity::class.java)
    }
}
