package com.studenttaskmanager.view.student

import android.view.LayoutInflater
import android.view.ViewGroup
import com.studenttaskmanager.R
import com.studenttaskmanager.databinding.ItemStudentBinding
import com.studenttaskmanager.model.entity.Student
import com.studenttaskmanager.view.common.BaseListAdapter

/** Lista studentów; [taskCounts] — liczba zadań po id studenta. */
class StudentAdapter(
    onItemClick: (Student) -> Unit,
) : BaseListAdapter<Student, ItemStudentBinding>(onItemClick) {

    private var taskCounts: Map<Long, Int> = emptyMap()

    fun submit(students: List<Student>, taskCounts: Map<Long, Int>) {
        val countsChanged = taskCounts != this.taskCounts
        this.taskCounts = taskCounts
        submitList(students) { if (countsChanged) notifyItemRangeChanged(0, itemCount) }
    }

    override fun inflate(inflater: LayoutInflater, parent: ViewGroup) =
        ItemStudentBinding.inflate(inflater, parent, false)

    override fun bind(binding: ItemStudentBinding, item: Student) {
        val resources = binding.root.resources
        val count = item.id?.let(taskCounts::get) ?: 0
        binding.avatar.setStudent(item)
        binding.name.text = item.fullName
        binding.email.text = item.email
        binding.tasksBadge.text = resources.getQuantityString(R.plurals.tasks_count, count, count)
    }
}
