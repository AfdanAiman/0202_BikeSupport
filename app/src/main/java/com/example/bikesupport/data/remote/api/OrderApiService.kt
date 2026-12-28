package com.example.bikesupport.data.remote.api

import com.example.bikesupport.data.remote.dto.ApiResponse
import com.example.bikesupport.data.remote.dto.CreateOrderRequest
import com.example.bikesupport.data.remote.dto.OrderDto
import com.example.bikesupport.data.remote.dto.UpdateOrderAdminRequest
import kotlinx.serialization.json.JsonElement
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

interface OrderApiService {

    @GET("orders")
    suspend fun getOrders(
        @Query("search") search: String? = null,
        @Query("status") status: String? = null
    ): Response<ApiResponse<List<OrderDto>>>

    @GET("orders/my")
    suspend fun getMyOrders(
        @Query("status") status: String? = null
    ): Response<ApiResponse<List<OrderDto>>>

    @GET("orders/{id}")
    suspend fun getOrderById(
        @Path("id") id: Int
    ): Response<ApiResponse<OrderDto>>

    @POST("orders")
    suspend fun createOrder(
        @Body request: CreateOrderRequest
    ): Response<ApiResponse<OrderDto>>

    @PUT("orders/{id}/status")
    suspend fun updateOrderStatus(
        @Path("id") id: Int,
        @Body request: UpdateOrderAdminRequest
    ): Response<ApiResponse<OrderDto>>

    @Multipart
    @POST("orders/{id}/payment-proof")
    suspend fun uploadPaymentProof(
        @Path("id") id: Int,
        @Part paymentProof: MultipartBody.Part
    ): Response<ApiResponse<OrderDto>>

    @PUT("orders/{id}/cancel")
    suspend fun cancelOrder(
        @Path("id") id: Int
    ): Response<ApiResponse<OrderDto>>

    @DELETE("orders/{id}")
    suspend fun deleteOrder(
        @Path("id") id: Int
    ): Response<ApiResponse<JsonElement>>
}