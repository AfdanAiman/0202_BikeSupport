package com.example.bikesupport.data.remote

import android.content.Context
import com.example.bikesupport.data.local.TokenManager

import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit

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

}