package com.studenttaskmanager.controller.student

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.core.view.isVisible
import com.studenttaskmanager.R
import com.studenttaskmanager.controller.Tab
import com.studenttaskmanager.controller.base.BaseDetailsActivity
import com.studenttaskmanager.controller.base.OperationResult
import com.studenttaskmanager.controller.task.TaskDetailsActivity
import com.studenttaskmanager.controller.task.TaskFormActivity
import com.studenttaskmanager.databinding.ActivityStudentDetailsBinding
import com.studenttaskmanager.model.entity.Student
import com.studenttaskmanager.model.entity.Task
import com.studenttaskmanager.model.entity.TaskStatus
import com.studenttaskmanager.model.repository.CrudRepository
import com.studenttaskmanager.model.repository.Repositories
import com.studenttaskmanager.view.common.DeleteDialogs
import com.studenttaskmanager.view.common.StateView
import com.studenttaskmanager.view.common.formatInstantDate
import com.studenttaskmanager.view.common.parseInstant
import com.studenttaskmanager.view.task.TaskRows

/** Szczegóły studenta: dane, statystyki, jego zadania. */
class StudentDetailsActivity : BaseDetailsActivity<Student>() {

    private lateinit var binding: ActivityStudentDetailsBinding
    private var tasks: List<Task> = emptyList()

    override val kind = OperationResult.Kind.STUDENT
    override val tab = Tab.STUDENTS
    override val repository: CrudRepository<Student> get() = Repositories.students
    override val stateView by lazy { StateView(binding.state, binding.content) }
    override val primaryButton get() = binding.primaryButton
    override val deleteButton get() = binding.deleteButton
    override val bottomNav get() = binding.nav.bottomNav

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityStudentDetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setupDetails(binding.root, binding.toolbar)
        binding.addTaskButton.setOnClickListener {
            results.launch(TaskFormActivity.createIntent(this, itemId))
        }
    }

    override suspend fun fetch(id: Long): Student {
        val student = Repositories.students.getById(id)
        tasks = Repositories.tasks.getByStudent(id).sortedByDescending { parseInstant(it.createdAt) }
        return student
    }

    override fun show(item: Student) {
        binding.avatar.setStudent(item)
        binding.name.text = item.fullName
        binding.email.text = item.email
        binding.archivedBadge.isVisible = item.isArchived
        binding.addTaskButton.isVisible = !item.isArchived

        binding.statTasks.text = tasks.size.toString()
        binding.statDone.text = tasks.count { it.status == TaskStatus.DONE }.toString()
        binding.statProgress.text = tasks.count { it.status == TaskStatus.IN_PROGRESS }.toString()

        binding.tasksEmpty.isVisible = tasks.isEmpty()
        TaskRows.fill(
            container = binding.taskList,
            tasks = tasks,
            subtitle = { getString(R.string.task_created, formatInstantDate(it.createdAt).orEmpty()) },
            separateCards = true,
            onClick = { task -> task.id?.let { results.launch(TaskDetailsActivity.intent(this, it)) } },
        )
    }

    override fun onEdit(item: Student) = results.launch(EditStudentActivity.intent(this, itemId))

    override fun archiveMessage(item: Student): CharSequence =
        DeleteDialogs.boldName(this, R.string.archive_student_text, item.fullName)

    override fun hardDeleteMessage(item: Student): CharSequence =
        DeleteDialogs.boldName(this, R.string.hard_student_text, item.fullName, tasks.size)

    companion object {
        fun intent(context: Context, studentId: Long) =
            Intent(context, StudentDetailsActivity::class.java).putExtra(EXTRA_ID, studentId)
    }
}
