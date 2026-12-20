package com.studenttaskmanager.model.repository

import com.studenttaskmanager.BuildConfig
import com.studenttaskmanager.model.remote.RetrofitClient
import com.studenttaskmanager.model.repository.memory.InMemoryStudentRepository
import com.studenttaskmanager.model.repository.memory.InMemoryTaskRepository
import com.studenttaskmanager.model.repository.remote.RemoteStudentRepository
import com.studenttaskmanager.model.repository.remote.RemoteTaskRepository

/**
 * Jedno miejsce wyboru implementacji repozytoriów.
 *
 * Domyślnie backend REST (Retrofit). `useDemoData=true` w gradle.properties
 * przełącza na dane demo w pamięci — do pokazania UI bez uruchomionego serwera.
 */
object Repositories {

    private val inMemoryTasks by lazy { InMemoryTaskRepository() }

    val students: StudentRepository by lazy {
        if (BuildConfig.USE_DEMO_DATA) InMemoryStudentRepository(inMemoryTasks)
        else RemoteStudentRepository(RetrofitClient.studentApi)
    }

    val tasks: TaskRepository by lazy {
        if (BuildConfig.USE_DEMO_DATA) inMemoryTasks
        else RemoteTaskRepository(RetrofitClient.taskApi)
    }
}
