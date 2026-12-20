package com.studenttaskmanager.model.repository.remote

import com.studenttaskmanager.model.entity.Task
import com.studenttaskmanager.model.entity.TaskStatus
import com.studenttaskmanager.model.remote.TaskApi
import com.studenttaskmanager.model.remote.apiCall
import com.studenttaskmanager.model.remote.apiCallNoContent
import com.studenttaskmanager.model.remote.dto.toEntity
import com.studenttaskmanager.model.remote.dto.toRequest
import com.studenttaskmanager.model.repository.TaskRepository

/** Zadania z backendu przez Retrofit. */
class RemoteTaskRepository(private val api: TaskApi) : TaskRepository {

    override suspend fun find(studentId: Long?, status: TaskStatus?): List<Task> =
        apiCall { api.list(studentId, status) }.map { it.toEntity() }

    override suspend fun getById(id: Long): Task = apiCall { api.get(id) }.toEntity()

    override suspend fun create(item: Task): Task = apiCall { api.create(item.toRequest()) }.toEntity()

    override suspend fun update(item: Task): Task {
        val id = requireNotNull(item.id) { "Cannot update a task without id" }
        return apiCall { api.update(id, item.toRequest()) }.toEntity()
    }

    override suspend fun softDelete(id: Long) = apiCallNoContent { api.softDelete(id) }

    override suspend fun deletePermanently(id: Long) = apiCallNoContent { api.deletePermanently(id) }
}
