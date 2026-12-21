package com.example.bikesupport.ui.customer.catalog

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.bikesupport.data.remote.RetrofitClient
import com.example.bikesupport.data.remote.dto.CategoryDto
import com.example.bikesupport.data.remote.dto.ProductDto
import com.example.bikesupport.data.repository.CategoryRepository
import com.example.bikesupport.data.repository.ProductRepository
import com.example.bikesupport.util.UiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CustomerCatalogViewModel(
    private val productRepository: ProductRepository,
    private val categoryRepository: CategoryRepository
) : ViewModel() {

    private val _productsState = MutableStateFlow<UiState<List<ProductDto>>>(UiState.Idle)
    val productsState: StateFlow<UiState<List<ProductDto>>> = _productsState.asStateFlow()

    private val _categories = MutableStateFlow<List<CategoryDto>>(emptyList())
    val categories: StateFlow<List<CategoryDto>> = _categories.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // null = Semua Kategori
    private val _selectedCategoryId = MutableStateFlow<Int?>(null)
    val selectedCategoryId: StateFlow<Int?> = _selectedCategoryId.asStateFlow()

    private var searchJob: Job? = null

    init {
        refreshAll()
    }

    fun refreshAll() {
        loadCategories()
        loadProducts(_searchQuery.value, _selectedCategoryId.value)
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(400L)
            loadProducts(query = query, categoryId = _selectedCategoryId.value)
        }
    }

    fun onCategoryFilterChange(categoryId: Int?) {
        _selectedCategoryId.value = categoryId
        loadProducts(query = _searchQuery.value, categoryId = categoryId)
    }

    private fun loadCategories() {
        viewModelScope.launch {
            categoryRepository.getCategories()
                .onSuccess { list ->
                    _categories.value = list
                }
        }
    }

    fun loadProducts(
        query: String = _searchQuery.value,
        categoryId: Int? = _selectedCategoryId.value
    ) {
        viewModelScope.launch {
            _productsState.value = UiState.Loading
            productRepository.getProducts(search = query, categoryId = categoryId)
                .onSuccess { list ->
                    _productsState.value = UiState.Success(list)
                }
                .onFailure { error ->
                    _productsState.value = UiState.Error(
                        error.message ?: "Gagal memuat katalog produk."
                    )
                }
        }
    }

    companion object {
        fun provideFactory(context: Context): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    val productRepository = ProductRepository(
                        RetrofitClient.getProductApiService(context)
                    )
                    val categoryRepository = CategoryRepository(
                        RetrofitClient.getCategoryApiService(context)
                    )
                    return CustomerCatalogViewModel(productRepository, categoryRepository) as T
                }
            }
        }
    }
}