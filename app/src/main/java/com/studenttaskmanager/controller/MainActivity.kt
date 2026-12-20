package com.studenttaskmanager.controller

import android.os.Bundle
import android.widget.TextView
import com.studenttaskmanager.R
import com.studenttaskmanager.controller.base.BaseActivity
import com.studenttaskmanager.controller.student.StudentListActivity
import com.studenttaskmanager.controller.task.TaskListActivity
import com.studenttaskmanager.databinding.ActivityMainBinding
import com.studenttaskmanager.model.repository.Repositories

/** Главный экран: два раздела и число записей в каждом. */
class MainActivity : BaseActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentRoot(binding.root, binding.appBar.toolbar, getString(R.string.app_name), showUp = false)

        binding.studentsCard.setOnClickListener { startActivity(StudentListActivity.intent(this)) }
        binding.tasksCard.setOnClickListener { startActivity(TaskListActivity.intent(this)) }
    }

    override fun onStart() {
        super.onStart()
        loadCount(binding.studentsCount, R.plurals.main_students_count) { Repositories.students.getAll().size }
        loadCount(binding.tasksCount, R.plurals.main_tasks_count) { Repositories.tasks.getAll().size }
    }

    private fun loadCount(target: TextView, pluralsRes: Int, count: suspend () -> Int) {
        target.setText(R.string.main_count_loading)
        launchSafely(onError = { target.setText(R.string.main_count_error) }) {
            val n = count()
            target.text = resources.getQuantityString(pluralsRes, n, n)
        }
    }
}
