package com.studenttaskmanager.model.remote

import com.studenttaskmanager.model.entity.Student
import com.studenttaskmanager.model.repository.remote.RemoteStudentRepository
import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.SocketPolicy
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test
import java.io.IOException

/** Żądania studentów zgodne z docs/api-contract.md i mapowanie odpowiedzi/błędów. */
class StudentApiTest {

    private val server = MockWebServer()
    private lateinit var repository: RemoteStudentRepository

    @Before
    fun setUp() {
        server.start()
        val api = RetrofitClient.build(server.url("/")).create(StudentApi::class.java)
        repository = RemoteStudentRepository(api)
    }

    @After
    fun tearDown() = server.shutdown()

    private fun json(code: Int, body: String) =
        MockResponse().setResponseCode(code).setHeader("Content-Type", "application/json").setBody(body)

    @Test
    fun `getAll wysyla GET na liste i mapuje odpowiedz`() = runTest {
        server.enqueue(json(200, """[{"id":1,"firstName":"Anna","lastName":"Nowak","email":"anna@example.com","deletedAt":null}]"""))

        val students = repository.getAll()

        val request = server.takeRequest()
        assertEquals("GET", request.method)
        assertEquals("/api/v1/students", request.path)
        assertEquals(listOf(Student(1, "Anna", "Nowak", "anna@example.com", null)), students)
    }

    @Test
    fun `getById wysyla GET z id`() = runTest {
        server.enqueue(json(200, """{"id":7,"firstName":"Jan","lastName":"Kos","email":"jan@example.com"}"""))

        val student = repository.getById(7)

        assertEquals("/api/v1/students/7", server.takeRequest().path)
        assertEquals("Jan Kos", student.fullName)
    }

    @Test
    fun `create wysyla POST z cialem StudentRequest`() = runTest {
        server.enqueue(json(201, """{"id":3,"firstName":"Anna","lastName":"Nowak","email":"anna@example.com"}"""))

        val created = repository.create(Student(firstName = " Anna ", lastName = "Nowak", email = "anna@example.com"))

        val request = server.takeRequest()
        assertEquals("POST", request.method)
        assertEquals("/api/v1/students", request.path)
        assertEquals("""{"firstName":"Anna","lastName":"Nowak","email":"anna@example.com"}""", request.body.readUtf8())
        assertEquals(3L, created.id)
    }

    @Test
    fun `update wysyla PUT na adres rekordu`() = runTest {
        server.enqueue(json(200, """{"id":3,"firstName":"Ala","lastName":"Nowak","email":"ala@example.com"}"""))

        repository.update(Student(3, "Ala", "Nowak", "ala@example.com"))

        val request = server.takeRequest()
        assertEquals("PUT", request.method)
        assertEquals("/api/v1/students/3", request.path)
        assertEquals("""{"firstName":"Ala","lastName":"Nowak","email":"ala@example.com"}""", request.body.readUtf8())
    }

    @Test
    fun `softDelete i deletePermanently wysylaja DELETE na rozne adresy`() = runTest {
        server.enqueue(MockResponse().setResponseCode(204))
        server.enqueue(MockResponse().setResponseCode(204))

        repository.softDelete(5)
        repository.deletePermanently(5)

        server.takeRequest().let { assertEquals("DELETE", it.method); assertEquals("/api/v1/students/5", it.path) }
        server.takeRequest().let { assertEquals("DELETE", it.method); assertEquals("/api/v1/students/5/permanent", it.path) }
    }

    @Test
    fun `400 daje BadRequest z bledami pol`() = runTest {
        server.enqueue(json(400, """{"timestamp":"2026-12-20T10:00:00Z","status":400,"message":"Validation failed","fieldErrors":{"email":"must be a well-formed email address"}}"""))

        val error = expect<ApiException.BadRequest> { repository.create(Student(firstName = "A", lastName = "B", email = "x")) }

        assertEquals(400, error.code)
        assertEquals("Validation failed", error.serverMessage)
        assertEquals(setOf("email"), error.fieldErrors.keys)
    }

    @Test
    fun `404 daje NotFound`() = runTest {
        server.enqueue(json(404, """{"status":404,"message":"Student 9 not found","fieldErrors":{}}"""))
        expect<ApiException.NotFound> { repository.getById(9) }
    }

    @Test
    fun `409 daje Conflict`() = runTest {
        server.enqueue(json(409, """{"status":409,"message":"Database constraint conflict","fieldErrors":{}}"""))
        expect<ApiException.Conflict> { repository.create(Student(firstName = "A", lastName = "B", email = "a@b.pl")) }
    }

    @Test
    fun `500 bez JSON daje Server`() = runTest {
        server.enqueue(MockResponse().setResponseCode(500).setBody("<html>Internal Server Error</html>"))

        val error = expect<ApiException.Server> { repository.getAll() }

        assertEquals(500, error.code)
        assertTrue(error.fieldErrors.isEmpty())
    }

    @Test
    fun `zerwane polaczenie daje IOException, nie ApiException`() = runTest {
        server.enqueue(MockResponse().setSocketPolicy(SocketPolicy.DISCONNECT_AT_START))
        expect<IOException> { repository.getAll() }
    }

    @Test
    fun `brakujace pola w odpowiedzi nie wysadzaja mapowania`() = runTest {
        server.enqueue(json(200, """[{"id":2}]"""))

        val student = repository.getAll().single()

        assertEquals("", student.firstName)
        assertNull(student.deletedAt)
    }
}

internal suspend inline fun <reified E : Throwable> expect(block: () -> Unit): E {
    try {
        block()
    } catch (e: Throwable) {
        if (e is E) return e
        fail("Oczekiwano ${E::class.simpleName}, jest ${e::class.simpleName}: $e")
    }
    fail("Oczekiwano ${E::class.simpleName}, nie było wyjątku")
    throw AssertionError()
}
