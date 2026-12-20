package com.studenttaskmanager.model.remote

import com.studenttaskmanager.model.remote.dto.StudentRequest
import com.studenttaskmanager.model.remote.dto.StudentResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

/** Endpointy studentów — docs/api-contract.md, StudentController w backendzie. */
interface StudentApi {

    @GET("api/v1/students")
    suspend fun list(): Response<List<StudentResponse>>

    @GET("api/v1/students/{id}")
    suspend fun get(@Path("id") id: Long): Response<StudentResponse>

    @POST("api/v1/students")
    suspend fun create(@Body request: StudentRequest): Response<StudentResponse>

    @PUT("api/v1/students/{id}")
    suspend fun update(@Path("id") id: Long, @Body request: StudentRequest): Response<StudentResponse>

    /** Miękkie usunięcie studenta i jego aktywnych zadań, 204. */
    @DELETE("api/v1/students/{id}")
    suspend fun softDelete(@Path("id") id: Long): Response<Unit>

    /** Trwałe usunięcie studenta i wszystkich jego zadań, 204. */
    @DELETE("api/v1/students/{id}/permanent")
    suspend fun deletePermanently(@Path("id") id: Long): Response<Unit>
}
