package com.studenttaskmanager.controller.task

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.PopupMenu
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import com.studenttaskmanager.R
import com.studenttaskmanager.controller.base.BaseListFragment
import com.studenttaskmanager.databinding.ViewTasksHeaderBinding
import com.studenttaskmanager.model.entity.Student
import com.studenttaskmanager.model.entity.Task
import com.studenttaskmanager.model.entity.TaskStatus
import com.studenttaskmanager.model.repository.Repositories
import com.studenttaskmanager.view.common.StateView
import com.studenttaskmanager.view.common.parseInstant
import com.studenttaskmanager.view.task.TaskAdapter

/** Lista zadań: filtr statusu (chipy), filtr studenta, wyszukiwarka pod ikoną w toolbarze. */
class TaskListFragment : BaseListFragment<Task>() {

    private lateinit var header: ViewTasksHeaderBinding
    private val adapter = TaskAdapter { task ->
        task.id?.let { results.launch(TaskDetailsActivity.intent(requireContext(), it)) }
    }

    private var tasks: List<Task> = emptyList()
    private var students: Map<Long, Student> = emptyMap()
    private var status: TaskStatus? = null
    private var studentId: Long? = null

    override val titleRes = R.string.nav_tasks
    override val menuRes = R.menu.menu_tasks

    override fun createHeader(inflater: LayoutInflater, container: ViewGroup): View {
        header = ViewTasksHeaderBinding.inflate(inflater, container, false)
        header.statusChips.setOnCheckedStateChangeListener { _, checked ->
            status = when (checked.firstOrNull()) {
                R.id.chip_todo -> TaskStatus.TODO
                R.id.chip_in_progress -> TaskStatus.IN_PROGRESS
                R.id.chip_done -> TaskStatus.DONE
                else -> null
            }
            applyFilters()
        }
        header.studentChip.setOnClickListener { pickStudent(it) }
        header.studentChip.setOnCloseIconClickListener { pickStudent(it) }
        header.searchInput.doAfterTextChanged { applyFilters() }
        updateStudentChip()
        return header.root
    }

    override fun setupList() {
        binding.recycler.adapter = adapter
    }

    override suspend fun fetch() {
        students = Repositories.students.getAll().associateBy { it.id!! }
        // Zadania studentów w archiwum są ukryte razem z nimi.
        tasks = Repositories.tasks.getAll().filter { it.studentId in students }
        if (studentId != null && studentId !in students) studentId = null
    }

    override fun visibleItems(): List<Task> {
        val query = query()
        return tasks
            .filter { status == null || it.status == status }
            .filter { studentId == null || it.studentId == studentId }
            .filter { query.isEmpty() || it.title.contains(query, true) || it.description.contains(query, true) }
            .sortedByDescending { parseInstant(it.createdAt) }
    }

    override fun showItems(items: List<Task>) {
        updateStudentChip()
        adapter.submit(items, students)
    }

    override fun emptyState(): StateView.Empty =
        if (status != null || studentId != null || query().isNotEmpty()) {
            StateView.Empty(
                icon = R.drawable.ic_search,
                title = R.string.state_no_results_title,
                message = getString(R.string.tasks_no_results),
            )
        } else {
            StateView.Empty(
                icon = R.drawable.ic_task,
                title = R.string.state_empty_title,
                message = getString(R.string.tasks_empty_text),
                actionText = R.string.dash_add_task,
                actionIcon = R.drawable.ic_add,
                action = ::onAddClicked,
            )
        }

    override fun onAddClicked() = results.launch(TaskFormActivity.createIntent(requireContext(), studentId))

    override fun onMenuItemClick(itemId: Int): Boolean {
        if (itemId != R.id.action_search) return false
        val show = !header.searchLayout.isVisible
        header.searchLayout.isVisible = show
        if (show) header.searchInput.requestFocus() else header.searchInput.text = null
        return true
    }

    private fun pickStudent(anchor: View) {
        val sorted = students.values.sortedBy { it.fullName }
        PopupMenu(requireContext(), anchor).apply {
            menu.add(0, 0, 0, R.string.tasks_student_all)
            sorted.forEachIndexed { index, student -> menu.add(0, index + 1, index + 1, student.fullName) }
            setOnMenuItemClickListener { item ->
                studentId = if (item.itemId == 0) null else sorted[item.itemId - 1].id
                updateStudentChip()
                applyFilters()
                true
            }
        }.show()
    }

    private fun updateStudentChip() {
        val name = studentId?.let(students::get)?.fullName ?: getString(R.string.tasks_student_all)
        header.studentChip.text = getString(R.string.tasks_student_filter, name)
    }

    private fun query(): String = header.searchInput.text?.toString()?.trim().orEmpty()
}
