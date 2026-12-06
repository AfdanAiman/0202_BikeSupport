package com.example.bikesupport.data.remote

import android.content.Context
import com.example.bikesupport.data.local.TokenManager
import com.example.bikesupport.data.remote.api.AuthApiService
import com.example.bikesupport.util.Constants
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Penyedia Singleton untuk TokenManager, OkHttpClient, dan Retrofit di seluruh aplikasi.
 */
object RetrofitClient {

    @Volatile
    private var tokenManagerInstance: TokenManager? = null

    @Volatile
    private var authenticatedRetrofit: Retrofit? = null

    fun getTokenManager(context: Context): TokenManager {
        return tokenManagerInstance ?: synchronized(this) {
            tokenManagerInstance ?: TokenManager(context.applicationContext).also {
                tokenManagerInstance = it
            }
        }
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
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(AuthApiService::class.java)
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
                    .addConverterFactory(GsonConverterFactory.create())
                    .build()
                    .also { authenticatedRetrofit = it }
            }
        }
    }

    fun getAuthApiService(context: Context): AuthApiService {
        return getRetrofit(context).create(AuthApiService::class.java)
    }
}