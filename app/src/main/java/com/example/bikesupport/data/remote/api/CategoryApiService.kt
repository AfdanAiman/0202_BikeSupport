package com.example.bikesupport.data.remote.api

import com.example.bikesupport.data.remote.dto.ApiResponse
import com.example.bikesupport.data.remote.dto.CategoryDto
import com.example.bikesupport.data.remote.dto.CategoryRequest
import kotlinx.serialization.json.JsonElement
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface CategoryApiService {

    @GET("categories")
    suspend fun getCategories(
        @Query("search") search: String? = null
    ): Response<ApiResponse<List<CategoryDto>>>

    @GET("categories/{id}")
    suspend fun getCategoryById(
        @Path("id") id: Int
    ): Response<ApiResponse<CategoryDto>>

    @POST("categories")
    suspend fun createCategory(
        @Body request: CategoryRequest
    ): Response<ApiResponse<CategoryDto>>

    @PUT("categories/{id}")
    suspend fun updateCategory(
        @Path("id") id: Int,
        @Body request: CategoryRequest
    ): Response<ApiResponse<CategoryDto>>

    @DELETE("categories/{id}")
    suspend fun deleteCategory(
        @Path("id") id: Int
    ): Response<ApiResponse<JsonElement>>
}