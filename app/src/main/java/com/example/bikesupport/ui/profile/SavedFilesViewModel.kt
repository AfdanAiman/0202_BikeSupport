package com.example.bikesupport.ui.profile

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bikesupport.util.FileStorageHelper
import com.example.bikesupport.util.UiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class SavedFileFilter(val label: String) {
    ALL("Semua"),
    PRODUCT("Foto Produk"),
    PAYMENT_PROOF("Bukti Transfer")
}

data class SavedImageItem(
    val file: File,
    val name: String,
    val categoryLabel: String,
    val extensionLabel: String,
    val sizeLabel: String,
    val lastModifiedLabel: String,
    val isPaymentProof: Boolean,
    val isProductPhoto: Boolean
)

class SavedFilesViewModel : ViewModel() {

    private val _filesState = MutableStateFlow<UiState<List<SavedImageItem>>>(UiState.Idle)
    val filesState: StateFlow<UiState<List<SavedImageItem>>> = _filesState.asStateFlow()

    private val _selectedFilter = MutableStateFlow(SavedFileFilter.ALL)
    val selectedFilter: StateFlow<SavedFileFilter> = _selectedFilter.asStateFlow()

    private val _actionState = MutableStateFlow<UiState<String>>(UiState.Idle)
    val actionState: StateFlow<UiState<String>> = _actionState.asStateFlow()

    private var cachedFiles: List<SavedImageItem> = emptyList()

    fun loadFiles(context: Context) {
        val appContext = context.applicationContext
        viewModelScope.launch {
            _filesState.value = UiState.Loading
            try {
                val items = withContext(Dispatchers.IO) {
                    FileStorageHelper.getSavedImageFiles(appContext).map { file ->
                        mapToSavedImageItem(file)
                    }
                }
                cachedFiles = items
                applyFilter(_selectedFilter.value)
            } catch (e: Exception) {
                _filesState.value = UiState.Error(
                    e.message ?: "Gagal membaca daftar berkas lokal."
                )
            }
        }
    }

    fun onFilterChange(filter: SavedFileFilter) {
        _selectedFilter.value = filter
        applyFilter(filter)
    }

    fun deleteFile(context: Context, item: SavedImageItem) {
        viewModelScope.launch {
            _actionState.value = UiState.Loading
            val deleted = withContext(Dispatchers.IO) {
                FileStorageHelper.deleteSavedImage(item.file)
            }
            if (deleted) {
                _actionState.value = UiState.Success("Berkas \"${item.name}\" berhasil dihapus.")
                loadFiles(context)
            } else {
                _actionState.value = UiState.Error("Gagal menghapus berkas \"${item.name}\".")
            }
        }
    }

    fun resetActionState() {
        _actionState.value = UiState.Idle
    }

    private fun applyFilter(filter: SavedFileFilter) {
        val filtered = when (filter) {
            SavedFileFilter.ALL -> cachedFiles
            SavedFileFilter.PRODUCT -> cachedFiles.filter { it.isProductPhoto }
            SavedFileFilter.PAYMENT_PROOF -> cachedFiles.filter { it.isPaymentProof }
        }
        _filesState.value = UiState.Success(filtered)
    }

    private fun mapToSavedImageItem(file: File): SavedImageItem {
        val lowerName = file.name.lowercase(Locale.ROOT)
        val isPaymentProof = lowerName.startsWith("bukti_bayar") || lowerName.contains("bukti")
        val isProductPhoto = lowerName.startsWith("produk") || !isPaymentProof

        val categoryLabel = when {
            isPaymentProof -> "Bukti Transfer"
            else -> "Foto Produk"
        }

        val extensionLabel = file.extension.uppercase(Locale.ROOT).ifBlank { "IMG" }
        val sizeLabel = formatFileSize(file.length())
        val dateFormat = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.forLanguageTag("id-ID"))
        val lastModifiedLabel = dateFormat.format(Date(file.lastModified()))

        return SavedImageItem(
            file = file,
            name = file.name,
            categoryLabel = categoryLabel,
            extensionLabel = extensionLabel,
            sizeLabel = sizeLabel,
            lastModifiedLabel = lastModifiedLabel,
            isPaymentProof = isPaymentProof,
            isProductPhoto = isProductPhoto
        )
    }

    private fun formatFileSize(bytes: Long): String {
        return when {
            bytes >= 1024L * 1024L -> String.format(Locale.US, "%.2f MB", bytes / (1024.0 * 1024.0))
            bytes >= 1024L -> String.format(Locale.US, "%.1f KB", bytes / 1024.0)
            else -> "$bytes B"
        }
    }
}