package com.studenttaskmanager.controller.task

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.core.view.isVisible
import com.studenttaskmanager.R
import com.studenttaskmanager.controller.Tab
import com.studenttaskmanager.controller.base.BaseDetailsActivity
import com.studenttaskmanager.controller.base.OperationResult
import com.studenttaskmanager.controller.student.StudentDetailsActivity
import com.studenttaskmanager.databinding.ActivityTaskDetailsBinding
import com.studenttaskmanager.model.entity.Student
import com.studenttaskmanager.model.entity.Task
import com.studenttaskmanager.model.remote.ApiException
import com.studenttaskmanager.model.repository.CrudRepository
import com.studenttaskmanager.model.repository.Repositories
import com.studenttaskmanager.view.common.DeleteDialogs
import com.studenttaskmanager.view.common.StateView
import com.studenttaskmanager.view.common.formatInstantDate

/** Szczegóły zadania: status, opis, student (przejście do jego karty), data utworzenia. */
class TaskDetailsActivity : BaseDetailsActivity<Task>() {

    private lateinit var binding: ActivityTaskDetailsBinding
    private var student: Student? = null

    override val kind = OperationResult.Kind.TASK
    override val tab = Tab.TASKS
    override val repository: CrudRepository<Task> get() = Repositories.tasks
    override val stateView by lazy { StateView(binding.state, binding.content) }
    override val primaryButton get() = binding.primaryButton
    override val deleteButton get() = binding.deleteButton
    override val bottomNav get() = binding.nav.bottomNav

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTaskDetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setupDetails(binding.root, binding.toolbar)
        binding.studentRow.setOnClickListener {
            student?.id?.let { startActivity(StudentDetailsActivity.intent(this, it)) }
        }
    }

    override suspend fun fetch(id: Long): Task {
        val task = Repositories.tasks.getById(id)
        // Student mógł zostać usunięty — wtedy pokazujemy zadanie bez niego, a nie błąd.
        student = try {
            Repositories.students.getById(task.studentId)
        } catch (_: ApiException.NotFound) {
            null
        }
        return task
    }

    override fun show(item: Task) {
        binding.status.setStatus(item.status)
        binding.taskId.text = getString(R.string.task_id, item.id ?: 0)
        binding.title.text = item.title
        binding.description.text = item.description.ifBlank { getString(R.string.task_no_description) }
        binding.avatar.setStudent(student)
        binding.student.text = student?.fullName ?: "—"
        binding.studentRow.isEnabled = student != null
        binding.studentChevron.isVisible = student != null
        binding.created.text = formatInstantDate(item.createdAt) ?: "—"
    }

    override fun onEdit(item: Task) = results.launch(TaskFormActivity.editIntent(this, itemId))

    override fun archiveMessage(item: Task): CharSequence =
        DeleteDialogs.boldName(this, R.string.archive_task_text, item.title)

    override fun hardDeleteMessage(item: Task): CharSequence =
        DeleteDialogs.boldName(this, R.string.hard_task_text, item.title)

    companion object {
        fun intent(context: Context, taskId: Long) =
            Intent(context, TaskDetailsActivity::class.java).putExtra(EXTRA_ID, taskId)
    }
}
