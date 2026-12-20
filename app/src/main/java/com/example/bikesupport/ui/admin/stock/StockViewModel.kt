package com.example.bikesupport.ui.admin.stock

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.bikesupport.data.remote.RetrofitClient
import com.example.bikesupport.data.remote.dto.ProductDto
import com.example.bikesupport.data.remote.dto.StockMovementDto
import com.example.bikesupport.data.repository.ProductRepository
import com.example.bikesupport.data.repository.StockRepository
import com.example.bikesupport.util.UiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class StockViewModel(
    private val stockRepository: StockRepository,
    private val productRepository: ProductRepository
) : ViewModel() {

    private val _productsState = MutableStateFlow<UiState<List<ProductDto>>>(UiState.Idle)
    val productsState: StateFlow<UiState<List<ProductDto>>> = _productsState.asStateFlow()

    // Daftar produk lengkap tanpa filter pencarian (khusus untuk dropdown dialog catat mutasi)
    private val _allProducts = MutableStateFlow<List<ProductDto>>(emptyList())
    val allProducts: StateFlow<List<ProductDto>> = _allProducts.asStateFlow()

    private val _movementsState = MutableStateFlow<UiState<List<StockMovementDto>>>(UiState.Idle)
    val movementsState: StateFlow<UiState<List<StockMovementDto>>> = _movementsState.asStateFlow()

    private val _actionState = MutableStateFlow<UiState<String>>(UiState.Idle)
    val actionState: StateFlow<UiState<String>> = _actionState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // null = Semua, "MASUK", atau "KELUAR"
    private val _typeFilter = MutableStateFlow<String?>(null)
    val typeFilter: StateFlow<String?> = _typeFilter.asStateFlow()

    private var searchJob: Job? = null

    init {
        refreshAll()
    }

    fun refreshAll() {
        loadAllProductsForDropdown()
        loadProducts(_searchQuery.value)
        loadMovements(_searchQuery.value, _typeFilter.value)
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(400L)
            loadProducts(query)
            loadMovements(query, _typeFilter.value)
        }
    }

    fun onTypeFilterChange(type: String?) {
        _typeFilter.value = type
        loadMovements(_searchQuery.value, type)
    }

    private fun loadAllProductsForDropdown() {
        viewModelScope.launch {
            productRepository.getProducts()
                .onSuccess { list ->
                    _allProducts.value = list
                }
        }
    }

    fun loadProducts(query: String = _searchQuery.value) {
        viewModelScope.launch {
            _productsState.value = UiState.Loading
            productRepository.getProducts(search = query)
                .onSuccess { list ->
                    // Urutkan stok menipis ke paling atas agar langsung terlihat Admin
                    val sorted = list.sortedWith(
                        compareByDescending<ProductDto> { it.isLowStock }.thenBy { it.stock }
                    )
                    _productsState.value = UiState.Success(sorted)
                    if (query.isBlank()) {
                        _allProducts.value = list
                    }
                }
                .onFailure { error ->
                    _productsState.value = UiState.Error(
                        error.message ?: "Gagal memuat status stok produk."
                    )
                }
        }
    }

    fun loadMovements(
        query: String = _searchQuery.value,
        type: String? = _typeFilter.value
    ) {
        viewModelScope.launch {
            _movementsState.value = UiState.Loading
            stockRepository.getStockMovements(search = query, type = type)
                .onSuccess { list ->
                    _movementsState.value = UiState.Success(list)
                }
                .onFailure { error ->
                    _movementsState.value = UiState.Error(
                        error.message ?: "Gagal memuat riwayat mutasi stok."
                    )
                }
        }
    }

    fun createStockMovement(
        productId: Int,
        type: String,
        quantity: Int,
        notes: String?,
        extraAttributes: Map<String, String>?
    ) {
        viewModelScope.launch {
            _actionState.value = UiState.Loading
            stockRepository.createStockMovement(
                productId = productId,
                type = type,
                quantity = quantity,
                notes = notes,
                extraAttributes = extraAttributes
            ).onSuccess {
                _actionState.value = UiState.Success("Mutasi stok $type berhasil dicatat.")
                refreshAll()
            }.onFailure { error ->
                _actionState.value = UiState.Error(
                    error.message ?: "Gagal mencatat mutasi stok."
                )
            }
        }
    }

    fun updateStockMovement(
        id: Int,
        type: String,
        quantity: Int,
        notes: String?,
        extraAttributes: Map<String, String>?
    ) {
        viewModelScope.launch {
            _actionState.value = UiState.Loading
            stockRepository.updateStockMovement(
                id = id,
                type = type,
                quantity = quantity,
                notes = notes,
                extraAttributes = extraAttributes
            ).onSuccess {
                _actionState.value = UiState.Success("Mutasi stok berhasil diperbarui.")
                refreshAll()
            }.onFailure { error ->
                _actionState.value = UiState.Error(
                    error.message ?: "Gagal memperbarui mutasi stok."
                )
            }
        }
    }

    fun deleteStockMovement(id: Int) {
        viewModelScope.launch {
            _actionState.value = UiState.Loading
            stockRepository.deleteStockMovement(id)
                .onSuccess { message ->
                    _actionState.value = UiState.Success(message)
                    refreshAll()
                }
                .onFailure { error ->
                    _actionState.value = UiState.Error(
                        error.message ?: "Gagal menghapus riwayat mutasi stok."
                    )
                }
        }
    }

    fun updateMinStock(productId: Int, minStock: Int) {
        viewModelScope.launch {
            _actionState.value = UiState.Loading
            productRepository.updateMinStock(productId, minStock)
                .onSuccess {
                    _actionState.value = UiState.Success("Batas minimum stok berhasil diperbarui.")
                    refreshAll()
                }
                .onFailure { error ->
                    _actionState.value = UiState.Error(
                        error.message ?: "Gagal memperbarui batas minimum stok."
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
                    val stockRepository = StockRepository(
                        RetrofitClient.getStockApiService(context)
                    )
                    val productRepository = ProductRepository(
                        RetrofitClient.getProductApiService(context)
                    )
                    return StockViewModel(stockRepository, productRepository) as T
                }
            }
        }
    }
}