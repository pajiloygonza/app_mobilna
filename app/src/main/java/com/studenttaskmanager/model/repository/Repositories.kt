package com.studenttaskmanager.model.repository

import com.studenttaskmanager.model.repository.memory.InMemoryStudentRepository
import com.studenttaskmanager.model.repository.memory.InMemoryTaskRepository

/**
 * Jedno miejsce wyboru implementacji repozytoriów.
 *
 * Na razie dane demo w pamięci: w backendzie nie ma jeszcze kontrolerów REST
 * ani docs/api-contract.md. Gdy będą, tu trafią implementacje na Retrofit.
 */
object Repositories {
    private val inMemoryTasks by lazy { InMemoryTaskRepository() }

    val tasks: TaskRepository get() = inMemoryTasks
    val students: StudentRepository by lazy { InMemoryStudentRepository(inMemoryTasks) }
}
