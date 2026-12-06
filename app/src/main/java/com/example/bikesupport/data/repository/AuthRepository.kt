package com.example.bikesupport.data.repository

import com.example.bikesupport.data.local.TokenManager
import com.example.bikesupport.data.local.UserSession
import com.example.bikesupport.data.remote.api.AuthApiService
import com.example.bikesupport.data.remote.dto.LoginRequest
import com.example.bikesupport.data.remote.dto.RegisterRequest
import com.example.bikesupport.data.remote.dto.UserDto
import com.example.bikesupport.util.Constants
import com.example.bikesupport.util.FormatUtils
import kotlinx.coroutines.flow.Flow

class AuthRepository(
    private val authApiService: AuthApiService,
    private val tokenManager: TokenManager
) {
    val sessionFlow: Flow<UserSession> = tokenManager.sessionFlow

    suspend fun login(email: String, password: String): Result<UserDto> {
        return try {
            val response = authApiService.login(
                LoginRequest(
                    email = email.trim(),
                    password = password
                )
            )
            val body = response.body()
            if (response.isSuccessful && body?.success == true && body.data?.user != null) {
                val authData = body.data
                val user = authData.user
                if (user.status != Constants.USER_STATUS_ACTIVE) {
                    return Result.failure(Exception("Akun Anda sedang dinonaktifkan oleh Admin."))
                }
                tokenManager.saveSession(
                    accessToken = authData.accessToken,
                    refreshToken = authData.refreshToken,
                    user = user
                )
                Result.success(user)
            } else {
                val errorMsg = if (body?.message?.isNotBlank() == true) {
                    body.message
                } else {
                    FormatUtils.parseErrorBody(
                        rawErrorBody = response.errorBody()?.string(),
                        fallback = "Email atau kata sandi salah."
                    )
                }
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception(FormatUtils.parseErrorMessage(e, "Gagal melakukan login.")))
        }
    }

    suspend fun register(name: String, email: String, password: String): Result<String> {
        return try {
            val response = authApiService.register(
                RegisterRequest(
                    name = name.trim(),
                    email = email.trim(),
                    password = password
                )
            )
            val body = response.body()
            if (response.isSuccessful && body?.success == true) {
                val successMsg = body.message.ifBlank {
                    "Registrasi berhasil. Silakan masuk menggunakan akun Anda."
                }
                Result.success(successMsg)
            } else {
                val errorMsg = if (body?.message?.isNotBlank() == true) {
                    body.message
                } else {
                    FormatUtils.parseErrorBody(
                        rawErrorBody = response.errorBody()?.string(),
                        fallback = "Registrasi gagal. Periksa kembali data Anda."
                    )
                }
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(
                Exception(
                    FormatUtils.parseErrorMessage(
                        e,
                        "Gagal melakukan registrasi."
                    )
                )
            )
        }
    }
    /**
     * Memvalidasi sesi aktif saat Splash Screen dibuka.
     * Jika access_token kedaluwarsa, TokenAuthenticator otomatis memperbaruinya lewat /auth/refresh.
     */
    suspend fun validateSession(): Result<UserDto?> {
        val currentToken = tokenManager.getAccessToken()
        if (currentToken.isNullOrBlank()) {
            return Result.success(null)
        }

        return try {
            val response = authApiService.getMyProfile()
            val body = response.body()
            if (response.isSuccessful && body?.success == true && body.data != null) {
                val user = body.data
                if (user.status != Constants.USER_STATUS_ACTIVE) {
                    tokenManager.clearSession()
                    Result.success(null)
                } else {
                    tokenManager.updateUserInfo(user)
                    Result.success(user)
                }
            } else if (response.code() == 401 || response.code() == 403) {
                tokenManager.clearSession()
                Result.success(null)
            } else {
                val errorMsg = FormatUtils.parseErrorBody(
                    rawErrorBody = response.errorBody()?.string(),
                    fallback = "Gagal memverifikasi sesi."
                )
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception(FormatUtils.parseErrorMessage(e, "Tidak dapat terhubung ke server.")))
        }
    }

    suspend fun logout() {
        tokenManager.clearSession()
    }
}
