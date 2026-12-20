package com.studenttaskmanager.model.repository

import com.studenttaskmanager.model.entity.SoftDeletable

/**
 * Wspólny kontrakt źródła danych. Kontrolery znają tylko te interfejsy,
 * implementacja (REST albo dane demo) wybierana jest w [Repositories].
 *
 * Usuwanie jest dwustopniowe, jak w backendzie:
 * [softDelete] — miękkie (serwer ustawia deletedAt i ukrywa rekord),
 * [deletePermanently] — trwałe, po potwierdzeniu w dialogu.
 *
 * Błędy: [com.studenttaskmanager.model.remote.ApiException] (HTTP) albo IOException (sieć).
 */
interface CrudRepository<T : SoftDeletable> {
    /** Aktywne rekordy, uporządkowane według id. */
    suspend fun getAll(): List<T>
    suspend fun getById(id: Long): T
    suspend fun create(item: T): T
    suspend fun update(item: T): T
    suspend fun softDelete(id: Long)
    suspend fun deletePermanently(id: Long)
}
