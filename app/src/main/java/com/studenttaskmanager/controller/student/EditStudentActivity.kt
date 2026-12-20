package com.studenttaskmanager.controller.student

import android.content.Context
import android.content.Intent
import android.view.Menu
import android.view.MenuItem
import android.widget.Toast
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.studenttaskmanager.R
import com.studenttaskmanager.model.repository.Repositories
import com.studenttaskmanager.view.common.toUserMessage

class EditStudentActivity : StudentFormActivity() {

    override val titleRes = R.string.student_edit_title

    private val studentId: Long by lazy { intent.getLongExtra(EXTRA_STUDENT_ID, -1) }

    override suspend fun loadInitialData() {
        fillForm(Repositories.students.getById(studentId))
    }

    override suspend fun save() {
        Repositories.students.update(readForm(id = studentId))
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_delete, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId != R.id.action_delete) return super.onOptionsItemSelected(item)
        confirmDelete()
        return true
    }

    private fun confirmDelete() {
        val name = readForm(studentId).fullName
        MaterialAlertDialogBuilder(this)
            .setMessage(getString(R.string.student_delete_confirm, name))
            .setNegativeButton(R.string.action_cancel, null)
            .setPositiveButton(R.string.action_delete) { _, _ -> delete() }
            .show()
    }

    private fun delete() {
        launchSafely(onError = { Snackbar.make(binding.root, it.toUserMessage(this), Snackbar.LENGTH_LONG).show() }) {
            Repositories.students.delete(studentId)
            Toast.makeText(this, R.string.student_deleted, Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    companion object {
        private const val EXTRA_STUDENT_ID = "student_id"

        fun intent(context: Context, studentId: Long) =
            Intent(context, EditStudentActivity::class.java).putExtra(EXTRA_STUDENT_ID, studentId)
    }
}
