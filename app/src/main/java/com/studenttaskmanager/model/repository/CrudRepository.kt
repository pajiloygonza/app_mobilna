package com.studenttaskmanager.model.repository

import com.studenttaskmanager.model.entity.SoftDeletable

/**
 * Wspólny kontrakt źródła danych. Kontrolery znają tylko te interfejsy,
 * więc zamiana danych demo na Retrofit nie dotknie ekranów.
 *
 * Usuwanie jest dwustopniowe, jak w backendzie:
 * [archive] — miękkie (ustawia deletedAt, rekord można przywrócić),
 * [deletePermanently] — trwałe, po potwierdzeniu w dialogu.
 */
interface CrudRepository<T : SoftDeletable> {
    suspend fun getAll(archived: Boolean = false): List<T>
    suspend fun getById(id: Long): T
    suspend fun create(item: T): T
    suspend fun update(item: T): T
    suspend fun archive(id: Long)
    suspend fun restore(id: Long)
    suspend fun deletePermanently(id: Long)
}
