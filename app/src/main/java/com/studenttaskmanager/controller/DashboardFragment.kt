package com.studenttaskmanager.controller

import android.os.Bundle
import android.view.View
import com.studenttaskmanager.R
import com.studenttaskmanager.controller.base.BaseFragment
import com.studenttaskmanager.controller.base.ResultLauncher
import com.studenttaskmanager.controller.student.CreateStudentActivity
import com.studenttaskmanager.controller.task.TaskDetailsActivity
import com.studenttaskmanager.controller.task.TaskFormActivity
import com.studenttaskmanager.databinding.FragmentDashboardBinding
import com.studenttaskmanager.model.entity.Student
import com.studenttaskmanager.model.entity.Task
import com.studenttaskmanager.model.entity.TaskStatus
import com.studenttaskmanager.model.repository.Repositories
import com.studenttaskmanager.view.common.StateView
import com.studenttaskmanager.view.common.formatDayMonth
import com.studenttaskmanager.view.common.formatInstantDate
import com.studenttaskmanager.view.common.parseInstant
import com.studenttaskmanager.view.task.TaskRows
import java.time.LocalDate
import kotlin.math.roundToInt

/** Strona główna: liczniki, postęp, szybkie akcje i ostatnie zadania. */
class DashboardFragment : BaseFragment(R.layout.fragment_dashboard) {

    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!
    private lateinit var stateView: StateView
    private var loaded = false

    private val results = ResultLauncher(
        caller = this,
        owner = this,
        snackbarHost = { binding.root },
        onChanged = { reload() },
    )

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentDashboardBinding.bind(view)
        stateView = StateView(binding.state, binding.content)
        stateView.setOnRetryListener { reload() }

        binding.summary.text = getString(R.string.dash_summary, formatDayMonth(LocalDate.now()))
        val dark = ThemeSettings.isDark(requireContext())
        binding.themeButton.setImageResource(if (dark) R.drawable.ic_light_mode else R.drawable.ic_dark_mode)
        binding.themeButton.setOnClickListener { ThemeSettings.toggle(requireContext()) }

        binding.studentsCard.setOnClickListener { openTab(Tab.STUDENTS) }
        binding.tasksCard.setOnClickListener { openTab(Tab.TASKS) }
        binding.seeAllButton.setOnClickListener { openTab(Tab.TASKS) }
        binding.addStudentButton.setOnClickListener { results.launch(CreateStudentActivity.intent(requireContext())) }
        binding.addTaskButton.setOnClickListener { results.launch(TaskFormActivity.createIntent(requireContext())) }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        loaded = false
        _binding = null
    }

    override fun reload() {
        if (!loaded) stateView.showLoading()
        launchSafely(onError = stateView::showError) {
            val students = Repositories.students.getAll()
            // Zadania studentów w archiwum są ukryte razem z nimi.
            val activeIds = students.mapNotNull { it.id }.toSet()
            val tasks = Repositories.tasks.getAll().filter { it.studentId in activeIds }
            show(students, tasks)
            loaded = true
            stateView.showContent()
        }
    }

    private fun show(students: List<Student>, tasks: List<Task>) {
        val done = tasks.count { it.status == TaskStatus.DONE }
        val inProgress = tasks.count { it.status == TaskStatus.IN_PROGRESS }
        val todo = tasks.count { it.status == TaskStatus.TODO }
        val percent = if (tasks.isEmpty()) 0 else (done * 100f / tasks.size).roundToInt()

        binding.studentsCount.text = students.size.toString()
        binding.tasksCount.text = tasks.size.toString()
        binding.donePercent.text = getString(R.string.percent, percent)
        binding.doneOf.text = getString(R.string.dash_done_of, done, tasks.size)
        binding.doneProgress.setProgressCompat(percent, true)
        binding.legendDone.text = getString(R.string.dash_legend_done, done)
        binding.legendProgress.text = getString(R.string.dash_legend_progress, inProgress)
        binding.legendTodo.text = getString(R.string.dash_legend_todo, todo)
        binding.legendDone.setCompoundDrawablesRelativeWithIntrinsicBounds(R.drawable.dot_done, 0, 0, 0)
        binding.legendProgress.setCompoundDrawablesRelativeWithIntrinsicBounds(R.drawable.dot_progress, 0, 0, 0)
        binding.legendTodo.setCompoundDrawablesRelativeWithIntrinsicBounds(R.drawable.dot_todo, 0, 0, 0)

        val names = students.associate { it.id to it.fullName }
        val recent = tasks.sortedByDescending { parseInstant(it.createdAt) }.take(RECENT_COUNT)
        TaskRows.fill(
            container = binding.recentList,
            tasks = recent,
            subtitle = { task ->
                getString(R.string.task_meta, names[task.studentId].orEmpty(), formatInstantDate(task.createdAt).orEmpty())
            },
            separateCards = false,
            onClick = { task -> task.id?.let { results.launch(TaskDetailsActivity.intent(requireContext(), it)) } },
        )
        if (recent.isEmpty()) {
            binding.recentList.addView(
                layoutInflater.inflate(R.layout.item_task_row, binding.recentList, false).apply {
                    findViewById<android.widget.TextView>(R.id.title).setText(R.string.dash_recent_empty)
                    findViewById<View>(R.id.subtitle).visibility = View.GONE
                    findViewById<View>(R.id.status).visibility = View.GONE
                },
            )
        }
    }

    private companion object {
        const val RECENT_COUNT = 3
    }
}
