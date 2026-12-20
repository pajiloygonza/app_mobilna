package com.studenttaskmanager.view

import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.LinearLayout
import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import com.android.resources.NightMode
import com.google.android.material.card.MaterialCardView
import com.studenttaskmanager.R
import com.studenttaskmanager.databinding.ActivityStudentDetailsBinding
import com.studenttaskmanager.databinding.ActivityStudentFormBinding
import com.studenttaskmanager.databinding.ActivityTaskDetailsBinding
import com.studenttaskmanager.databinding.ActivityTaskFormBinding
import com.studenttaskmanager.databinding.DialogArchiveBinding
import com.studenttaskmanager.databinding.DialogHardDeleteBinding
import com.studenttaskmanager.databinding.FragmentDashboardBinding
import com.studenttaskmanager.databinding.FragmentListBinding
import com.studenttaskmanager.databinding.ViewStudentsHeaderBinding
import com.studenttaskmanager.databinding.ViewBottomNavBinding
import com.studenttaskmanager.databinding.ViewTasksHeaderBinding
import com.studenttaskmanager.model.entity.Student
import com.studenttaskmanager.model.entity.Task
import com.studenttaskmanager.model.entity.TaskStatus
import com.studenttaskmanager.view.common.DeleteDialogs
import com.studenttaskmanager.view.common.StateView
import com.studenttaskmanager.view.common.UiState
import com.studenttaskmanager.view.common.formatInstantDate
import com.studenttaskmanager.view.student.StudentAdapter
import com.studenttaskmanager.view.task.TaskAdapter
import com.studenttaskmanager.view.task.TaskRows
import org.junit.Rule
import org.junit.Test

/**
 * Zrzuty ekranów warstwy View (Paparazzi, bez emulatora) — do porównania z projektem
 * „Student Task Manager.html”. Zapis wzorców: ./gradlew :app:recordPaparazziDebug,
 * sprawdzenie: ./gradlew :app:verifyPaparazziDebug.
 */
class ScreenSnapshotTest {

    @get:Rule
    val paparazzi = Paparazzi(
        deviceConfig = DeviceConfig.PIXEL_5,
        theme = "Theme.StudentTaskManager",
        maxPercentDifference = 0.1,
    )

    private val students = listOf(
        Student(1, "Anna", "Kowalska", "anna.kowalska@student.pl"),
        Student(2, "Jan", "Nowak", "jan.nowak@student.pl"),
        Student(3, "Katarzyna", "Wiśniewska", "k.wisniewska@student.pl"),
        Student(4, "Piotr", "Wójcik", "piotr.wojcik@student.pl"),
        Student(5, "Magdalena", "Lewandowska", "m.lewandowska@student.pl"),
        Student(6, "Michał", "Zieliński", "m.zielinski@student.pl"),
    )
    private val tasks = listOf(
        Task(1042, "Projekt bazy danych", "Zaprojektuj schemat relacyjny systemu biblioteki uczelnianej wraz z diagramem ERD. Termin oddania przypada na koniec semestru zimowego.",
            TaskStatus.IN_PROGRESS, 1, "2026-12-12T10:00:00Z"),
        Task(1043, "Prezentacja z algorytmów", "Przygotuj prezentację o algorytmach sortowania i ich złożoności obliczeniowej.",
            TaskStatus.TODO, 2, "2026-12-15T12:00:00Z"),
        Task(1044, "Aplikacja w Kotlinie", "Zaimplementuj ekran logowania z walidacją pól oraz obsługą błędów sieciowych.",
            TaskStatus.DONE, 3, "2026-11-28T08:00:00Z"),
    )

    @Test
    fun dashboard() = snapshotDashboard()

    @Test
    fun dashboardDark() {
        paparazzi.unsafeUpdateConfig(DeviceConfig.PIXEL_5.copy(nightMode = NightMode.NIGHT))
        snapshotDashboard()
    }

    @Test
    fun students() {
        val (screen, list) = listScreen(R.string.nav_students, R.menu.menu_students)
        val header = ViewStudentsHeaderBinding.inflate(paparazzi.layoutInflater, list.header, true)
        header.count.text = "6 studentów"
        list.recycler.adapter = StudentAdapter {}.apply { submit(students, mapOf(1L to 5, 2L to 3, 3L to 4, 4L to 2, 5L to 6, 6L to 1)) }
        StateView(list.state, list.recycler).render(UiState.Content(Unit))
        paparazzi.snapshot(screen)
    }

    @Test
    fun studentsLoading() = listState(UiState.Loading)

    @Test
    fun studentsEmpty() = listState(UiState.Empty)

    @Test
    fun studentsError() = listState(UiState.Error(IllegalStateException("HTTP 500")))

    @Test
    fun studentsOffline() = listState(UiState.NoInternet)

    @Test
    fun tasks() {
        val (screen, list) = listScreen(R.string.nav_tasks, R.menu.menu_tasks)
        ViewTasksHeaderBinding.inflate(paparazzi.layoutInflater, list.header, true)
            .studentChip.text = "Student: Wszyscy"
        list.recycler.adapter = TaskAdapter {}.apply { submit(tasks, students.associateBy { it.id!! }) }
        StateView(list.state, list.recycler).render(UiState.Content(Unit))
        paparazzi.snapshot(screen)
    }

    @Test
    fun studentDetails() {
        val b = ActivityStudentDetailsBinding.inflate(paparazzi.layoutInflater)
        val anna = students[0]
        b.avatar.setStudent(anna)
        b.name.text = anna.fullName
        b.email.text = anna.email
        b.statTasks.text = "5"
        b.statDone.text = "3"
        b.statProgress.text = "2"
        val own = listOf(
            tasks[0],
            Task(2, "Testy jednostkowe", "", TaskStatus.TODO, 1, "2026-12-18T09:30:00Z"),
            Task(3, "Diagram klas UML", "", TaskStatus.IN_PROGRESS, 1, "2026-12-09T14:00:00Z"),
        )
        TaskRows.fill(b.taskList, own, { "Utworzono ${formatInstantDate(it.createdAt)}" }, separateCards = true) {}
        b.nav.bottomNav.selectedItemId = R.id.nav_students
        StateView(b.state, b.content).render(UiState.Content(Unit))
        paparazzi.snapshot(b.root)
    }

    @Test
    fun studentFormValidation() {
        val b = ActivityStudentFormBinding.inflate(paparazzi.layoutInflater)
        b.toolbar.setTitle(R.string.student_create_title)
        b.firstNameInput.setText("Anna")
        b.lastNameLayout.error = "Nazwisko jest wymagane"
        b.emailInput.setText("anna.kowalska@student")
        b.emailLayout.error = "Podaj poprawny adres e-mail, np. imie@uczelnia.pl"
        StateView(b.state, b.content).render(UiState.Content(Unit))
        paparazzi.snapshot(b.root)
    }

    @Test
    fun taskDetails() {
        val b = ActivityTaskDetailsBinding.inflate(paparazzi.layoutInflater)
        val task = tasks[0]
        b.status.setStatus(task.status)
        b.taskId.text = "ID #1042"
        b.title.text = task.title
        b.description.text = task.description
        b.avatar.setStudent(students[0])
        b.student.text = students[0].fullName
        b.created.text = formatInstantDate(task.createdAt)
        b.nav.bottomNav.selectedItemId = R.id.nav_tasks
        StateView(b.state, b.content).render(UiState.Content(Unit))
        paparazzi.snapshot(b.root)
    }

    @Test
    fun taskForm() {
        val b = ActivityTaskFormBinding.inflate(paparazzi.layoutInflater)
        b.toolbar.setTitle(R.string.task_edit_title)
        b.titleInput.setText("Projekt bazy danych")
        b.descriptionInput.setText("Zaprojektuj schemat relacyjny systemu biblioteki uczelnianej wraz z diagramem ERD.")
        b.studentInput.setText("Anna Kowalska", false)
        b.statusGroup.check(R.id.status_in_progress)
        StateView(b.state, b.content).render(UiState.Content(Unit))
        paparazzi.snapshot(b.root)
    }

    @Test
    fun archiveDialog() {
        val b = DialogArchiveBinding.inflate(paparazzi.layoutInflater)
        b.message.text = DeleteDialogs.boldName(paparazzi.context, R.string.archive_student_text, "Anna Kowalska")
        paparazzi.snapshot(onScrim(b.root))
    }

    @Test
    fun hardDeleteDialog() {
        val b = DialogHardDeleteBinding.inflate(paparazzi.layoutInflater)
        b.message.text = DeleteDialogs.boldName(paparazzi.context, R.string.hard_student_text, "Anna Kowalska", 5)
        b.confirmCheckbox.isChecked = true
        b.confirmButton.isEnabled = true
        paparazzi.snapshot(onScrim(b.root))
    }

    private fun snapshotDashboard() {
        val b = FragmentDashboardBinding.inflate(paparazzi.layoutInflater)
        b.summary.text = "Oto podsumowanie na dziś, 20 grudnia"
        b.studentsCount.text = "24"
        b.tasksCount.text = "58"
        b.donePercent.text = "67%"
        b.doneOf.text = "39 z 58 zadań"
        b.doneProgress.progress = 67
        b.legendDone.text = "39 ukończone"
        b.legendProgress.text = "12 w trakcie"
        b.legendTodo.text = "7 do zrobienia"
        b.legendDone.setCompoundDrawablesRelativeWithIntrinsicBounds(R.drawable.dot_done, 0, 0, 0)
        b.legendProgress.setCompoundDrawablesRelativeWithIntrinsicBounds(R.drawable.dot_progress, 0, 0, 0)
        b.legendTodo.setCompoundDrawablesRelativeWithIntrinsicBounds(R.drawable.dot_todo, 0, 0, 0)
        val names = students.associate { it.id to it.fullName }
        TaskRows.fill(b.recentList, tasks, { "${names[it.studentId]} · ${formatInstantDate(it.createdAt)}" }, separateCards = false) {}
        StateView(b.state, b.content).render(UiState.Content(Unit))
        paparazzi.snapshot(withBottomNav(b.root, R.id.nav_home))
    }

    private fun listState(state: UiState<*>) {
        val (screen, list) = listScreen(R.string.nav_students, R.menu.menu_students)
        ViewStudentsHeaderBinding.inflate(paparazzi.layoutInflater, list.header, true).count.text = ""
        val stateView = StateView(list.state, list.recycler, skeleton = list.skeleton.root)
        stateView.setOnRetryListener {}
        stateView.empty = StateView.Empty(
            icon = R.drawable.ic_people,
            title = R.string.state_empty_title,
            message = paparazzi.context.getString(R.string.students_empty_text),
            actionText = R.string.dash_add_student,
            actionIcon = R.drawable.ic_person_add,
            action = {},
        )
        stateView.render(state)
        paparazzi.snapshot(screen)
    }

    private fun listScreen(title: Int, menu: Int): Pair<View, FragmentListBinding> {
        val list = FragmentListBinding.inflate(paparazzi.layoutInflater)
        list.toolbar.setTitle(title)
        list.toolbar.inflateMenu(menu)
        val selected = if (title == R.string.nav_tasks) R.id.nav_tasks else R.id.nav_students
        return withBottomNav(list.root, selected) to list
    }

    /** Fragment + dolna nawigacja, jak w MainActivity. */
    private fun withBottomNav(content: View, selected: Int): View {
        val context = paparazzi.context
        val nav = ViewBottomNavBinding.inflate(paparazzi.layoutInflater)
        nav.bottomNav.selectedItemId = selected
        return LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(context.getColor(R.color.stm_background))
            addView(content, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f))
            addView(nav.root)
        }
    }

    private fun onScrim(dialog: View): View {
        val context = paparazzi.context
        val card = MaterialCardView(context).apply {
            radius = context.resources.getDimension(R.dimen.corner_dialog)
            setCardBackgroundColor(context.getColor(R.color.stm_surface))
            addView(dialog)
        }
        return FrameLayout(context).apply {
            setBackgroundColor(context.getColor(R.color.stm_scrim))
            val margin = (24 * resources.displayMetrics.density).toInt()
            addView(card, FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT, Gravity.CENTER)
                .apply { setMargins(margin, 0, margin, 0) })
        }
    }
}
