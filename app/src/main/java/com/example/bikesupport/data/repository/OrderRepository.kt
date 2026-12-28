package com.example.bikesupport.data.repository

import com.example.bikesupport.data.remote.api.OrderApiService
import com.example.bikesupport.data.remote.dto.CreateOrderItemRequest
import com.example.bikesupport.data.remote.dto.CreateOrderRequest
import com.example.bikesupport.data.remote.dto.OrderDto
import com.example.bikesupport.data.remote.dto.OrderStatus
import com.example.bikesupport.data.remote.dto.UpdateOrderAdminRequest
import com.example.bikesupport.util.FormatUtils
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File

class OrderRepository(
    private val orderApiService: OrderApiService
) {

    suspend fun getOrders(
        search: String? = null,
        status: String? = null
    ): Result<List<OrderDto>> {
        return try {
            val cleanSearch = search?.trim()?.takeIf { it.isNotEmpty() }
            val cleanStatus = status?.trim()?.takeIf { it in OrderStatus.ALL }

            val response = orderApiService.getOrders(
                search = cleanSearch,
                status = cleanStatus
            )
            val body = response.body()
            if (response.isSuccessful && body?.success == true && body.data != null) {
                Result.success(body.data)
            } else {
                val errorMsg = body?.message?.takeIf { it.isNotBlank() }
                    ?: FormatUtils.parseErrorBody(
                        rawErrorBody = response.errorBody()?.string(),
                        fallback = "Gagal memuat daftar pesanan."
                    )
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception(FormatUtils.parseErrorMessage(e, "Gagal memuat daftar pesanan.")))
        }
    }

    suspend fun getMyOrders(
        status: String? = null
    ): Result<List<OrderDto>> {
        return try {
            val cleanStatus = status?.trim()?.takeIf { it in OrderStatus.ALL }

            val response = orderApiService.getMyOrders(status = cleanStatus)
            val body = response.body()
            if (response.isSuccessful && body?.success == true && body.data != null) {
                Result.success(body.data)
            } else {
                val errorMsg = body?.message?.takeIf { it.isNotBlank() }
                    ?: FormatUtils.parseErrorBody(
                        rawErrorBody = response.errorBody()?.string(),
                        fallback = "Gagal memuat riwayat pesanan."
                    )
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception(FormatUtils.parseErrorMessage(e, "Gagal memuat riwayat pesanan.")))
        }
    }

    suspend fun getOrderById(id: Int): Result<OrderDto> {
        return try {
            val response = orderApiService.getOrderById(id)
            val body = response.body()
            if (response.isSuccessful && body?.success == true && body.data != null) {
                Result.success(body.data)
            } else {
                val errorMsg = body?.message?.takeIf { it.isNotBlank() }
                    ?: FormatUtils.parseErrorBody(
                        rawErrorBody = response.errorBody()?.string(),
                        fallback = "Gagal memuat detail pesanan."
                    )
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception(FormatUtils.parseErrorMessage(e, "Gagal memuat detail pesanan.")))
        }
    }

    suspend fun createOrder(
        shippingAddress: String,
        items: List<CreateOrderItemRequest>,
        extraAttributes: Map<String, String>?
    ): Result<OrderDto> {
        return try {
            val request = CreateOrderRequest(
                shippingAddress = shippingAddress.trim(),
                items = items,
                extraAttributes = cleanExtraAttributes(extraAttributes)
            )
            val response = orderApiService.createOrder(request)
            val body = response.body()
            if (response.isSuccessful && body?.success == true && body.data != null) {
                Result.success(body.data)
            } else {
                val errorMsg = body?.message?.takeIf { it.isNotBlank() }
                    ?: FormatUtils.parseErrorBody(
                        rawErrorBody = response.errorBody()?.string(),
                        fallback = "Gagal membuat pesanan."
                    )
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception(FormatUtils.parseErrorMessage(e, "Gagal membuat pesanan.")))
        }
    }

    suspend fun updateOrderByAdmin(
        id: Int,
        status: String,
        extraAttributes: Map<String, String>?
    ): Result<OrderDto> {
        return try {
            val request = UpdateOrderAdminRequest(
                status = status.trim(),
                extraAttributes = cleanExtraAttributes(extraAttributes)
            )
            val response = orderApiService.updateOrderStatus(id, request)
            val body = response.body()
            if (response.isSuccessful && body?.success == true && body.data != null) {
                Result.success(body.data)
            } else {
                val errorMsg = body?.message?.takeIf { it.isNotBlank() }
                    ?: FormatUtils.parseErrorBody(
                        rawErrorBody = response.errorBody()?.string(),
                        fallback = "Gagal memperbarui status pesanan."
                    )
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception(FormatUtils.parseErrorMessage(e, "Gagal memperbarui status pesanan.")))
        }
    }

    suspend fun uploadPaymentProof(
        id: Int,
        imageFile: File
    ): Result<OrderDto> {
        return try {
            if (!imageFile.exists()) {
                return Result.failure(Exception("Berkas bukti transfer tidak ditemukan."))
            }
            if (imageFile.length() > MAX_IMAGE_SIZE_BYTES) {
                return Result.failure(Exception("Ukuran foto bukti transfer maksimal 5 MB."))
            }

            val mediaType = when (imageFile.extension.lowercase()) {
                "png" -> "image/png"
                else -> "image/jpeg"
            }.toMediaType()

            val requestBody = imageFile.asRequestBody(mediaType)
            val part = MultipartBody.Part.createFormData(
                name = "payment_proof",
                filename = imageFile.name,
                body = requestBody
            )

            val response = orderApiService.uploadPaymentProof(id, part)
            val body = response.body()
            if (response.isSuccessful && body?.success == true && body.data != null) {
                Result.success(body.data)
            } else {
                val errorMsg = body?.message?.takeIf { it.isNotBlank() }
                    ?: FormatUtils.parseErrorBody(
                        rawErrorBody = response.errorBody()?.string(),
                        fallback = "Gagal mengunggah bukti transfer."
                    )
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception(FormatUtils.parseErrorMessage(e, "Gagal mengunggah bukti transfer.")))
        }
    }

    suspend fun cancelOrder(id: Int): Result<OrderDto> {
        return try {
            val response = orderApiService.cancelOrder(id)
            val body = response.body()
            if (response.isSuccessful && body?.success == true && body.data != null) {
                Result.success(body.data)
            } else {
                val errorMsg = body?.message?.takeIf { it.isNotBlank() }
                    ?: FormatUtils.parseErrorBody(
                        rawErrorBody = response.errorBody()?.string(),
                        fallback = "Gagal membatalkan pesanan."
                    )
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception(FormatUtils.parseErrorMessage(e, "Gagal membatalkan pesanan.")))
        }
    }

    suspend fun deleteOrder(id: Int): Result<String> {
        return try {
            val response = orderApiService.deleteOrder(id)
            val body = response.body()
            if (response.isSuccessful && body?.success == true) {
                Result.success(body.message.ifBlank { "Pesanan berhasil dihapus." })
            } else {
                val errorMsg = body?.message?.takeIf { it.isNotBlank() }
                    ?: FormatUtils.parseErrorBody(
                        rawErrorBody = response.errorBody()?.string(),
                        fallback = "Gagal menghapus pesanan."
                    )
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception(FormatUtils.parseErrorMessage(e, "Gagal menghapus pesanan.")))
        }
    }

    private fun cleanExtraAttributes(raw: Map<String, String>?): Map<String, String>? {
        if (raw.isNullOrEmpty()) return null
        val cleaned = linkedMapOf<String, String>()
        for ((k, v) in raw) {
            val key = k.trim()
            val value = v.trim()
            if (key.isNotEmpty() && value.isNotEmpty()) {
                cleaned[key] = value
            }
        }
        return cleaned.takeIf { it.isNotEmpty() }
    }

    companion object {
        private const val MAX_IMAGE_SIZE_BYTES = 5L * 1024L * 1024L
    }
}