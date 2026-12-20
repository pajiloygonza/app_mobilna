package com.studenttaskmanager.model.remote.dto

/** Treść błędu z backendu (ApiError): timestamp, status, message, fieldErrors. */
data class ApiError(
    val timestamp: String?,
    val status: Int?,
    val message: String?,
    val fieldErrors: Map<String, String>?,
)
