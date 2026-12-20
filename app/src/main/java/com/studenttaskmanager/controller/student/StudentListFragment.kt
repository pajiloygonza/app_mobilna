package com.studenttaskmanager.controller.student

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.PopupMenu
import androidx.core.widget.doAfterTextChanged
import com.studenttaskmanager.R
import com.studenttaskmanager.controller.base.BaseListFragment
import com.studenttaskmanager.databinding.ViewStudentsHeaderBinding
import com.studenttaskmanager.model.entity.Student
import com.studenttaskmanager.model.repository.Repositories
import com.studenttaskmanager.view.common.StateView
import com.studenttaskmanager.view.student.StudentAdapter

/** Lista studentów: wyszukiwarka, filtr Aktywni/Archiwum, liczba zadań na karcie. */
class StudentListFragment : BaseListFragment<Student>() {

    private lateinit var header: ViewStudentsHeaderBinding
    private val adapter = StudentAdapter { student ->
        student.id?.let { results.launch(StudentDetailsActivity.intent(requireContext(), it)) }
    }

    private var students: List<Student> = emptyList()
    private var taskCounts: Map<Long, Int> = emptyMap()
    private var showArchived = false

    override val titleRes = R.string.nav_students
    override val menuRes = R.menu.menu_students

    override fun createHeader(inflater: LayoutInflater, container: ViewGroup): View {
        header = ViewStudentsHeaderBinding.inflate(inflater, container, false)
        header.searchInput.doAfterTextChanged { applyFilters() }
        return header.root
    }

    override fun setupList() {
        binding.recycler.adapter = adapter
    }

    override suspend fun fetch() {
        students = Repositories.students.getAll(archived = showArchived)
        taskCounts = Repositories.tasks.getAll().groupingBy { it.studentId }.eachCount()
    }

    override fun visibleItems(): List<Student> {
        val query = query()
        return students
            .filter { query.isEmpty() || it.fullName.contains(query, true) || it.email.contains(query, true) }
            .sortedWith(compareBy({ it.lastName.lowercase() }, { it.firstName.lowercase() }))
    }

    override fun showItems(items: List<Student>) {
        header.count.text = resources.getQuantityString(R.plurals.students_count, items.size, items.size)
        adapter.submit(items, taskCounts)
    }

    override fun emptyState(): StateView.Empty = when {
        query().isNotEmpty() -> StateView.Empty(
            icon = R.drawable.ic_search,
            title = R.string.state_no_results_title,
            message = getString(R.string.students_no_results, query()),
        )
        showArchived -> StateView.Empty(
            icon = R.drawable.ic_archive,
            title = R.string.state_empty_title,
            message = getString(R.string.students_archive_empty),
        )
        else -> StateView.Empty(
            icon = R.drawable.ic_people,
            title = R.string.state_empty_title,
            message = getString(R.string.students_empty_text),
            actionText = R.string.dash_add_student,
            actionIcon = R.drawable.ic_person_add,
            action = ::onAddClicked,
        )
    }

    override fun onAddClicked() = results.launch(CreateStudentActivity.intent(requireContext()))

    override fun onMenuItemClick(itemId: Int): Boolean {
        if (itemId != R.id.action_filter) return false
        val anchor = binding.toolbar.findViewById<View>(R.id.action_filter) ?: binding.toolbar
        PopupMenu(requireContext(), anchor).apply {
            menu.add(0, FILTER_ACTIVE, 0, R.string.students_filter_active).isChecked = !showArchived
            menu.add(0, FILTER_ARCHIVED, 1, R.string.students_filter_archived).isChecked = showArchived
            menu.setGroupCheckable(0, true, true)
            setOnMenuItemClickListener { item ->
                val archived = item.itemId == FILTER_ARCHIVED
                if (archived != showArchived) {
                    showArchived = archived
                    binding.addButton.visibility = if (archived) View.GONE else View.VISIBLE
                    reload()
                }
                true
            }
        }.show()
        return true
    }

    private fun query(): String = header.searchInput.text?.toString()?.trim().orEmpty()

    private companion object {
        const val FILTER_ACTIVE = 1
        const val FILTER_ARCHIVED = 2
    }
}
