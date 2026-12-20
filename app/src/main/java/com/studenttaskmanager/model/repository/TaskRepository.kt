package com.studenttaskmanager.model.repository

import com.studenttaskmanager.model.entity.Task
import com.studenttaskmanager.model.entity.TaskStatus

interface TaskRepository : CrudRepository<Task> {
    /** Filtrowanie po stronie serwera: GET /api/v1/tasks?studentId=&status=. Null — bez filtra. */
    suspend fun find(studentId: Long? = null, status: TaskStatus? = null): List<Task>

    override suspend fun getAll(): List<Task> = find()
}
