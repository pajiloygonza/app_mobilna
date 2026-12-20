package com.studenttaskmanager.model.remote.dto

import com.studenttaskmanager.model.entity.Student

/** Ciało POST/PUT /api/v1/students (StudentRequest w backendzie). */
data class StudentRequest(
    val firstName: String,
    val lastName: String,
    val email: String,
)

/**
 * Odpowiedź serwera (StudentResponse). Pola nullowalne: Gson nie zna
 * nullowalności Kotlina, więc brak pola w JSON nie może wysadzić aplikacji.
 */
data class StudentResponse(
    val id: Long?,
    val firstName: String?,
    val lastName: String?,
    val email: String?,
    val deletedAt: String?,
)

fun Student.toRequest() = StudentRequest(
    firstName = firstName.trim(),
    lastName = lastName.trim(),
    email = email.trim(),
)

fun StudentResponse.toEntity() = Student(
    id = id,
    firstName = firstName.orEmpty(),
    lastName = lastName.orEmpty(),
    email = email.orEmpty(),
    deletedAt = deletedAt,
)
