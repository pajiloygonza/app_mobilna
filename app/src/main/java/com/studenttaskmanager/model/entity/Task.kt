package com.studenttaskmanager.model.entity

/**
 * Задание, выданное студенту.
 *
 * ВРЕМЕННЫЙ НАБОР ПОЛЕЙ: сверить с docs/api-contract.md, когда он появится.
 * [dueDate] — дата в формате ISO-8601 `yyyy-MM-dd`.
 */
data class Task(
    override val id: Long? = null,
    val title: String,
    val description: String,
    val dueDate: String?,
    val status: TaskStatus,
    val studentId: Long?,
) : Identifiable
