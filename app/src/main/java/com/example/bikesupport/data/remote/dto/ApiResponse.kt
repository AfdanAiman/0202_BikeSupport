package com.example.bikesupport.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * Wrapper standar untuk seluruh respons JSON dari BikeSupport REST API:
 * { "success": true, "message": "...", "data": ... }
 */
data class ApiResponse<T>(
    @SerializedName("success")
    val success: Boolean = false,
    @SerializedName("message")
    val message: String = "",
    @SerializedName("data")
    val data: T? = null
)

/**
 * Model khusus untuk membaca pesan error saat HTTP status >= 400
 */
data class ErrorResponse(
    @SerializedName("success")
    val success: Boolean = false,
    @SerializedName("message")
    val message: String? = null
)