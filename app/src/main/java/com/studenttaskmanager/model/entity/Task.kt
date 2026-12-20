package com.studenttaskmanager.model.entity

/**
 * Zadanie studenta. Pola jak w encji backendu (backend/.../entity/Task.java):
 * zadanie zawsze należy do studenta, [createdAt] nadaje serwer (ISO-8601, Instant).
 */
data class Task(
    override val id: Long? = null,
    val title: String,
    val description: String,
    val status: TaskStatus,
    val studentId: Long,
    val createdAt: String? = null,
    override val deletedAt: String? = null,
) : SoftDeletable {

    /** Limity z projektu UI (mieszczą się w kolumnach backendu: 200 i 4000). */
    companion object {
        const val TITLE_MAX_LENGTH = 80
        const val DESCRIPTION_MAX_LENGTH = 500
    }
}
