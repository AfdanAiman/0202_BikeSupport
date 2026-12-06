package com.example.bikesupport.data.remote.api

import com.example.bikesupport.data.remote.dto.ApiResponse

import com.example.bikesupport.data.remote.dto.RegisterRequest
import com.example.bikesupport.data.remote.dto.UserDto
import retrofit2.Response
import retrofit2.http.Body

import retrofit2.http.POST


interface AuthApiService{
    @POST("auth/register")
    suspend fun register(
        @Body request: RegisterRequest
    ): Response<ApiResponse<UserDto>>
}