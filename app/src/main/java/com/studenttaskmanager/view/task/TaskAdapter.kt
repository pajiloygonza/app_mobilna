package com.studenttaskmanager.view.task

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import com.studenttaskmanager.R
import com.studenttaskmanager.databinding.ItemTaskBinding
import com.studenttaskmanager.model.entity.Task
import com.studenttaskmanager.view.common.BaseListAdapter
import com.studenttaskmanager.view.common.formatIsoDate

/**
 * @param studentNames имя студента по id; задание без студента или с удалённым
 *   студентом показывается как «не назначено».
 * @param showStudent false — когда список уже отфильтрован по одному студенту.
 */
class TaskAdapter(
    onItemClick: (Task) -> Unit,
) : BaseListAdapter<Task, ItemTaskBinding>(onItemClick) {

    private var studentNames: Map<Long, String> = emptyMap()
    private var showStudent = true

    fun submit(tasks: List<Task>, studentNames: Map<Long, String>, showStudent: Boolean) {
        // DiffUtil сравнивает только задания; если сменились подписи — перерисовать строки.
        val labelsChanged = studentNames != this.studentNames || showStudent != this.showStudent
        this.studentNames = studentNames
        this.showStudent = showStudent
        submitList(tasks) { if (labelsChanged) notifyItemRangeChanged(0, itemCount) }
    }

    override fun inflate(inflater: LayoutInflater, parent: ViewGroup) =
        ItemTaskBinding.inflate(inflater, parent, false)

    override fun bind(binding: ItemTaskBinding, item: Task) {
        val context = binding.root.context
        binding.title.text = item.title
        binding.status.setText(item.status.labelRes)
        binding.status.setTextColor(ContextCompat.getColor(context, item.status.colorRes))

        binding.student.isVisible = showStudent
        binding.student.text = item.studentId?.let(studentNames::get)
            ?: context.getString(R.string.task_student_none)

        binding.dueDate.text = formatIsoDate(item.dueDate)
            ?.let { context.getString(R.string.task_due_format, it) }
            ?: context.getString(R.string.task_due_none)
    }
}
