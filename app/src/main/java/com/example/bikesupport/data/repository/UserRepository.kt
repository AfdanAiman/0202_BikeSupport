package com.example.bikesupport.data.repository

import com.example.bikesupport.data.remote.api.UserApiService
import com.example.bikesupport.data.remote.dto.CreateUserRequest
import com.example.bikesupport.data.remote.dto.UpdateUserRequest
import com.example.bikesupport.data.remote.dto.UpdateUserStatusRequest
import com.example.bikesupport.data.remote.dto.UserAccountDto
import com.example.bikesupport.data.remote.dto.UserRole
import com.example.bikesupport.data.remote.dto.UserStatus
import com.example.bikesupport.util.FormatUtils

class UserRepository(
    private val userApiService: UserApiService
) {

    suspend fun getMyProfile(): Result<UserAccountDto> {
        return try {
            val response = userApiService.getMyProfile()
            val body = response.body()
            if (response.isSuccessful && body?.success == true && body.data != null) {
                Result.success(body.data)
            } else {
                val errorMsg = body?.message?.takeIf { it.isNotBlank() }
                    ?: FormatUtils.parseErrorBody(
                        rawErrorBody = response.errorBody()?.string(),
                        fallback = "Gagal memuat profil pengguna."
                    )
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception(FormatUtils.parseErrorMessage(e, "Gagal memuat profil pengguna.")))
        }
    }

    suspend fun getUsers(
        search: String? = null,
        role: String? = null,
        status: String? = null
    ): Result<List<UserAccountDto>> {
        return try {
            val cleanSearch = search?.trim()?.takeIf { it.isNotEmpty() }
            val cleanRole = role?.trim()?.takeIf { it in UserRole.ALL }
            val cleanStatus = status?.trim()?.takeIf { it in UserStatus.ALL }

            val response = userApiService.getUsers(
                search = cleanSearch,
                role = cleanRole,
                status = cleanStatus
            )
            val body = response.body()
            if (response.isSuccessful && body?.success == true && body.data != null) {
                Result.success(body.data)
            } else {
                val errorMsg = body?.message?.takeIf { it.isNotBlank() }
                    ?: FormatUtils.parseErrorBody(
                        rawErrorBody = response.errorBody()?.string(),
                        fallback = "Gagal memuat daftar pengguna."
                    )
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception(FormatUtils.parseErrorMessage(e, "Gagal memuat daftar pengguna.")))
        }
    }

    suspend fun createUser(
        name: String,
        email: String,
        password: String,
        role: String = UserRole.ADMIN,
        status: String = UserStatus.ACTIVE
    ): Result<UserAccountDto> {
        return try {
            val request = CreateUserRequest(
                name = name.trim(),
                email = email.trim().lowercase(),
                password = password,
                role = role.trim(),
                status = status.trim()
            )
            val response = userApiService.createUser(request)
            val body = response.body()
            if (response.isSuccessful && body?.success == true && body.data != null) {
                Result.success(body.data)
            } else {
                val errorMsg = body?.message?.takeIf { it.isNotBlank() }
                    ?: FormatUtils.parseErrorBody(
                        rawErrorBody = response.errorBody()?.string(),
                        fallback = "Gagal menambahkan akun pengguna."
                    )
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception(FormatUtils.parseErrorMessage(e, "Gagal menambahkan akun pengguna.")))
        }
    }

    suspend fun updateUser(
        id: Int,
        name: String,
        email: String,
        role: String,
        status: String,
        password: String = ""
    ): Result<UserAccountDto> {
        return try {
            val request = UpdateUserRequest(
                name = name.trim(),
                email = email.trim().lowercase(),
                role = role.trim(),
                status = status.trim(),
                password = password
            )
            val response = userApiService.updateUser(id, request)
            val body = response.body()
            if (response.isSuccessful && body?.success == true && body.data != null) {
                Result.success(body.data)
            } else {
                val errorMsg = body?.message?.takeIf { it.isNotBlank() }
                    ?: FormatUtils.parseErrorBody(
                        rawErrorBody = response.errorBody()?.string(),
                        fallback = "Gagal memperbarui data pengguna."
                    )
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception(FormatUtils.parseErrorMessage(e, "Gagal memperbarui data pengguna.")))
        }
    }

    suspend fun updateUserStatus(
        id: Int,
        status: String
    ): Result<UserAccountDto> {
        return try {
            val request = UpdateUserStatusRequest(status = status.trim())
            val response = userApiService.updateUserStatus(id, request)
            val body = response.body()
            if (response.isSuccessful && body?.success == true && body.data != null) {
                Result.success(body.data)
            } else {
                val errorMsg = body?.message?.takeIf { it.isNotBlank() }
                    ?: FormatUtils.parseErrorBody(
                        rawErrorBody = response.errorBody()?.string(),
                        fallback = "Gagal mengubah status akun."
                    )
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception(FormatUtils.parseErrorMessage(e, "Gagal mengubah status akun.")))
        }
    }

    suspend fun deleteUser(id: Int): Result<String> {
        return try {
            val response = userApiService.deleteUser(id)
            val body = response.body()
            if (response.isSuccessful && body?.success == true) {
                Result.success(body.message.ifBlank { "Akun pengguna berhasil dihapus." })
            } else {
                val errorMsg = body?.message?.takeIf { it.isNotBlank() }
                    ?: FormatUtils.parseErrorBody(
                        rawErrorBody = response.errorBody()?.string(),
                        fallback = "Gagal menghapus akun pengguna."
                    )
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception(FormatUtils.parseErrorMessage(e, "Gagal menghapus akun pengguna.")))
        }
    }
}