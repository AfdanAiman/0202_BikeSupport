package com.example.bikesupport.data.repository

import com.example.bikesupport.data.remote.api.ProductApiService
import com.example.bikesupport.data.remote.dto.ProductAttributeRequest
import com.example.bikesupport.data.remote.dto.ProductDto
import com.example.bikesupport.util.FileStorageHelper
import com.example.bikesupport.util.FormatUtils
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import java.math.BigDecimal

class ProductRepository(
    private val productApiService: ProductApiService
) {
    private val plainTextType = "text/plain".toMediaType()
    private val jsonSerializer = Json { encodeDefaults = true }
    private val maxImageSizeBytes = 5L * 1024L * 1024L

    suspend fun getProducts(
        search: String? = null,
        categoryId: Int? = null
    ): Result<List<ProductDto>> {
        return try {
            val cleanSearch = search?.trim()?.takeIf { it.isNotEmpty() }
            val response = productApiService.getProducts(
                search = cleanSearch,
                categoryId = categoryId
            )
            val body = response.body()
            if (response.isSuccessful && body?.success == true && body.data != null) {
                Result.success(body.data)
            } else {
                val errorMsg = body?.message?.takeIf { it.isNotBlank() }
                    ?: FormatUtils.parseErrorBody(
                        rawErrorBody = response.errorBody()?.string(),
                        fallback = "Gagal memuat daftar produk."
                    )
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception(FormatUtils.parseErrorMessage(e, "Gagal memuat daftar produk.")))
        }
    }

    suspend fun getProductById(id: Int): Result<ProductDto> {
        return try {
            val response = productApiService.getProductById(id)
            val body = response.body()
            if (response.isSuccessful && body?.success == true && body.data != null) {
                Result.success(body.data)
            } else {
                val errorMsg = body?.message?.takeIf { it.isNotBlank() }
                    ?: FormatUtils.parseErrorBody(
                        rawErrorBody = response.errorBody()?.string(),
                        fallback = "Gagal memuat detail produk."
                    )
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception(FormatUtils.parseErrorMessage(e, "Gagal memuat detail produk.")))
        }
    }

    suspend fun createProduct(
        name: String,
        description: String?,
        categoryId: Int,
        price: Double,
        stock: Int,
        minStock: Int,
        attributes: List<ProductAttributeRequest>,
        imageFile: File?
    ): Result<ProductDto> {
        return try {
            if (imageFile != null && imageFile.length() > maxImageSizeBytes) {
                return Result.failure(Exception("Ukuran gambar maksimal 5 MB."))
            }

            val cleanedAttrs = cleanAttributes(attributes)
            val attrsJson = jsonSerializer.encodeToString(cleanedAttrs)

            val response = productApiService.createProduct(
                name = name.trim().toRequestBody(plainTextType),
                description = description?.trim().orEmpty().toRequestBody(plainTextType),
                categoryId = categoryId.toString().toRequestBody(plainTextType),
                price = formatPriceForRequest(price).toRequestBody(plainTextType),
                stock = stock.toString().toRequestBody(plainTextType),
                minStock = minStock.toString().toRequestBody(plainTextType),
                attributes = attrsJson.toRequestBody(plainTextType),
                image = buildImagePart(imageFile)
            )
            val body = response.body()
            if (response.isSuccessful && body?.success == true && body.data != null) {
                Result.success(body.data)
            } else {
                val errorMsg = body?.message?.takeIf { it.isNotBlank() }
                    ?: FormatUtils.parseErrorBody(
                        rawErrorBody = response.errorBody()?.string(),
                        fallback = "Gagal menambahkan produk."
                    )
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception(FormatUtils.parseErrorMessage(e, "Gagal menambahkan produk.")))
        }
    }

    suspend fun updateProduct(
        id: Int,
        name: String,
        description: String?,
        categoryId: Int,
        price: Double,
        stock: Int,
        minStock: Int,
        attributes: List<ProductAttributeRequest>,
        imageFile: File?
    ): Result<ProductDto> {
        return try {
            if (imageFile != null && imageFile.length() > maxImageSizeBytes) {
                return Result.failure(Exception("Ukuran gambar maksimal 5 MB."))
            }

            val cleanedAttrs = cleanAttributes(attributes)
            val attrsJson = jsonSerializer.encodeToString(cleanedAttrs)

            val response = productApiService.updateProduct(
                id = id,
                name = name.trim().toRequestBody(plainTextType),
                description = description?.trim().orEmpty().toRequestBody(plainTextType),
                categoryId = categoryId.toString().toRequestBody(plainTextType),
                price = formatPriceForRequest(price).toRequestBody(plainTextType),
                stock = stock.toString().toRequestBody(plainTextType),
                minStock = minStock.toString().toRequestBody(plainTextType),
                attributes = attrsJson.toRequestBody(plainTextType),
                image = buildImagePart(imageFile)
            )
            val body = response.body()
            if (response.isSuccessful && body?.success == true && body.data != null) {
                Result.success(body.data)
            } else {
                val errorMsg = body?.message?.takeIf { it.isNotBlank() }
                    ?: FormatUtils.parseErrorBody(
                        rawErrorBody = response.errorBody()?.string(),
                        fallback = "Gagal memperbarui produk."
                    )
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception(FormatUtils.parseErrorMessage(e, "Gagal memperbarui produk.")))
        }
    }

    suspend fun updateMinStock(id: Int, minStock: Int): Result<ProductDto> {
        return try {
            val response = productApiService.updateProduct(
                id = id,
                minStock = minStock.toString().toRequestBody(plainTextType)
            )
            val body = response.body()
            if (response.isSuccessful && body?.success == true && body.data != null) {
                Result.success(body.data)
            } else {
                val errorMsg = body?.message?.takeIf { it.isNotBlank() }
                    ?: FormatUtils.parseErrorBody(
                        rawErrorBody = response.errorBody()?.string(),
                        fallback = "Gagal memperbarui batas minimum stok."
                    )
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception(FormatUtils.parseErrorMessage(e, "Gagal memperbarui batas minimum stok.")))
        }
    }

    suspend fun deleteProduct(id: Int): Result<String> {
        return try {
            val response = productApiService.deleteProduct(id)
            val body = response.body()
            if (response.isSuccessful && body?.success == true) {
                Result.success(body.message.ifBlank { "Produk berhasil dihapus." })
            } else {
                val errorMsg = body?.message?.takeIf { it.isNotBlank() }
                    ?: FormatUtils.parseErrorBody(
                        rawErrorBody = response.errorBody()?.string(),
                        fallback = "Gagal menghapus produk."
                    )
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception(FormatUtils.parseErrorMessage(e, "Gagal menghapus produk.")))
        }
    }

    private fun cleanAttributes(
        attributes: List<ProductAttributeRequest>
    ): List<ProductAttributeRequest> {
        return attributes.mapNotNull { item ->
            val key = item.attributeKey.trim()
            val value = item.attributeValue.trim()
            if (key.isEmpty() || value.isEmpty()) null
            else ProductAttributeRequest(attributeKey = key, attributeValue = value)
        }
    }

    private fun formatPriceForRequest(price: Double): String {
        return BigDecimal.valueOf(price).stripTrailingZeros().toPlainString()
    }

    private fun buildImagePart(imageFile: File?): MultipartBody.Part? {
        if (imageFile == null) return null
        val mimeType = FileStorageHelper.getMimeType(imageFile)
        val requestBody: RequestBody = imageFile.asRequestBody(mimeType.toMediaType())
        return MultipartBody.Part.createFormData("image", imageFile.name, requestBody)
    }
}