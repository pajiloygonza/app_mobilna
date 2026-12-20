package com.studenttaskmanager.model.repository

import com.studenttaskmanager.model.entity.Task

interface TaskRepository : CrudRepository<Task> {
    suspend fun getByStudent(studentId: Long): List<Task>
}
