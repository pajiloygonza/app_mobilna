package com.studenttaskmanager.model.repository

import com.studenttaskmanager.model.entity.Student
import com.studenttaskmanager.model.remote.ApiException
import com.studenttaskmanager.model.remote.expect
import com.studenttaskmanager.model.repository.memory.InMemoryStudentRepository
import com.studenttaskmanager.model.repository.memory.InMemoryTaskRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Dane demo zachowują się jak backend: 404 po usunięciu, kaskady, 409 na zajęty e-mail. */
class InMemoryRepositoryTest {

    private val tasks = InMemoryTaskRepository()
    private val students = InMemoryStudentRepository(tasks)

    @Test
    fun `miekkie usuniecie studenta ukrywa jego zadania`() = runTest {
        val before = tasks.find(studentId = 1).size
        assertTrue(before > 0)

        students.softDelete(1)

        assertTrue(tasks.find(studentId = 1).isEmpty())
        assertTrue(students.getAll().none { it.id == 1L })
        expect<ApiException.NotFound> { students.getById(1) }
    }

    @Test
    fun `trwale usuniecie dziala tez na miekko usunietym`() = runTest {
        students.softDelete(2)
        students.deletePermanently(2)
        expect<ApiException.NotFound> { students.deletePermanently(2) }
    }

    @Test
    fun `zajety e-mail bez wzgledu na wielkosc liter daje 409`() = runTest {
        expect<ApiException.Conflict> {
            students.create(Student(firstName = "X", lastName = "Y", email = "ANNA.KOWALSKA@student.pl"))
        }
    }

    @Test
    fun `filtr statusu i studenta`() = runTest {
        val all = tasks.getAll()
        val filtered = tasks.find(studentId = 1, status = all.first { it.studentId == 1L }.status)
        assertTrue(filtered.isNotEmpty())
        assertTrue(filtered.all { it.studentId == 1L })
        assertEquals(1, filtered.map { it.status }.distinct().size)
    }
}
