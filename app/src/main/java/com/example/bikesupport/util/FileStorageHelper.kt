package com.example.bikesupport.util

import android.content.Context
import android.net.Uri
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object FileStorageHelper {

    private val allowedExtensions = setOf("jpg", "jpeg", "png")

    fun copyImageToFilesDir(
        context: Context,
        uri: Uri,
        prefix: String = "produk"
    ): Result<File> {
        return try {
            val mimeType = context.contentResolver.getType(uri)?.lowercase(Locale.ROOT)
            val extension = when (mimeType) {
                "image/png" -> "png"
                "image/jpeg", "image/jpg", null -> "jpg"
                else -> return Result.failure(
                    IllegalArgumentException("Format gambar harus JPG, JPEG, atau PNG.")
                )
            }

            val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
            val targetFile = File(context.filesDir, "${prefix}_${timestamp}.$extension")

            val inputStream = context.contentResolver.openInputStream(uri)
                ?: return Result.failure(IllegalStateException("Gagal membaca berkas gambar."))

            inputStream.use { input ->
                FileOutputStream(targetFile).use { output ->
                    input.copyTo(output)
                }
            }

            Result.success(targetFile)
        } catch (e: Exception) {
            Result.failure(Exception("Gagal menyimpan salinan gambar: ${e.localizedMessage ?: "Kesalahan tidak diketahui"}"))
        }
    }

    fun getSavedImageFiles(context: Context): List<File> {
        return context.filesDir
            .listFiles()
            ?.filter { file ->
                file.isFile && file.extension.lowercase(Locale.ROOT) in allowedExtensions
            }
            ?.sortedByDescending { it.lastModified() }
            ?: emptyList()
    }

    fun deleteSavedImage(file: File): Boolean {
        return if (file.exists() && file.isFile) {
            file.delete()
        } else {
            false
        }
    }

    fun getMimeType(file: File): String {
        return if (file.extension.equals("png", ignoreCase = true)) {
            "image/png"
        } else {
            "image/jpeg"
        }
    }
}