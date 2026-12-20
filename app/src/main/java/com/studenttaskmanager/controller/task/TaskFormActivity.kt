package com.studenttaskmanager.controller.task

import android.content.Context
import android.content.Intent
import android.os.Bundle
import com.studenttaskmanager.R
import com.studenttaskmanager.controller.base.BaseFormActivity
import com.studenttaskmanager.controller.base.OperationResult
import com.studenttaskmanager.databinding.ActivityTaskFormBinding
import com.studenttaskmanager.model.entity.Student
import com.studenttaskmanager.model.entity.Task
import com.studenttaskmanager.model.entity.TaskStatus
import com.studenttaskmanager.model.repository.Repositories
import com.studenttaskmanager.view.common.StateView
import com.studenttaskmanager.view.common.check
import com.studenttaskmanager.view.common.setText
import com.studenttaskmanager.view.common.text
import com.studenttaskmanager.view.common.validateAll
import com.studenttaskmanager.view.common.validateRequired

/** Dodawanie i edycja zadania: tryb wynika z obecności id zadania w Intencie. */
class TaskFormActivity : BaseFormActivity() {

    private lateinit var binding: ActivityTaskFormBinding

    override val stateView by lazy { StateView(binding.state, binding.content) }
    override val saveButton get() = binding.saveButton
    override val cancelButton get() = binding.cancelButton

    private val taskId: Long? by lazy { intent.getLongExtra(EXTRA_TASK_ID, NO_ID).takeIf { it != NO_ID } }
    private val isEditMode get() = taskId != null

    private var students: List<Student> = emptyList()
    private var selectedStudentId: Long? = null
    private var original: Task? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTaskFormBinding.inflate(layoutInflater)
        setContentView(binding.root)
        selectedStudentId = intent.getLongExtra(EXTRA_STUDENT_ID, NO_ID).takeIf { it != NO_ID }
        binding.statusGroup.check(R.id.status_todo)
        val title = getString(if (isEditMode) R.string.task_edit_title else R.string.task_create_title)
        setupForm(binding.root, binding.toolbar, title)
    }

    override suspend fun loadInitialData() {
        students = Repositories.students.getAll().sortedBy { it.fullName }
        taskId?.let { id -> fillForm(Repositories.tasks.getById(id)) }
        setupStudentDropdown()
    }

    override fun validate(): Boolean = validateAll(
        { binding.titleLayout.validateRequired(R.string.task_error_title) },
        {
            val error = if (students.isEmpty()) R.string.task_no_students else R.string.task_error_student
            binding.studentLayout.check(selectedStudentId != null, error)
        },
    )

    override val serverFields
        get() = mapOf(
            "title" to binding.titleLayout,
            "description" to binding.descriptionLayout,
            "studentId" to binding.studentLayout,
        )

    override suspend fun save(): OperationResult {
        val task = Task(
            id = taskId,
            title = binding.titleLayout.text,
            description = binding.descriptionLayout.text,
            status = selectedStatus(),
            studentId = selectedStudentId!!,
            createdAt = original?.createdAt,
        )
        return if (isEditMode) {
            Repositories.tasks.update(task)
            OperationResult(OperationResult.Kind.TASK, OperationResult.Operation.UPDATED, taskId!!)
        } else {
            val created = Repositories.tasks.create(task)
            OperationResult(OperationResult.Kind.TASK, OperationResult.Operation.CREATED, created.id!!)
        }
    }

    private fun fillForm(task: Task) {
        original = task
        binding.titleLayout.setText(task.title)
        binding.descriptionLayout.setText(task.description)
        selectedStudentId = task.studentId
        binding.statusGroup.check(
            when (task.status) {
                TaskStatus.TODO -> R.id.status_todo
                TaskStatus.IN_PROGRESS -> R.id.status_in_progress
                TaskStatus.DONE -> R.id.status_done
            },
        )
    }

    private fun selectedStatus(): TaskStatus = when (binding.statusGroup.checkedButtonId) {
        R.id.status_in_progress -> TaskStatus.IN_PROGRESS
        R.id.status_done -> TaskStatus.DONE
        else -> TaskStatus.TODO
    }

    private suspend fun setupStudentDropdown() {
        // Student mógł zostać usunięty — wtedy pole jest puste i trzeba wybrać innego.
        binding.studentInput.setSimpleItems(students.map { it.fullName }.toTypedArray())
        students.firstOrNull { it.id == selectedStudentId }?.let { binding.studentInput.setText(it.fullName, false) }
            ?: run { selectedStudentId = null }
        binding.studentInput.setOnItemClickListener { _, _, position, _ ->
            selectedStudentId = students[position].id
            binding.studentLayout.error = null
        }
    }

    companion object {
        private const val EXTRA_TASK_ID = "task_id"
        private const val EXTRA_STUDENT_ID = "student_id"
        private const val NO_ID = -1L

        /** @param studentId student, któremu od razu przypisać zadanie (np. z jego karty). */
        fun createIntent(context: Context, studentId: Long? = null) =
            Intent(context, TaskFormActivity::class.java).apply {
                studentId?.let { putExtra(EXTRA_STUDENT_ID, it) }
            }

        fun editIntent(context: Context, taskId: Long) =
            Intent(context, TaskFormActivity::class.java).putExtra(EXTRA_TASK_ID, taskId)
    }
}
