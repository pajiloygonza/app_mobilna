package com.studenttaskmanager.model.entity

/**
 * Студент.
 *
 * ВРЕМЕННЫЙ НАБОР ПОЛЕЙ: docs/api-contract.md в репозитории пока нет.
 * Когда контракт появится, имена и типы полей привести к нему
 * (при расхождении имён — через @SerializedName, не переименовывая UI).
 */
data class Student(
    override val id: Long? = null,
    val firstName: String,
    val lastName: String,
    val email: String,
    val group: String,
) : Identifiable {

    val fullName: String
        get() = "$firstName $lastName".trim()
}
