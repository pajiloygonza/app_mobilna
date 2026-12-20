package com.studenttaskmanager.controller.task

import android.content.Context
import android.content.Intent
import com.studenttaskmanager.R
import com.studenttaskmanager.controller.base.BaseListActivity
import com.studenttaskmanager.model.entity.Task
import com.studenttaskmanager.model.entity.TaskStatus
import com.studenttaskmanager.model.repository.Repositories
import com.studenttaskmanager.view.common.parseIsoDate
import com.studenttaskmanager.view.task.TaskAdapter

/** Все задания или, если передан студент, только его. */
class TaskListActivity : BaseListActivity<Task>() {

    private val studentId: Long? by lazy {
        intent.getLongExtra(EXTRA_STUDENT_ID, NO_ID).takeIf { it != NO_ID }
    }

    private val adapter = TaskAdapter { task ->
        task.id?.let { startActivity(TaskDetailsActivity.intent(this, it)) }
    }
    private var studentNames: Map<Long, String> = emptyMap()

    override val emptyTextRes = R.string.tasks_empty
    override val addButtonDescriptionRes = R.string.task_add

    override fun screenTitle(): CharSequence =
        intent.getStringExtra(EXTRA_STUDENT_NAME)
            ?.let { getString(R.string.tasks_of_student, it) }
            ?: getString(R.string.tasks_title)

    override fun setupList() {
        binding.recycler.adapter = adapter
    }

    override suspend fun loadItems(): List<Task> {
        studentNames = Repositories.students.getAll()
            .mapNotNull { s -> s.id?.let { it to s.fullName } }
            .toMap()
        val tasks = studentId?.let { Repositories.tasks.getByStudent(it) } ?: Repositories.tasks.getAll()
        // Сначала невыполненные, внутри — по сроку; без срока — в конце.
        return tasks.sortedWith(
            compareBy<Task> { it.status == TaskStatus.DONE }
                .thenBy(nullsLast()) { parseIsoDate(it.dueDate) },
        )
    }

    override fun showItems(items: List<Task>) =
        adapter.submit(items, studentNames, showStudent = studentId == null)

    override fun onAddClicked() = startActivity(TaskFormActivity.createIntent(this, studentId))

    companion object {
        private const val EXTRA_STUDENT_ID = "student_id"
        private const val EXTRA_STUDENT_NAME = "student_name"
        private const val NO_ID = -1L

        fun intent(context: Context) = Intent(context, TaskListActivity::class.java)

        fun intent(context: Context, studentId: Long, studentName: String) =
            intent(context)
                .putExtra(EXTRA_STUDENT_ID, studentId)
                .putExtra(EXTRA_STUDENT_NAME, studentName)
    }
}
