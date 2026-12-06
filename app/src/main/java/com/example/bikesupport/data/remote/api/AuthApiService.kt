package com.example.bikesupport.data.remote.api

import com.example.bikesupport.data.remote.dto.ApiResponse
import com.example.bikesupport.data.remote.dto.AuthData
import com.example.bikesupport.data.remote.dto.LoginRequest
import com.example.bikesupport.data.remote.dto.RefreshData
import com.example.bikesupport.data.remote.dto.RefreshTokenRequest
import com.example.bikesupport.data.remote.dto.RegisterRequest
import com.example.bikesupport.data.remote.dto.UserDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST


interface AuthApiService{
    @POST("auth/register")
    suspend fun register(
        @Body request: RegisterRequest
    ): Response<ApiResponse<UserDto>>

    @POST("auth/login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<ApiResponse<AuthData>>

    @POST("auth/refresh")
    suspend fun refreshToken(
        @Body request: RefreshTokenRequest
    ): Response<ApiResponse<RefreshData>>

    @GET("users/me")
    suspend fun getMyProfile(): Response<ApiResponse<UserDto>>
}