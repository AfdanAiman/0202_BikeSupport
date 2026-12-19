package com.example.bikesupport.ui.admin.product

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.bikesupport.data.remote.RetrofitClient
import com.example.bikesupport.data.remote.dto.CategoryDto
import com.example.bikesupport.data.remote.dto.ProductAttributeRequest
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
import java.io.File

class ProductViewModel(
    private val productRepository: ProductRepository,
    private val categoryRepository: CategoryRepository
) : ViewModel() {

    private val _productsState = MutableStateFlow<UiState<List<ProductDto>>>(UiState.Idle)
    val productsState: StateFlow<UiState<List<ProductDto>>> = _productsState.asStateFlow()

    private val _categories = MutableStateFlow<List<CategoryDto>>(emptyList())
    val categories: StateFlow<List<CategoryDto>> = _categories.asStateFlow()

    private val _actionState = MutableStateFlow<UiState<String>>(UiState.Idle)
    val actionState: StateFlow<UiState<String>> = _actionState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private var searchJob: Job? = null

    init {
        loadProducts()
        loadCategories()
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(400L)
            loadProducts(query)
        }
    }

    fun loadProducts(query: String = _searchQuery.value) {
        viewModelScope.launch {
            _productsState.value = UiState.Loading
            productRepository.getProducts(search = query)
                .onSuccess { list ->
                    _productsState.value = UiState.Success(list)
                }
                .onFailure { error ->
                    _productsState.value = UiState.Error(
                        error.message ?: "Gagal memuat daftar produk."
                    )
                }
        }
    }

    fun loadCategories() {
        viewModelScope.launch {
            categoryRepository.getCategories()
                .onSuccess { list ->
                    _categories.value = list
                }
        }
    }

    fun createProduct(
        name: String,
        description: String,
        categoryId: Int,
        price: Double,
        stock: Int,
        minStock: Int,
        attributes: List<ProductAttributeRequest>,
        imageFile: File?
    ) {
        viewModelScope.launch {
            _actionState.value = UiState.Loading
            productRepository.createProduct(
                name = name,
                description = description,
                categoryId = categoryId,
                price = price,
                stock = stock,
                minStock = minStock,
                attributes = attributes,
                imageFile = imageFile
            ).onSuccess {
                _actionState.value = UiState.Success("Produk berhasil ditambahkan.")
                loadProducts()
            }.onFailure { error ->
                _actionState.value = UiState.Error(
                    error.message ?: "Gagal menambahkan produk."
                )
            }
        }
    }

    fun updateProduct(
        id: Int,
        name: String,
        description: String,
        categoryId: Int,
        price: Double,
        stock: Int,
        minStock: Int,
        attributes: List<ProductAttributeRequest>,
        imageFile: File?
    ) {
        viewModelScope.launch {
            _actionState.value = UiState.Loading
            productRepository.updateProduct(
                id = id,
                name = name,
                description = description,
                categoryId = categoryId,
                price = price,
                stock = stock,
                minStock = minStock,
                attributes = attributes,
                imageFile = imageFile
            ).onSuccess {
                _actionState.value = UiState.Success("Produk berhasil diperbarui.")
                loadProducts()
            }.onFailure { error ->
                _actionState.value = UiState.Error(
                    error.message ?: "Gagal memperbarui produk."
                )
            }
        }
    }

    fun deleteProduct(id: Int) {
        viewModelScope.launch {
            _actionState.value = UiState.Loading
            productRepository.deleteProduct(id)
                .onSuccess { message ->
                    _actionState.value = UiState.Success(message)
                    loadProducts()
                }
                .onFailure { error ->
                    _actionState.value = UiState.Error(
                        error.message ?: "Gagal menghapus produk."
                    )
                }
        }
    }

    fun resetActionState() {
        _actionState.value = UiState.Idle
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
                    return ProductViewModel(productRepository, categoryRepository) as T
                }
            }
        }
    }
}