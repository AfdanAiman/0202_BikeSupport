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

class CustomerOrderViewModel(
    private val orderRepository: OrderRepository
) : ViewModel() {

    private val _ordersState = MutableStateFlow<UiState<List<OrderDto>>>(UiState.Idle)
    val ordersState: StateFlow<UiState<List<OrderDto>>> = _ordersState.asStateFlow()

    // null = Semua status
    private val _statusFilter = MutableStateFlow<String?>(null)
    val statusFilter: StateFlow<String?> = _statusFilter.asStateFlow()

    init {
        loadOrders()
    }

    fun onStatusFilterChange(status: String?) {
        _statusFilter.value = status
        loadOrders(status = status)
    }

    fun loadOrders(status: String? = _statusFilter.value) {
        viewModelScope.launch {
            _ordersState.value = UiState.Loading
            orderRepository.getOrders(status = status)
                .onSuccess { list ->
                    _ordersState.value = UiState.Success(list)
                }
                .onFailure { error ->
                    _ordersState.value = UiState.Error(
                        error.message ?: "Gagal memuat riwayat pesanan."
                    )
                }
        }
    }

    companion object {
        fun provideFactory(context: Context): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    val repository = OrderRepository(
                        RetrofitClient.getOrderApiService(context)
                    )
                    return CustomerOrderViewModel(repository) as T
                }
            }
        }
    }
}