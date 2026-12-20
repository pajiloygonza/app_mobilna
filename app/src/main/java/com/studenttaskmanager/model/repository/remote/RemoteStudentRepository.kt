package com.studenttaskmanager.model.repository.remote

import com.studenttaskmanager.model.entity.Student
import com.studenttaskmanager.model.remote.StudentApi
import com.studenttaskmanager.model.remote.apiCall
import com.studenttaskmanager.model.remote.apiCallNoContent
import com.studenttaskmanager.model.remote.dto.toEntity
import com.studenttaskmanager.model.remote.dto.toRequest
import com.studenttaskmanager.model.repository.StudentRepository

/** Studenci z backendu przez Retrofit. Korutyny: Retrofit sam przenosi żądania z wątku głównego. */
class RemoteStudentRepository(private val api: StudentApi) : StudentRepository {

    override suspend fun getAll(): List<Student> = apiCall { api.list() }.map { it.toEntity() }

    override suspend fun getById(id: Long): Student = apiCall { api.get(id) }.toEntity()

    override suspend fun create(item: Student): Student = apiCall { api.create(item.toRequest()) }.toEntity()

    override suspend fun update(item: Student): Student {
        val id = requireNotNull(item.id) { "Cannot update a student without id" }
        return apiCall { api.update(id, item.toRequest()) }.toEntity()
    }

    override suspend fun softDelete(id: Long) = apiCallNoContent { api.softDelete(id) }

    override suspend fun deletePermanently(id: Long) = apiCallNoContent { api.deletePermanently(id) }
}
