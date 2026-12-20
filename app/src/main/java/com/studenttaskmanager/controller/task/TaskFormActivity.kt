package com.studenttaskmanager.controller.task

import android.content.Context
import android.content.Intent
import android.os.Bundle
import com.google.android.material.datepicker.MaterialDatePicker
import com.studenttaskmanager.R
import com.studenttaskmanager.controller.base.BaseFormActivity
import com.studenttaskmanager.databinding.ActivityTaskFormBinding
import com.studenttaskmanager.model.entity.Student
import com.studenttaskmanager.model.entity.Task
import com.studenttaskmanager.model.entity.TaskStatus
import com.studenttaskmanager.model.repository.Repositories
import com.studenttaskmanager.view.common.StateView
import com.studenttaskmanager.view.common.formatDate
import com.studenttaskmanager.view.common.parseIsoDate
import com.studenttaskmanager.view.common.setText
import com.studenttaskmanager.view.common.text
import com.studenttaskmanager.view.common.validateRequired
import com.studenttaskmanager.view.task.labelRes
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

/** Создание и редактирование задания: режим задаётся наличием id задания в Intent. */
class TaskFormActivity : BaseFormActivity() {

    private lateinit var binding: ActivityTaskFormBinding

    override val stateView by lazy { StateView(binding.state, binding.content) }
    override val saveButton get() = binding.saveButton
    override val savedMessageRes = R.string.task_saved

    private val taskId: Long? by lazy { intent.getLongExtra(EXTRA_TASK_ID, NO_ID).takeIf { it != NO_ID } }
    private val isEditMode get() = taskId != null

    private var students: List<Student> = emptyList()
    private var selectedStudentId: Long? = null
    private var selectedStatus = TaskStatus.TODO
    private var dueDate: LocalDate? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTaskFormBinding.inflate(layoutInflater)
        val title = getString(if (isEditMode) R.string.task_edit_title else R.string.task_create_title)
        setContentRoot(binding.root, binding.appBar.toolbar, title)

        selectedStudentId = intent.getLongExtra(EXTRA_STUDENT_ID, NO_ID).takeIf { it != NO_ID }
        binding.dueDateInput.setOnClickListener { pickDueDate() }
        binding.dueDateLayout.setEndIconOnClickListener { setDueDate(null) }
        setupStatusDropdown()
        setupForm()
    }

    override suspend fun loadInitialData() {
        students = Repositories.students.getAll().sortedBy { it.fullName }
        taskId?.let { id -> fillForm(Repositories.tasks.getById(id)) }
        setupStudentDropdown()
    }

    override fun validate(): Boolean = binding.titleLayout.validateRequired()

    override suspend fun save() {
        val task = Task(
            id = taskId,
            title = binding.titleLayout.text,
            description = binding.descriptionLayout.text,
            dueDate = dueDate?.toString(),
            status = selectedStatus,
            studentId = selectedStudentId,
        )
        if (isEditMode) Repositories.tasks.update(task) else Repositories.tasks.create(task)
    }

    private fun fillForm(task: Task) {
        binding.titleLayout.setText(task.title)
        binding.descriptionLayout.setText(task.description)
        selectedStatus = task.status
        binding.statusInput.setText(getString(task.status.labelRes), false)
        selectedStudentId = task.studentId
        setDueDate(parseIsoDate(task.dueDate))
    }

    private fun setupStatusDropdown() {
        val statuses = TaskStatus.entries
        binding.statusInput.setSimpleItems(statuses.map { getString(it.labelRes) }.toTypedArray())
        binding.statusInput.setText(getString(selectedStatus.labelRes), false)
        binding.statusInput.setOnItemClickListener { _, _, position, _ -> selectedStatus = statuses[position] }
    }

    /** Первый пункт — «не назначено», далее студенты. */
    private fun setupStudentDropdown() {
        val labels = listOf(getString(R.string.task_student_none)) + students.map { it.fullName }
        binding.studentInput.setSimpleItems(labels.toTypedArray())
        val current = students.firstOrNull { it.id == selectedStudentId }
        if (current == null) selectedStudentId = null
        binding.studentInput.setText(current?.fullName ?: labels.first(), false)
        binding.studentInput.setOnItemClickListener { _, _, position, _ ->
            selectedStudentId = if (position == 0) null else students[position - 1].id
        }
    }

    private fun pickDueDate() {
        val selection = (dueDate ?: LocalDate.now()).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        val picker = MaterialDatePicker.Builder.datePicker()
            .setTitleText(R.string.task_due_date)
            .setSelection(selection)
            .build()
        picker.addOnPositiveButtonClickListener { millis ->
            setDueDate(Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate())
        }
        picker.show(supportFragmentManager, "due_date")
    }

    private fun setDueDate(date: LocalDate?) {
        dueDate = date
        binding.dueDateInput.setText(date?.let(::formatDate).orEmpty())
        binding.dueDateLayout.isEndIconVisible = date != null
    }

    companion object {
        private const val EXTRA_TASK_ID = "task_id"
        private const val EXTRA_STUDENT_ID = "student_id"
        private const val NO_ID = -1L

        /** @param studentId студент, на которого сразу назначить задание (из его списка). */
        fun createIntent(context: Context, studentId: Long? = null) =
            Intent(context, TaskFormActivity::class.java).apply {
                studentId?.let { putExtra(EXTRA_STUDENT_ID, it) }
            }

        fun editIntent(context: Context, taskId: Long) =
            Intent(context, TaskFormActivity::class.java).putExtra(EXTRA_TASK_ID, taskId)
    }
}
