package com.studenttaskmanager.model.repository

import com.studenttaskmanager.model.entity.Identifiable

/**
 * Общий контракт источника данных. Контроллеры зависят только от интерфейсов
 * репозиториев, поэтому подмена демо-данных на Retrofit не затронет экраны.
 */
interface CrudRepository<T : Identifiable> {
    suspend fun getAll(): List<T>
    suspend fun getById(id: Long): T
    suspend fun create(item: T): T
    suspend fun update(item: T): T
    suspend fun delete(id: Long)
}
