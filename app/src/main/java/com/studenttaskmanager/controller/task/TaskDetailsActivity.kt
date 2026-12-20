package com.studenttaskmanager.controller.task

import android.content.Context
import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.Toast
import androidx.core.content.ContextCompat
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.studenttaskmanager.R
import com.studenttaskmanager.controller.base.BaseActivity
import com.studenttaskmanager.databinding.ActivityTaskDetailsBinding
import com.studenttaskmanager.model.entity.Student
import com.studenttaskmanager.model.entity.Task
import com.studenttaskmanager.model.entity.TaskStatus
import com.studenttaskmanager.model.repository.Repositories
import com.studenttaskmanager.view.common.StateView
import com.studenttaskmanager.view.common.formatIsoDate
import com.studenttaskmanager.view.common.toUserMessage
import com.studenttaskmanager.view.task.colorRes
import com.studenttaskmanager.view.task.labelRes

class TaskDetailsActivity : BaseActivity() {

    private lateinit var binding: ActivityTaskDetailsBinding
    private lateinit var stateView: StateView
    private val taskId: Long by lazy { intent.getLongExtra(EXTRA_TASK_ID, -1) }
    private var task: Task? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTaskDetailsBinding.inflate(layoutInflater)
        setContentRoot(binding.root, binding.appBar.toolbar, getString(R.string.task_details_title))

        stateView = StateView(binding.state, binding.content, binding.actions)
        stateView.setOnRetryListener { load() }
        binding.editButton.setOnClickListener { startActivity(TaskFormActivity.editIntent(this, taskId)) }
        binding.statusButton.setOnClickListener { toggleDone() }
    }

    /** onStart, а не onCreate: после редактирования экран должен показать свежие данные. */
    override fun onStart() {
        super.onStart()
        load()
    }

    private fun load() {
        stateView.showLoading()
        launchSafely(onError = stateView::showError) {
            val loaded = Repositories.tasks.getById(taskId)
            show(loaded, loadStudent(loaded.studentId))
            stateView.showContent()
        }
    }

    /** Студента могли удалить — тогда задание показываем как неназначенное, а не ошибкой. */
    private suspend fun loadStudent(id: Long?): Student? = id?.let {
        try {
            Repositories.students.getById(it)
        } catch (_: NoSuchElementException) {
            null
        }
    }

    private fun show(task: Task, student: Student?) {
        this.task = task
        binding.title.text = task.title
        binding.statusChip.setText(task.status.labelRes)
        binding.statusChip.chipBackgroundColor =
            ColorStateList.valueOf(ContextCompat.getColor(this, task.status.colorRes)).withAlpha(40)
        binding.student.text = student?.fullName ?: getString(R.string.task_student_none)
        binding.dueDate.text = formatIsoDate(task.dueDate) ?: getString(R.string.task_due_none)
        binding.description.text = task.description.ifBlank { getString(R.string.task_no_description) }

        val done = task.status == TaskStatus.DONE
        binding.statusButton.setText(if (done) R.string.task_reopen else R.string.task_mark_done)
    }

    private fun toggleDone() {
        val current = task ?: return
        val newStatus = if (current.status == TaskStatus.DONE) TaskStatus.TODO else TaskStatus.DONE
        binding.statusButton.isEnabled = false
        launchSafely(onError = ::showActionError) {
            val updated = Repositories.tasks.update(current.copy(status = newStatus))
            show(updated, loadStudent(updated.studentId))
            binding.statusButton.isEnabled = true
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_delete, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId != R.id.action_delete) return super.onOptionsItemSelected(item)
        val current = task ?: return true
        MaterialAlertDialogBuilder(this)
            .setMessage(getString(R.string.task_delete_confirm, current.title))
            .setNegativeButton(R.string.action_cancel, null)
            .setPositiveButton(R.string.action_delete) { _, _ -> delete() }
            .show()
        return true
    }

    private fun delete() {
        launchSafely(onError = ::showActionError) {
            Repositories.tasks.delete(taskId)
            Toast.makeText(this, R.string.task_deleted, Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun showActionError(error: Throwable) {
        binding.statusButton.isEnabled = true
        Snackbar.make(binding.root, error.toUserMessage(this), Snackbar.LENGTH_LONG).show()
    }

    companion object {
        private const val EXTRA_TASK_ID = "task_id"

        fun intent(context: Context, taskId: Long) =
            Intent(context, TaskDetailsActivity::class.java).putExtra(EXTRA_TASK_ID, taskId)
    }
}
