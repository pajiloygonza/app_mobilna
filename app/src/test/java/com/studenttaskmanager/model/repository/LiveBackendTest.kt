package com.studenttaskmanager.model.repository

import com.studenttaskmanager.model.entity.Student
import com.studenttaskmanager.model.entity.Task
import com.studenttaskmanager.model.entity.TaskStatus
import com.studenttaskmanager.model.remote.ApiException
import com.studenttaskmanager.model.remote.RetrofitClient
import com.studenttaskmanager.model.remote.StudentApi
import com.studenttaskmanager.model.remote.TaskApi
import com.studenttaskmanager.model.remote.expect
import com.studenttaskmanager.model.repository.remote.RemoteStudentRepository
import com.studenttaskmanager.model.repository.remote.RemoteTaskRepository
import kotlinx.coroutines.test.runTest
import okhttp3.HttpUrl.Companion.toHttpUrl
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Test

/**
 * Pełny scenariusz CRUD na prawdziwym backendzie. Domyślnie pomijany; uruchomienie:
 * `docker compose up -d`, potem `./gradlew testDebugUnitTest -PliveApiUrl=http://localhost:8080/`.
 */
class LiveBackendTest {

    private lateinit var students: RemoteStudentRepository
    private lateinit var tasks: RemoteTaskRepository

    @Before
    fun setUp() {
        val url = System.getProperty("liveApiUrl")
        assumeTrue("Brak -PliveApiUrl — test na żywym backendzie pominięty", url != null)
        val retrofit = RetrofitClient.build(url!!.toHttpUrl())
        students = RemoteStudentRepository(retrofit.create(StudentApi::class.java))
        tasks = RemoteTaskRepository(retrofit.create(TaskApi::class.java))
    }

    @Test
    fun `pelny scenariusz CRUD, filtry, usuwanie i bledy`() = runTest {
        val email = "test.${System.nanoTime()}@example.com"

        // Studenci: POST, GET, GET lista, PUT
        val student = students.create(Student(firstName = "Anna", lastName = "Test", email = email))
        val sid = assertNotNull(student.id).let { student.id!! }
        assertEquals("Anna", students.getById(sid).firstName)
        assertTrue(students.getAll().any { it.id == sid })
        assertEquals("Ala", students.update(student.copy(firstName = "Ala")).firstName)

        // 409 — e-mail zajęty (bez względu na wielkość liter), 400 — niepoprawny e-mail z błędem pola
        expect<ApiException.Conflict> { students.create(Student(firstName = "B", lastName = "C", email = email.uppercase())) }
        val bad = expect<ApiException.BadRequest> { students.create(Student(firstName = "B", lastName = "C", email = "zly")) }
        assertTrue(bad.fieldErrors.containsKey("email"))

        // Zadania: POST, GET, PUT, filtry
        val task = tasks.create(Task(title = "Rozdział 1", description = "", status = TaskStatus.TODO, studentId = sid))
        val tid = task.id!!
        assertNotNull(task.createdAt)
        assertEquals("", tasks.getById(tid).description)
        tasks.update(task.copy(status = TaskStatus.DONE, description = "Notatki"))
        assertEquals(listOf(tid), tasks.find(studentId = sid, status = TaskStatus.DONE).map { it.id })
        assertTrue(tasks.find(studentId = sid, status = TaskStatus.TODO).isEmpty())
        assertTrue(tasks.find(status = TaskStatus.DONE).any { it.id == tid })

        // Zadanie: miękkie usunięcie → 404, trwałe działa też na usuniętym
        tasks.softDelete(tid)
        expect<ApiException.NotFound> { tasks.getById(tid) }
        tasks.deletePermanently(tid)
        expect<ApiException.NotFound> { tasks.deletePermanently(tid) }

        // Student: miękkie usunięcie ukrywa jego zadania, filtr po nim → 404
        val second = tasks.create(Task(title = "Drugie", description = "x", status = TaskStatus.IN_PROGRESS, studentId = sid))
        students.softDelete(sid)
        expect<ApiException.NotFound> { students.getById(sid) }
        expect<ApiException.NotFound> { tasks.getById(second.id!!) }
        expect<ApiException.NotFound> { tasks.find(studentId = sid) }
        expect<ApiException.NotFound> { tasks.create(Task(title = "X", description = "", status = TaskStatus.TODO, studentId = sid)) }

        // Trwałe usunięcie zwalnia e-mail
        students.deletePermanently(sid)
        val again = students.create(Student(firstName = "Anna", lastName = "Test", email = email))
        students.deletePermanently(again.id!!)
    }
}
