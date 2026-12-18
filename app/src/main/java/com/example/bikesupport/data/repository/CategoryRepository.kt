package com.example.bikesupport.data.repository

import com.example.bikesupport.data.remote.api.CategoryApiService
import com.example.bikesupport.data.remote.dto.CategoryDto
import com.example.bikesupport.data.remote.dto.CategoryRequest
import com.example.bikesupport.util.FormatUtils

class CategoryRepository(
    private val categoryApiService: CategoryApiService
) {

    suspend fun getCategories(search: String? = null): Result<List<CategoryDto>> {
        return try {
            val query = search?.trim()?.takeIf { it.isNotEmpty() }
            val response = categoryApiService.getCategories(query)
            val body = response.body()
            if (response.isSuccessful && body?.success == true) {
                Result.success(body.data ?: emptyList())
            } else {
                val errorMsg = body?.message?.takeIf { it.isNotBlank() }
                    ?: FormatUtils.parseErrorBody(
                        rawErrorBody = response.errorBody()?.string(),
                        fallback = "Gagal memuat daftar kategori."
                    )
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception(FormatUtils.parseErrorMessage(e, "Gagal memuat daftar kategori.")))
        }
    }

    suspend fun createCategory(
        name: String,
        description: String?,
        extraAttributes: Map<String, String>?
    ): Result<CategoryDto> {
        return try {
            val cleanedAttrs = extraAttributes
                ?.entries
                ?.mapNotNull { (k, v) ->
                    val key = k.trim()
                    if (key.isEmpty()) null else key to v.trim()
                }
                ?.toMap()
                ?.takeIf { it.isNotEmpty() }

            val response = categoryApiService.createCategory(
                CategoryRequest(
                    name = name.trim(),
                    description = description?.trim()?.takeIf { it.isNotEmpty() },
                    extraAttributes = cleanedAttrs
                )
            )
            val body = response.body()
            if (response.isSuccessful && body?.success == true && body.data != null) {
                Result.success(body.data)
            } else {
                val errorMsg = body?.message?.takeIf { it.isNotBlank() }
                    ?: FormatUtils.parseErrorBody(
                        rawErrorBody = response.errorBody()?.string(),
                        fallback = "Gagal menambahkan kategori."
                    )
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception(FormatUtils.parseErrorMessage(e, "Gagal menambahkan kategori.")))
        }
    }

    suspend fun updateCategory(
        id: Int,
        name: String,
        description: String?,
        extraAttributes: Map<String, String>?
    ): Result<CategoryDto> {
        return try {
            val cleanedAttrs = extraAttributes
                ?.entries
                ?.mapNotNull { (k, v) ->
                    val key = k.trim()
                    if (key.isEmpty()) null else key to v.trim()
                }
                ?.toMap()
                ?.takeIf { it.isNotEmpty() }

            val response = categoryApiService.updateCategory(
                id = id,
                request = CategoryRequest(
                    name = name.trim(),
                    description = description?.trim()?.takeIf { it.isNotEmpty() },
                    extraAttributes = cleanedAttrs
                )
            )
            val body = response.body()
            if (response.isSuccessful && body?.success == true && body.data != null) {
                Result.success(body.data)
            } else {
                val errorMsg = body?.message?.takeIf { it.isNotBlank() }
                    ?: FormatUtils.parseErrorBody(
                        rawErrorBody = response.errorBody()?.string(),
                        fallback = "Gagal memperbarui kategori."
                    )
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception(FormatUtils.parseErrorMessage(e, "Gagal memperbarui kategori.")))
        }
    }

    suspend fun deleteCategory(id: Int): Result<String> {
        return try {
            val response = categoryApiService.deleteCategory(id)
            val body = response.body()
            if (response.isSuccessful && body?.success == true) {
                val successMsg = body.message.ifBlank { "Kategori berhasil dihapus." }
                Result.success(successMsg)
            } else {
                val errorMsg = body?.message?.takeIf { it.isNotBlank() }
                    ?: FormatUtils.parseErrorBody(
                        rawErrorBody = response.errorBody()?.string(),
                        fallback = "Kategori tidak dapat dihapus. Pastikan tidak ada produk aktif di dalamnya."
                    )
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception(FormatUtils.parseErrorMessage(e, "Gagal menghapus kategori.")))
        }
    }
}