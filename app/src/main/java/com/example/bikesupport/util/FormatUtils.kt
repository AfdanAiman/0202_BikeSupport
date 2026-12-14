package com.example.bikesupport.util

import com.example.bikesupport.data.remote.dto.ErrorResponse
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import java.io.IOException
import java.text.NumberFormat
import java.util.Locale

object FormatUtils {

    private val indonesiaLocale: Locale = Locale.Builder()
        .setLanguage("id")
        .setRegion("ID")
        .build()

    private val json: Json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
    }

    /**
     * Memformat angka harga menjadi format Rupiah Indonesia, misal: Rp 150.000
     */
    fun formatRupiah(amount: Double): String {
        val formatter = NumberFormat.getNumberInstance(indonesiaLocale).apply {
            maximumFractionDigits = 0
        }
        return "Rp ${formatter.format(amount)}"
    }

    /**
     * Memformat harga dari tipe String (karena kolom DECIMAL PostgreSQL sering dikirim sebagai String)
     */
    fun formatRupiah(amount: String?): String {
        val numeric = amount?.toDoubleOrNull() ?: 0.0
        return formatRupiah(numeric)
    }

    /**
     * Mengubah path relatif dari backend (misal "/uploads/products/foto.jpg")
     * menjadi URL lengkap agar dapat dimuat oleh Coil.
     */
    fun buildImageUrl(rawPath: String?): String? {
        if (rawPath.isNullOrBlank()) return null
        val trimmed = rawPath.trim()
        if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
            return trimmed
        }
        val normalizedPath = if (trimmed.startsWith("/")) trimmed else "/$trimmed"
        return "${Constants.SERVER_HOST_URL}$normalizedPath"
    }

    /**
     * Mengekstrak pesan error bahasa Indonesia yang rapi dari respons Retrofit/Exception.
     */
    fun parseErrorMessage(throwable: Throwable, fallback: String = "Terjadi kesalahan. Silakan coba lagi."): String {
        return when (throwable) {
            is HttpException -> {
                val rawBody = throwable.response()?.errorBody()?.string()
                parseErrorBody(rawBody, fallback)
            }
            is IOException -> "Tidak dapat terhubung ke server. Pastikan server backend aktif."
            else -> throwable.localizedMessage?.takeIf { it.isNotBlank() } ?: fallback
        }
    }

    /**
     * Membaca field "message" dari body JSON error ketika menggunakan Response<T> Retrofit.
     */
    fun parseErrorBody(rawErrorBody: String?, fallback: String = "Permintaan gagal diproses."): String {
        if (rawErrorBody.isNullOrBlank()) return fallback
        return try {
            val parsed = json.decodeFromString<ErrorResponse>(rawErrorBody)
            parsed.message?.takeIf { it.isNotBlank() } ?: fallback
        } catch (_: Exception) {
            fallback
        }
    }
}