package com.studenttaskmanager.model.entity

/**
 * Wspólna cecha encji przechowywanych i przesyłanych przez API.
 * `id == null` — encja jeszcze nie zapisana (formularz dodawania).
 */
interface Identifiable {
    val id: Long?
}

/**
 * Encja z miękkim usuwaniem (jak SoftDeletableEntity w backendzie):
 * [deletedAt] != null oznacza, że rekord jest w archiwum.
 */
interface SoftDeletable : Identifiable {
    /** Moment archiwizacji, ISO-8601 (Instant). */
    val deletedAt: String?

    val isArchived: Boolean
        get() = deletedAt != null
}
