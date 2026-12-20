package com.example.bikesupport.data.repository

import com.example.bikesupport.data.remote.api.StockApiService
import com.example.bikesupport.data.remote.dto.CreateStockMovementRequest
import com.example.bikesupport.data.remote.dto.StockMovementDto
import com.example.bikesupport.data.remote.dto.UpdateStockMovementRequest
import com.example.bikesupport.util.FormatUtils

class StockRepository(
    private val stockApiService: StockApiService
) {

    suspend fun getStockMovements(
        search: String? = null,
        type: String? = null,
        productId: Int? = null
    ): Result<List<StockMovementDto>> {
        return try {
            val cleanSearch = search?.trim()?.takeIf { it.isNotEmpty() }
            val cleanType = type?.trim()?.uppercase()?.takeIf { it == "MASUK" || it == "KELUAR" }

            val response = stockApiService.getStockMovements(
                search = cleanSearch,
                type = cleanType,
                productId = productId
            )
            val body = response.body()
            if (response.isSuccessful && body?.success == true && body.data != null) {
                Result.success(body.data)
            } else {
                val errorMsg = body?.message?.takeIf { it.isNotBlank() }
                    ?: FormatUtils.parseErrorBody(
                        rawErrorBody = response.errorBody()?.string(),
                        fallback = "Gagal memuat riwayat mutasi stok."
                    )
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception(FormatUtils.parseErrorMessage(e, "Gagal memuat riwayat mutasi stok.")))
        }
    }

    suspend fun createStockMovement(
        productId: Int,
        type: String,
        quantity: Int,
        notes: String?,
        extraAttributes: Map<String, String>?
    ): Result<StockMovementDto> {
        return try {
            val request = CreateStockMovementRequest(
                productId = productId,
                type = type.trim().uppercase(),
                quantity = quantity,
                notes = notes?.trim()?.takeIf { it.isNotEmpty() },
                extraAttributes = cleanExtraAttributes(extraAttributes)
            )
            val response = stockApiService.createStockMovement(request)
            val body = response.body()
            if (response.isSuccessful && body?.success == true && body.data != null) {
                Result.success(body.data)
            } else {
                val errorMsg = body?.message?.takeIf { it.isNotBlank() }
                    ?: FormatUtils.parseErrorBody(
                        rawErrorBody = response.errorBody()?.string(),
                        fallback = "Gagal mencatat mutasi stok."
                    )
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception(FormatUtils.parseErrorMessage(e, "Gagal mencatat mutasi stok.")))
        }
    }

    suspend fun updateStockMovement(
        id: Int,
        type: String,
        quantity: Int,
        notes: String?,
        extraAttributes: Map<String, String>?
    ): Result<StockMovementDto> {
        return try {
            val request = UpdateStockMovementRequest(
                type = type.trim().uppercase(),
                quantity = quantity,
                notes = notes?.trim()?.takeIf { it.isNotEmpty() },
                extraAttributes = cleanExtraAttributes(extraAttributes)
            )
            val response = stockApiService.updateStockMovement(id, request)
            val body = response.body()
            if (response.isSuccessful && body?.success == true && body.data != null) {
                Result.success(body.data)
            } else {
                val errorMsg = body?.message?.takeIf { it.isNotBlank() }
                    ?: FormatUtils.parseErrorBody(
                        rawErrorBody = response.errorBody()?.string(),
                        fallback = "Gagal memperbarui mutasi stok."
                    )
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception(FormatUtils.parseErrorMessage(e, "Gagal memperbarui mutasi stok.")))
        }
    }

    suspend fun deleteStockMovement(id: Int): Result<String> {
        return try {
            val response = stockApiService.deleteStockMovement(id)
            val body = response.body()
            if (response.isSuccessful && body?.success == true) {
                Result.success(body.message.ifBlank { "Riwayat mutasi stok berhasil dihapus." })
            } else {
                val errorMsg = body?.message?.takeIf { it.isNotBlank() }
                    ?: FormatUtils.parseErrorBody(
                        rawErrorBody = response.errorBody()?.string(),
                        fallback = "Gagal menghapus riwayat mutasi stok."
                    )
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception(FormatUtils.parseErrorMessage(e, "Gagal menghapus riwayat mutasi stok.")))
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
}