package com.studenttaskmanager.controller.student

import android.content.Context
import android.content.Intent
import com.studenttaskmanager.R
import com.studenttaskmanager.controller.base.BaseListActivity
import com.studenttaskmanager.controller.task.TaskListActivity
import com.studenttaskmanager.model.entity.Student
import com.studenttaskmanager.model.repository.Repositories
import com.studenttaskmanager.view.student.StudentAdapter

class StudentListActivity : BaseListActivity<Student>() {

    private val adapter = StudentAdapter(
        onItemClick = { student -> student.id?.let { startActivity(EditStudentActivity.intent(this, it)) } },
        onTasksClick = { student -> student.id?.let { startActivity(TaskListActivity.intent(this, it, student.fullName)) } },
    )

    override val emptyTextRes = R.string.students_empty
    override val addButtonDescriptionRes = R.string.student_add

    override fun screenTitle(): CharSequence = getString(R.string.students_title)

    override fun setupList() {
        binding.recycler.adapter = adapter
    }

    override suspend fun loadItems(): List<Student> =
        Repositories.students.getAll().sortedWith(compareBy({ it.lastName }, { it.firstName }))

    override fun showItems(items: List<Student>) = adapter.submitList(items)

    override fun onAddClicked() = startActivity(CreateStudentActivity.intent(this))

    companion object {
        fun intent(context: Context) = Intent(context, StudentListActivity::class.java)
    }
}
