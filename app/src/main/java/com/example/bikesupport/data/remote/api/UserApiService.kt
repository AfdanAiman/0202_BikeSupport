package com.example.bikesupport.data.remote.api

import com.example.bikesupport.data.remote.dto.ApiResponse
import com.example.bikesupport.data.remote.dto.CreateUserRequest
import com.example.bikesupport.data.remote.dto.UpdateUserRequest
import com.example.bikesupport.data.remote.dto.UpdateUserStatusRequest
import com.example.bikesupport.data.remote.dto.UserAccountDto
import kotlinx.serialization.json.JsonElement
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface UserApiService {

    @GET("users/me")
    suspend fun getMyProfile(): Response<ApiResponse<UserAccountDto>>

    @GET("users")
    suspend fun getUsers(
        @Query("search") search: String? = null,
        @Query("role") role: String? = null,
        @Query("status") status: String? = null
    ): Response<ApiResponse<List<UserAccountDto>>>

    @GET("users/{id}")
    suspend fun getUserById(
        @Path("id") id: Int
    ): Response<ApiResponse<UserAccountDto>>

    @POST("users")
    suspend fun createUser(
        @Body request: CreateUserRequest
    ): Response<ApiResponse<UserAccountDto>>

    @PUT("users/{id}")
    suspend fun updateUser(
        @Path("id") id: Int,
        @Body request: UpdateUserRequest
    ): Response<ApiResponse<UserAccountDto>>

    @PUT("users/{id}")
    suspend fun updateUserStatus(
        @Path("id") id: Int,
        @Body request: UpdateUserStatusRequest
    ): Response<ApiResponse<UserAccountDto>>

    @DELETE("users/{id}")
    suspend fun deleteUser(
        @Path("id") id: Int
    ): Response<ApiResponse<JsonElement>>
}