package com.example.bikesupport.ui.admin.category

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.bikesupport.data.remote.RetrofitClient
import com.example.bikesupport.data.remote.dto.CategoryDto
import com.example.bikesupport.data.repository.CategoryRepository
import com.example.bikesupport.util.UiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CategoryViewModel(
    private val categoryRepository: CategoryRepository
) : ViewModel() {

    private val _categoriesState = MutableStateFlow<UiState<List<CategoryDto>>>(UiState.Loading)
    val categoriesState: StateFlow<UiState<List<CategoryDto>>> = _categoriesState.asStateFlow()

    private val _actionState = MutableStateFlow<UiState<String>>(UiState.Idle)
    val actionState: StateFlow<UiState<String>> = _actionState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private var searchJob: Job? = null

    init {
        loadCategories()
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(400)
            loadCategories(query)
        }
    }

    fun loadCategories(query: String = _searchQuery.value) {
        viewModelScope.launch {
            _categoriesState.value = UiState.Loading
            categoryRepository.getCategories(query)
                .onSuccess { list ->
                    _categoriesState.value = UiState.Success(list)
                }
                .onFailure { error ->
                    _categoriesState.value = UiState.Error(
                        error.message ?: "Gagal memuat daftar kategori."
                    )
                }
        }
    }

    fun createCategory(
        name: String,
        description: String,
        extraAttributes: Map<String, String>?
    ) {
        viewModelScope.launch {
            _actionState.value = UiState.Loading
            categoryRepository.createCategory(
                name = name,
                description = description,
                extraAttributes = extraAttributes
            ).onSuccess {
                _actionState.value = UiState.Success("Kategori berhasil ditambahkan.")
                loadCategories()
            }.onFailure { error ->
                _actionState.value = UiState.Error(
                    error.message ?: "Gagal menambahkan kategori."
                )
            }
        }
    }

    fun updateCategory(
        id: Int,
        name: String,
        description: String,
        extraAttributes: Map<String, String>?
    ) {
        viewModelScope.launch {
            _actionState.value = UiState.Loading
            categoryRepository.updateCategory(
                id = id,
                name = name,
                description = description,
                extraAttributes = extraAttributes
            ).onSuccess {
                _actionState.value = UiState.Success("Kategori berhasil diperbarui.")
                loadCategories()
            }.onFailure { error ->
                _actionState.value = UiState.Error(
                    error.message ?: "Gagal memperbarui kategori."
                )
            }
        }
    }

    fun deleteCategory(id: Int) {
        viewModelScope.launch {
            _actionState.value = UiState.Loading
            categoryRepository.deleteCategory(id)
                .onSuccess { message ->
                    _actionState.value = UiState.Success(message)
                    loadCategories()
                }
                .onFailure { error ->
                    _actionState.value = UiState.Error(
                        error.message ?: "Gagal menghapus kategori."
                    )
                }
        }
    }

    fun resetActionState() {
        _actionState.value = UiState.Idle
    }

    private fun parseCommaSeparatedAttributes(raw: String): List<String>? {
        return raw.split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
            .takeIf { it.isNotEmpty() }
    }

    companion object {
        fun provideFactory(context: Context): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    val apiService = RetrofitClient.getCategoryApiService(context)
                    val repository = CategoryRepository(apiService)
                    return CategoryViewModel(repository) as T
                }
            }
        }
    }
}