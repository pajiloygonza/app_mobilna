package com.studenttaskmanager.model.remote

import com.studenttaskmanager.model.entity.Task
import com.studenttaskmanager.model.entity.TaskStatus
import com.studenttaskmanager.model.repository.remote.RemoteTaskRepository
import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

/** Żądania zadań: filtry studentId/status, ciało TaskRequest, usuwanie. */
class TaskApiTest {

    private val server = MockWebServer()
    private lateinit var repository: RemoteTaskRepository

    private val taskJson =
        """{"id":4,"title":"Read chapter 1","description":"Prepare notes","status":"IN_PROGRESS","studentId":1,""" +
            """"createdAt":"2026-12-20T10:15:30.123456Z","deletedAt":null}"""

    @Before
    fun setUp() {
        server.start()
        repository = RemoteTaskRepository(RetrofitClient.build(server.url("/")).create(TaskApi::class.java))
    }

    @After
    fun tearDown() = server.shutdown()

    private fun json(code: Int, body: String) =
        MockResponse().setResponseCode(code).setHeader("Content-Type", "application/json").setBody(body)

    @Test
    fun `find bez filtrow nie dodaje parametrow`() = runTest {
        server.enqueue(json(200, "[$taskJson]"))

        val tasks = repository.find()

        assertEquals("/api/v1/tasks", server.takeRequest().path)
        assertEquals(TaskStatus.IN_PROGRESS, tasks.single().status)
        assertEquals("2026-12-20T10:15:30.123456Z", tasks.single().createdAt)
    }

    @Test
    fun `find laczy filtry studentId i status`() = runTest {
        server.enqueue(json(200, "[]"))
        repository.find(studentId = 1, status = TaskStatus.DONE)
        assertEquals("/api/v1/tasks?studentId=1&status=DONE", server.takeRequest().path)
    }

    @Test
    fun `find tylko po statusie`() = runTest {
        server.enqueue(json(200, "[]"))
        repository.find(status = TaskStatus.TODO)
        assertEquals("/api/v1/tasks?status=TODO", server.takeRequest().path)
    }

    @Test
    fun `create wysyla pusty opis jako null`() = runTest {
        server.enqueue(json(201, taskJson))

        repository.create(Task(title = "Esej", description = "  ", status = TaskStatus.TODO, studentId = 2))

        val request = server.takeRequest()
        assertEquals("POST", request.method)
        assertEquals("/api/v1/tasks", request.path)
        assertEquals("""{"title":"Esej","status":"TODO","studentId":2}""", request.body.readUtf8())
    }

    @Test
    fun `update wysyla PUT z pelnym TaskRequest`() = runTest {
        server.enqueue(json(200, taskJson))

        repository.update(Task(4, "Read chapter 1", "Prepare notes", TaskStatus.DONE, 1))

        val request = server.takeRequest()
        assertEquals("PUT", request.method)
        assertEquals("/api/v1/tasks/4", request.path)
        assertEquals(
            """{"title":"Read chapter 1","description":"Prepare notes","status":"DONE","studentId":1}""",
            request.body.readUtf8(),
        )
    }

    @Test
    fun `usuwanie miekkie i trwale`() = runTest {
        server.enqueue(MockResponse().setResponseCode(204))
        server.enqueue(MockResponse().setResponseCode(204))

        repository.softDelete(4)
        repository.deletePermanently(4)

        assertEquals("/api/v1/tasks/4", server.takeRequest().path)
        assertEquals("/api/v1/tasks/4/permanent", server.takeRequest().path)
    }

    @Test
    fun `filtr po usunietym studencie daje 404`() = runTest {
        server.enqueue(json(404, """{"status":404,"message":"Student 9 not found","fieldErrors":{}}"""))
        expect<ApiException.NotFound> { repository.find(studentId = 9) }
    }
}
