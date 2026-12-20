package com.studenttaskmanager.model.repository.memory

import com.studenttaskmanager.model.entity.Task
import com.studenttaskmanager.model.entity.TaskStatus
import com.studenttaskmanager.model.repository.TaskRepository

class InMemoryTaskRepository : InMemoryRepository<Task>(), TaskRepository {

    override fun seed() = listOf(
        task("Projekt bazy danych", "Zaprojektuj schemat relacyjny systemu biblioteki uczelnianej wraz z diagramem ERD.",
            TaskStatus.IN_PROGRESS, 1, "2026-12-12T10:00:00Z"),
        task("Testy jednostkowe", "Napisz testy jednostkowe dla warstwy repozytorium.",
            TaskStatus.TODO, 1, "2026-12-18T09:30:00Z"),
        task("Diagram klas UML", "Przygotuj diagram klas dla modułu zadań.",
            TaskStatus.IN_PROGRESS, 1, "2026-12-09T14:00:00Z"),
        task("Prezentacja z algorytmów", "Przygotuj prezentację o algorytmach sortowania i ich złożoności obliczeniowej.",
            TaskStatus.TODO, 2, "2026-12-15T12:00:00Z"),
        task("Aplikacja w Kotlinie", "Zaimplementuj ekran logowania z walidacją pól oraz obsługą błędów sieciowych.",
            TaskStatus.DONE, 3, "2026-11-28T08:00:00Z"),
        task("Raport z laboratorium", "Opisz wyniki pomiarów z ostatnich zajęć.",
            TaskStatus.DONE, 4, "2026-12-01T16:00:00Z"),
        task("Esej o MVC", "Dwie strony: jak wzorzec MVC przekłada się na aktywności w Androidzie.",
            TaskStatus.TODO, 5, "2026-12-17T11:00:00Z"),
    )

    private fun task(title: String, description: String, status: TaskStatus, studentId: Long, createdAt: String) =
        Task(title = title, description = description, status = status, studentId = studentId, createdAt = createdAt)

    override fun withId(item: Task, id: Long) = item.copy(id = id)

    override fun withDeletedAt(item: Task, deletedAt: String?) = item.copy(deletedAt = deletedAt)

    override fun onCreate(item: Task) = item.copy(createdAt = now())

    override suspend fun getAll(): List<Task> = find()

    override suspend fun find(studentId: Long?, status: TaskStatus?): List<Task> = io {
        active().filter { (studentId == null || it.studentId == studentId) && (status == null || it.status == status) }
    }
}
