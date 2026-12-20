package com.example.bikesupport.data.remote.api

import com.example.bikesupport.data.remote.dto.ApiResponse
import com.example.bikesupport.data.remote.dto.CreateStockMovementRequest
import com.example.bikesupport.data.remote.dto.StockMovementDto
import com.example.bikesupport.data.remote.dto.UpdateStockMovementRequest
import kotlinx.serialization.json.JsonElement
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface StockApiService {

    @GET("stock-movements")
    suspend fun getStockMovements(
        @Query("search") search: String? = null,
        @Query("type") type: String? = null,
        @Query("product_id") productId: Int? = null
    ): Response<ApiResponse<List<StockMovementDto>>>

    @GET("stock-movements/{id}")
    suspend fun getStockMovementById(
        @Path("id") id: Int
    ): Response<ApiResponse<StockMovementDto>>

    @POST("stock-movements")
    suspend fun createStockMovement(
        @Body request: CreateStockMovementRequest
    ): Response<ApiResponse<StockMovementDto>>

    @PUT("stock-movements/{id}")
    suspend fun updateStockMovement(
        @Path("id") id: Int,
        @Body request: UpdateStockMovementRequest
    ): Response<ApiResponse<StockMovementDto>>

    @DELETE("stock-movements/{id}")
    suspend fun deleteStockMovement(
        @Path("id") id: Int
    ): Response<ApiResponse<JsonElement>>
}