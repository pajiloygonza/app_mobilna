package com.studenttaskmanager.view.student

import android.view.LayoutInflater
import android.view.ViewGroup
import com.studenttaskmanager.databinding.ItemStudentBinding
import com.studenttaskmanager.model.entity.Student
import com.studenttaskmanager.view.common.BaseListAdapter

class StudentAdapter(
    onItemClick: (Student) -> Unit,
    private val onTasksClick: (Student) -> Unit,
) : BaseListAdapter<Student, ItemStudentBinding>(onItemClick) {

    override fun inflate(inflater: LayoutInflater, parent: ViewGroup) =
        ItemStudentBinding.inflate(inflater, parent, false)

    override fun bind(binding: ItemStudentBinding, item: Student) {
        binding.name.text = item.fullName
        binding.email.text = item.email
        binding.group.text = item.group
        binding.tasksButton.setOnClickListener { onTasksClick(item) }
    }
}
