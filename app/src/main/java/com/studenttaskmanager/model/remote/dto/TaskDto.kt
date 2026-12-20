package com.studenttaskmanager.model.remote.dto

import com.studenttaskmanager.model.entity.Task
import com.studenttaskmanager.model.entity.TaskStatus

/** Ciało POST/PUT /api/v1/tasks (TaskRequest). Pusty opis wysyłamy jako null — pole jest opcjonalne. */
data class TaskRequest(
    val title: String,
    val description: String?,
    val status: TaskStatus,
    val studentId: Long,
)

/** Odpowiedź serwera (TaskResponse); daty — ISO 8601 UTC jako tekst. */
data class TaskResponse(
    val id: Long?,
    val title: String?,
    val description: String?,
    val status: TaskStatus?,
    val studentId: Long?,
    val createdAt: String?,
    val deletedAt: String?,
)

fun Task.toRequest() = TaskRequest(
    title = title.trim(),
    description = description.trim().ifEmpty { null },
    status = status,
    studentId = studentId,
)

fun TaskResponse.toEntity() = Task(
    id = id,
    title = title.orEmpty(),
    description = description.orEmpty(),
    status = status ?: TaskStatus.TODO,
    studentId = studentId ?: 0,
    createdAt = createdAt,
    deletedAt = deletedAt,
)
