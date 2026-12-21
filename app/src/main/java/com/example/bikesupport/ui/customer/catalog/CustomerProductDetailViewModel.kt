package com.example.bikesupport.ui.customer.catalog

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.bikesupport.data.remote.RetrofitClient
import com.example.bikesupport.data.remote.dto.ProductDto
import com.example.bikesupport.data.repository.ProductRepository
import com.example.bikesupport.util.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CustomerProductDetailViewModel(
    private val productRepository: ProductRepository
) : ViewModel() {

    private val _productState = MutableStateFlow<UiState<ProductDto>>(UiState.Idle)
    val productState: StateFlow<UiState<ProductDto>> = _productState.asStateFlow()

    fun loadProduct(productId: Int) {
        viewModelScope.launch {
            _productState.value = UiState.Loading
            productRepository.getProductById(productId)
                .onSuccess { product ->
                    _productState.value = UiState.Success(product)
                }
                .onFailure { error ->
                    _productState.value = UiState.Error(
                        error.message ?: "Gagal memuat detail produk."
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
                    return CustomerProductDetailViewModel(productRepository) as T
                }
            }
        }
    }
}