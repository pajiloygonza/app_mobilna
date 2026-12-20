package com.studenttaskmanager.view.task

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import com.studenttaskmanager.databinding.ItemTaskBinding
import com.studenttaskmanager.model.entity.Student
import com.studenttaskmanager.model.entity.Task
import com.studenttaskmanager.view.common.BaseListAdapter

/** Karta zadania: tytuł, opis (2 linie), student, status. */
class TaskAdapter(
    onItemClick: (Task) -> Unit,
) : BaseListAdapter<Task, ItemTaskBinding>(onItemClick) {

    private var students: Map<Long, Student> = emptyMap()

    fun submit(tasks: List<Task>, students: Map<Long, Student>) {
        // DiffUtil porównuje tylko zadania; gdy zmienią się dane studentów — przerysować wiersze.
        val studentsChanged = students != this.students
        this.students = students
        submitList(tasks) { if (studentsChanged) notifyItemRangeChanged(0, itemCount) }
    }

    override fun inflate(inflater: LayoutInflater, parent: ViewGroup) =
        ItemTaskBinding.inflate(inflater, parent, false)

    override fun bind(binding: ItemTaskBinding, item: Task) {
        val student = students[item.studentId]
        binding.title.text = item.title
        binding.description.text = item.description
        binding.description.isVisible = item.description.isNotBlank()
        binding.avatar.setStudent(student)
        binding.student.text = student?.fullName.orEmpty()
        binding.status.setStatus(item.status)
    }
}
