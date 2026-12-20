package com.studenttaskmanager.controller.student

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.widget.doAfterTextChanged
import com.studenttaskmanager.R
import com.studenttaskmanager.controller.base.BaseListFragment
import com.studenttaskmanager.databinding.ViewStudentsHeaderBinding
import com.studenttaskmanager.model.entity.Student
import com.studenttaskmanager.model.repository.Repositories
import com.studenttaskmanager.view.common.StateView
import com.studenttaskmanager.view.student.StudentAdapter

/** Lista aktywnych studentów (GET /api/v1/students): wyszukiwarka, liczba zadań na karcie. */
class StudentListFragment : BaseListFragment<Student>() {

    private lateinit var header: ViewStudentsHeaderBinding
    private val adapter = StudentAdapter { student ->
        student.id?.let { results.launch(StudentDetailsActivity.intent(requireContext(), it)) }
    }

    private var students: List<Student> = emptyList()
    private var taskCounts: Map<Long, Int> = emptyMap()

    override val titleRes = R.string.nav_students

    override fun createHeader(inflater: LayoutInflater, container: ViewGroup): View {
        header = ViewStudentsHeaderBinding.inflate(inflater, container, false)
        header.searchInput.doAfterTextChanged { applyFilters() }
        return header.root
    }

    override fun setupList() {
        binding.recycler.adapter = adapter
    }

    override suspend fun fetch() {
        students = Repositories.students.getAll()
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

    private fun query(): String = header.searchInput.text?.toString()?.trim().orEmpty()

}
