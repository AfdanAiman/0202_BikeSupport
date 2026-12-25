package com.example.bikesupport.ui.customer.order

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.bikesupport.data.remote.RetrofitClient
import com.example.bikesupport.data.remote.dto.OrderDto
import com.example.bikesupport.data.repository.OrderRepository
import com.example.bikesupport.util.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File

class CustomerOrderDetailViewModel(
    private val orderRepository: OrderRepository
) : ViewModel() {

    private val _orderState = MutableStateFlow<UiState<OrderDto>>(UiState.Idle)
    val orderState: StateFlow<UiState<OrderDto>> = _orderState.asStateFlow()

    private val _uploadState = MutableStateFlow<UiState<String>>(UiState.Idle)
    val uploadState: StateFlow<UiState<String>> = _uploadState.asStateFlow()

    private val _cancelState = MutableStateFlow<UiState<String>>(UiState.Idle)
    val cancelState: StateFlow<UiState<String>> = _cancelState.asStateFlow()

    fun loadOrder(orderId: Int) {
        viewModelScope.launch {
            _orderState.value = UiState.Loading
            orderRepository.getOrderById(orderId)
                .onSuccess { order ->
                    _orderState.value = UiState.Success(order)
                }
                .onFailure { error ->
                    _orderState.value = UiState.Error(
                        error.message ?: "Gagal memuat detail pesanan."
                    )
                }
        }
    }

    fun uploadPaymentProof(orderId: Int, imageFile: File) {
        viewModelScope.launch {
            _uploadState.value = UiState.Loading
            orderRepository.uploadPaymentProof(orderId, imageFile)
                .onSuccess { updatedOrder ->
                    _orderState.value = UiState.Success(updatedOrder)
                    _uploadState.value = UiState.Success("Bukti transfer berhasil diunggah.")
                }
                .onFailure { error ->
                    _uploadState.value = UiState.Error(
                        error.message ?: "Gagal mengunggah bukti transfer."
                    )
                }
        }
    }

    fun cancelOrder(orderId: Int) {
        viewModelScope.launch {
            _cancelState.value = UiState.Loading
            orderRepository.cancelOrder(orderId)
                .onSuccess { cancelledOrder ->
                    _orderState.value = UiState.Success(cancelledOrder)
                    _cancelState.value = UiState.Success("Pesanan berhasil dibatalkan.")
                }
                .onFailure { error ->
                    _cancelState.value = UiState.Error(
                        error.message ?: "Gagal membatalkan pesanan."
                    )
                }
        }
    }

    fun resetUploadState() {
        _uploadState.value = UiState.Idle
    }

    fun resetCancelState() {
        _cancelState.value = UiState.Idle
    }

    companion object {
        fun provideFactory(context: Context): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    val repository = OrderRepository(
                        RetrofitClient.getOrderApiService(context)
                    )
                    return CustomerOrderDetailViewModel(repository) as T
                }
            }
        }
    }
}