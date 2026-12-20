package com.studenttaskmanager.model.repository.memory

import com.studenttaskmanager.model.entity.Student
import com.studenttaskmanager.model.remote.ApiException
import com.studenttaskmanager.model.repository.StudentRepository

/**
 * Jak backend: e-mail unikalny bez względu na wielkość liter (także wśród usuniętych) → 409,
 * miękkie usunięcie ukrywa też zadania studenta, trwałe — usuwa je.
 */
class InMemoryStudentRepository(
    private val tasks: InMemoryTaskRepository,
) : InMemoryRepository<Student>(), StudentRepository {

    override fun seed() = listOf(
        Student(firstName = "Anna", lastName = "Kowalska", email = "anna.kowalska@student.pl"),
        Student(firstName = "Jan", lastName = "Nowak", email = "jan.nowak@student.pl"),
        Student(firstName = "Katarzyna", lastName = "Wiśniewska", email = "k.wisniewska@student.pl"),
        Student(firstName = "Piotr", lastName = "Wójcik", email = "piotr.wojcik@student.pl"),
        Student(firstName = "Magdalena", lastName = "Lewandowska", email = "m.lewandowska@student.pl"),
        Student(firstName = "Michał", lastName = "Zieliński", email = "m.zielinski@student.pl"),
    )

    override fun withId(item: Student, id: Long) = item.copy(id = id)

    override fun withDeletedAt(item: Student, deletedAt: String?) = item.copy(deletedAt = deletedAt)

    override fun checkConstraints(item: Student, all: Collection<Student>) {
        if (all.any { it.email.equals(item.email.trim(), ignoreCase = true) }) {
            throw ApiException.Conflict("Database constraint conflict")
        }
    }

    override suspend fun softDelete(id: Long) {
        super.softDelete(id)
        val time = now()
        tasks.updateWhere({ it.studentId == id && !it.isArchived }) { it.copy(deletedAt = time) }
    }

    override suspend fun deletePermanently(id: Long) {
        super.deletePermanently(id)
        tasks.updateWhere({ it.studentId == id }) { null }
    }
}
