package com.example.bikesupport.ui.admin.order

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.bikesupport.data.remote.RetrofitClient
import com.example.bikesupport.data.remote.dto.OrderDto
import com.example.bikesupport.data.repository.OrderRepository
import com.example.bikesupport.util.UiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AdminOrderViewModel(
    private val orderRepository: OrderRepository
) : ViewModel() {

    private val _ordersState = MutableStateFlow<UiState<List<OrderDto>>>(UiState.Idle)
    val ordersState: StateFlow<UiState<List<OrderDto>>> = _ordersState.asStateFlow()

    private val _actionState = MutableStateFlow<UiState<String>>(UiState.Idle)
    val actionState: StateFlow<UiState<String>> = _actionState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // null = Semua status
    private val _statusFilter = MutableStateFlow<String?>(null)
    val statusFilter: StateFlow<String?> = _statusFilter.asStateFlow()

    private var searchJob: Job? = null

    init {
        loadOrders()
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(400L)
            loadOrders(query = query, status = _statusFilter.value)
        }
    }

    fun onStatusFilterChange(status: String?) {
        _statusFilter.value = status
        loadOrders(query = _searchQuery.value, status = status)
    }

    fun loadOrders(
        query: String = _searchQuery.value,
        status: String? = _statusFilter.value
    ) {
        viewModelScope.launch {
            _ordersState.value = UiState.Loading
            orderRepository.getOrders(search = query, status = status)
                .onSuccess { list ->
                    _ordersState.value = UiState.Success(list)
                }
                .onFailure { error ->
                    _ordersState.value = UiState.Error(
                        error.message ?: "Gagal memuat daftar pesanan."
                    )
                }
        }
    }

    fun updateOrder(
        orderId: Int,
        status: String,
        extraAttributes: Map<String, String>?
    ) {
        viewModelScope.launch {
            _actionState.value = UiState.Loading
            orderRepository.updateOrderByAdmin(
                id = orderId,
                status = status,
                extraAttributes = extraAttributes
            ).onSuccess {
                _actionState.value = UiState.Success("Pesanan #$orderId berhasil diperbarui menjadi $status.")
                loadOrders()
            }.onFailure { error ->
                _actionState.value = UiState.Error(
                    error.message ?: "Gagal memperbarui pesanan."
                )
            }
        }
    }

    fun deleteOrder(orderId: Int) {
        viewModelScope.launch {
            _actionState.value = UiState.Loading
            orderRepository.deleteOrder(orderId)
                .onSuccess { message ->
                    _actionState.value = UiState.Success(message)
                    loadOrders()
                }
                .onFailure { error ->
                    _actionState.value = UiState.Error(
                        error.message ?: "Gagal menghapus pesanan."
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
                    val repository = OrderRepository(
                        RetrofitClient.getOrderApiService(context)
                    )
                    return AdminOrderViewModel(repository) as T
                }
            }
        }
    }
}