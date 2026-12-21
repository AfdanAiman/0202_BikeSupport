package com.example.bikesupport.data.remote

import android.content.Context
import com.example.bikesupport.data.local.TokenManager
import com.example.bikesupport.data.remote.api.AuthApiService
import com.example.bikesupport.util.Constants
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import java.util.concurrent.TimeUnit
import com.example.bikesupport.data.remote.api.CategoryApiService
import com.example.bikesupport.data.remote.api.ProductApiService
import com.example.bikesupport.data.remote.api.StockApiService
import com.example.bikesupport.data.remote.api.OrderApiService
import com.example.bikesupport.data.remote.api.UserApiService

/**
 * Penyedia Singleton untuk TokenManager, OkHttpClient, dan Retrofit di seluruh aplikasi.
 */
object RetrofitClient {

    @Volatile
    private var tokenManagerInstance: TokenManager? = null

    @Volatile
    private var authenticatedRetrofit: Retrofit? = null

    private val json: Json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
        encodeDefaults = true
    }

    private val jsonContentType = "application/json".toMediaType()

    fun getTokenManager(context: Context): TokenManager {
        return tokenManagerInstance ?: synchronized(this) {
            tokenManagerInstance ?: TokenManager(context.applicationContext).also {
                tokenManagerInstance = it
            }
        }
    }

    fun getStockApiService(context: Context): StockApiService {
        return getRetrofit(context).create(StockApiService::class.java)
    }

    fun getOrderApiService(context: Context): OrderApiService {
        return getRetrofit(context).create(OrderApiService::class.java)
    }

    fun getUserApiService(context: Context): UserApiService {
        return getRetrofit(context).create(UserApiService::class.java)
    }

    fun getCategoryApiService(context: Context): CategoryApiService {
        return getRetrofit(context).create(CategoryApiService::class.java)
    }

    private fun createLoggingInterceptor(): HttpLoggingInterceptor {
        return HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
    }

    /**
     * Instance AuthApiService tanpa AuthInterceptor & TokenAuthenticator
     * khusus digunakan oleh TokenAuthenticator saat memanggil POST /api/auth/refresh.
     */
    private fun createRefreshApiService(): AuthApiService {
        val plainClient = OkHttpClient.Builder()
            .addInterceptor(createLoggingInterceptor())
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()

        return Retrofit.Builder()
            .baseUrl(Constants.BASE_API_URL)
            .client(plainClient)
            .addConverterFactory(json.asConverterFactory(jsonContentType))
            .build()
            .create(AuthApiService::class.java)
    }

    fun getProductApiService(context: Context): ProductApiService {
        return getRetrofit(context).create(ProductApiService::class.java)
    }

    fun resolveImageUrl(imageUrl: String?): String? {
        if (imageUrl.isNullOrBlank()) return null
        if (imageUrl.startsWith("http://") || imageUrl.startsWith("https://")) {
            return imageUrl
        }
        val serverBase = Constants.BASE_API_URL
            .substringBefore("/api")
            .trimEnd('/')
        val normalizedPath = if (imageUrl.startsWith("/")) imageUrl else "/$imageUrl"
        return "$serverBase$normalizedPath"
    }

    fun getRetrofit(context: Context): Retrofit {
        return authenticatedRetrofit ?: synchronized(this) {
            authenticatedRetrofit ?: run {
                val tokenManager = getTokenManager(context)
                val refreshApiService = createRefreshApiService()

                val okHttpClient = OkHttpClient.Builder()
                    .addInterceptor(AuthInterceptor(tokenManager))
                    .addInterceptor(createLoggingInterceptor())
                    .authenticator(TokenAuthenticator(tokenManager, refreshApiService))
                    .connectTimeout(30, TimeUnit.SECONDS)
                    .readTimeout(30, TimeUnit.SECONDS)
                    .writeTimeout(30, TimeUnit.SECONDS)
                    .build()

                Retrofit.Builder()
                    .baseUrl(Constants.BASE_API_URL)
                    .client(okHttpClient)
                    .addConverterFactory(json.asConverterFactory(jsonContentType))
                    .build()
                    .also { authenticatedRetrofit = it }
            }
        }
    }

    fun getAuthApiService(context: Context): AuthApiService {
        return getRetrofit(context).create(AuthApiService::class.java)
    }
}