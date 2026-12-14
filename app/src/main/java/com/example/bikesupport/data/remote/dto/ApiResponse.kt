package com.example.bikesupport.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Wrapper standar untuk seluruh respons JSON dari BikeSupport REST API:
 * { "success": true, "message": "...", "data": ... }
 */
@Serializable
data class ApiResponse<T>(
    @SerialName("success")
    val success: Boolean = false,
    @SerialName("message")
    val message: String = "",
    @SerialName("data")
    val data: T? = null
)

/**
 * Model khusus untuk membaca pesan error saat HTTP status >= 400
 */
@Serializable
data class ErrorResponse(
    @SerialName("success")
    val success: Boolean = false,
    @SerialName("message")
    val message: String? = null
)