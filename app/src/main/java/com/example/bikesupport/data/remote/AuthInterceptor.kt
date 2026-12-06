package com.example.bikesupport.data.remote

import com.example.bikesupport.data.local.TokenManager
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

/**
 * Menyisipkan header "Authorization: Bearer <access_token>" pada setiap request terproteksi.
 */
class AuthInterceptor(
    private val tokenManager: TokenManager
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val requestPath = originalRequest.url.encodedPath

        // Endpoint autentikasi publik tidak membutuhkan header Bearer
        val isPublicAuthRoute = requestPath.endsWith("/auth/login") ||
                requestPath.endsWith("/auth/register") ||
                requestPath.endsWith("/auth/refresh")

        if (isPublicAuthRoute) {
            return chain.proceed(originalRequest)
        }

        val accessToken = runBlocking { tokenManager.getAccessToken() }
        if (accessToken.isNullOrBlank()) {
            return chain.proceed(originalRequest)
        }

        val authenticatedRequest = originalRequest.newBuilder()
            .header("Authorization", "Bearer $accessToken")
            .build()

        return chain.proceed(authenticatedRequest)
    }
}