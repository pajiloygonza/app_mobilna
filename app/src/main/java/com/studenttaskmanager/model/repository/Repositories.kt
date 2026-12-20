package com.studenttaskmanager.model.repository

import com.studenttaskmanager.model.repository.memory.InMemoryStudentRepository
import com.studenttaskmanager.model.repository.memory.InMemoryTaskRepository

/**
 * Единая точка, где выбирается реализация репозиториев.
 *
 * Сейчас — демо-данные в памяти: контракта API (docs/api-contract.md) ещё нет,
 * а endpoint'ы придумывать нельзя. Когда контракт появится, здесь подставляются
 * RemoteStudentRepository / RemoteTaskRepository поверх [com.studenttaskmanager.model.remote.ApiClient];
 * контроллеры менять не придётся.
 */
object Repositories {
    val students: StudentRepository by lazy { InMemoryStudentRepository() }
    val tasks: TaskRepository by lazy { InMemoryTaskRepository() }
}
