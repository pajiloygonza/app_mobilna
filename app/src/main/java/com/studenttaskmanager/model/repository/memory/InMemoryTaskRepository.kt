package com.studenttaskmanager.model.repository.memory

import com.studenttaskmanager.model.entity.Task
import com.studenttaskmanager.model.entity.TaskStatus
import com.studenttaskmanager.model.repository.TaskRepository

class InMemoryTaskRepository : InMemoryRepository<Task>(), TaskRepository {

    override fun seed() = listOf(
        Task(title = "Lab 1: Kotlin basics", description = "Solve exercises 1–10 and push to the repository.",
            dueDate = "2026-12-28", status = TaskStatus.IN_PROGRESS, studentId = 1),
        Task(title = "UML class diagram", description = "Diagram for the Student Task Manager model layer.",
            dueDate = "2027-01-08", status = TaskStatus.TODO, studentId = 1),
        Task(title = "Report on MVC", description = "Two pages: how MVC maps onto Android activities.",
            dueDate = "2026-12-22", status = TaskStatus.DONE, studentId = 2),
        Task(title = "RecyclerView demo", description = "List with click handling and empty state.",
            dueDate = null, status = TaskStatus.TODO, studentId = null),
    )

    override fun withId(item: Task, id: Long) = item.copy(id = id)

    override suspend fun getByStudent(studentId: Long): List<Task> =
        getAll().filter { it.studentId == studentId }
}
