package com.studenttaskmanager.model.remote

import com.studenttaskmanager.model.entity.TaskStatus
import com.studenttaskmanager.model.remote.dto.TaskRequest
import com.studenttaskmanager.model.remote.dto.TaskResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

/** Endpointy zadań — docs/api-contract.md, TaskController w backendzie. */
interface TaskApi {

    /** Filtry są opcjonalne i łączą się; null — parametr nie trafia do adresu. */
    @GET("api/v1/tasks")
    suspend fun list(
        @Query("studentId") studentId: Long? = null,
        @Query("status") status: TaskStatus? = null,
    ): Response<List<TaskResponse>>

    @GET("api/v1/tasks/{id}")
    suspend fun get(@Path("id") id: Long): Response<TaskResponse>

    @POST("api/v1/tasks")
    suspend fun create(@Body request: TaskRequest): Response<TaskResponse>

    @PUT("api/v1/tasks/{id}")
    suspend fun update(@Path("id") id: Long, @Body request: TaskRequest): Response<TaskResponse>

    @DELETE("api/v1/tasks/{id}")
    suspend fun softDelete(@Path("id") id: Long): Response<Unit>

    @DELETE("api/v1/tasks/{id}/permanent")
    suspend fun deletePermanently(@Path("id") id: Long): Response<Unit>
}
