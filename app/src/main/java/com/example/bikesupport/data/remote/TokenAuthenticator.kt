package com.example.bikesupport.data.remote

import com.example.bikesupport.data.local.TokenManager
import com.example.bikesupport.data.remote.api.AuthApiService
import com.example.bikesupport.data.remote.dto.RefreshTokenRequest
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
/**
 * Menjalankan Auto Refresh Token secara otomatis ketika server mengembalikan HTTP 401.
 * Menggunakan client Retrofit terpisah (refreshApiService) agar tidak terjadi loop tak terbatas.
 */
class TokenAuthenticator(
    private val tokenManager: TokenManager,
    private val refreshApiService: AuthApiService
) : Authenticator {

    override fun authenticate(route: Route?, response: Response): Request? {
        val requestPath = response.request.url.encodedPath

        // Jangan lakukan refresh jika error 401 berasal dari login/register/refresh sendiri
        if (requestPath.endsWith("/auth/login") ||
            requestPath.endsWith("/auth/register") ||
            requestPath.endsWith("/auth/refresh")
        ) {
            return null
        }

        // Batasi percobaan ulang agar tidak terjadi infinite retry
        if (responseCount(response) >= 2) {
            runBlocking { tokenManager.clearSession() }
            return null
        }

        synchronized(this) {
            val currentStoredToken = runBlocking { tokenManager.getAccessToken() }
            val failedRequestToken = response.request
                .header("Authorization")
                ?.removePrefix("Bearer ")
                ?.trim()

            // Jika thread lain sudah memperbarui token, langsung pakai token terbaru
            if (!currentStoredToken.isNullOrBlank() && currentStoredToken != failedRequestToken) {
                return response.request.newBuilder()
                    .header("Authorization", "Bearer $currentStoredToken")
                    .build()
            }

            val savedRefreshToken = runBlocking { tokenManager.getRefreshToken() }
            if (savedRefreshToken.isNullOrBlank()) {
                runBlocking { tokenManager.clearSession() }
                return null
            }

            return try {
                val refreshResponse = runBlocking {
                    refreshApiService.refreshToken(RefreshTokenRequest(savedRefreshToken))
                }
                val newAccessToken = refreshResponse.body()?.data?.accessToken
                val newRefreshToken = refreshResponse.body()?.data?.refreshToken

                if (refreshResponse.isSuccessful && !newAccessToken.isNullOrBlank()) {
                    runBlocking {
                        tokenManager.updateTokens(
                            accessToken = newAccessToken,
                            refreshToken = newRefreshToken
                        )
                    }
                    response.request.newBuilder()
                        .header("Authorization", "Bearer $newAccessToken")
                        .build()
                } else {
                    // Refresh token sudah kedaluwarsa atau dicabut -> bersihkan sesi
                    runBlocking { tokenManager.clearSession() }
                    null
                }
            } catch (_: Exception) {
                null
            }
        }
    }
    private fun responseCount(response: Response): Int {
        var count = 1
        var prior = response.priorResponse
        while (prior != null) {
            count++
            prior = prior.priorResponse
        }
        return count
    }
}