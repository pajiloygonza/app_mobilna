package com.studenttaskmanager.model.entity

/**
 * Student. Pola jak w encji backendu (backend/.../entity/Student.java).
 * Ostateczny kształt DTO — z docs/api-contract.md, gdy powstanie.
 */
data class Student(
    override val id: Long? = null,
    val firstName: String,
    val lastName: String,
    val email: String,
    override val deletedAt: String? = null,
) : SoftDeletable {

    val fullName: String
        get() = "$firstName $lastName".trim()

    /** Inicjały do awatara: „Anna Kowalska” → „AK”. */
    val initials: String
        get() = listOf(firstName, lastName)
            .mapNotNull { it.trim().firstOrNull()?.uppercaseChar() }
            .joinToString("")
}
