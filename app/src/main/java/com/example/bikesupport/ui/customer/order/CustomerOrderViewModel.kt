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

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _statusFilter = MutableStateFlow<String?>(null)
    val statusFilter: StateFlow<String?> = _statusFilter.asStateFlow()

    private var cachedOrders: List<OrderDto> = emptyList()

    init {
        loadOrders()
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
        if (_ordersState.value is UiState.Success) {
            applySearchFilter()
        }
    }

    fun onStatusFilterChange(status: String?) {
        _statusFilter.value = status
        loadOrders(status = status)
    }

    fun loadOrders(status: String? = _statusFilter.value) {
        viewModelScope.launch {
            _ordersState.value = UiState.Loading
            orderRepository.getMyOrders(status = status)
                .onSuccess { list ->
                    cachedOrders = list
                    applySearchFilter()
                }
                .onFailure { error ->
                    _ordersState.value = UiState.Error(
                        error.message ?: "Gagal memuat riwayat pesanan."
                    )
                }
        }
    }

    private fun applySearchFilter() {
        val query = _searchQuery.value.trim()
        if (query.isEmpty()) {
            _ordersState.value = UiState.Success(cachedOrders)
            return
        }

        val filtered = cachedOrders.filter { order ->
            val matchesProduct = order.items.any { item ->
                item.productName.contains(query, ignoreCase = true)
            }
            val matchesStatus = order.status.contains(query, ignoreCase = true)
            val matchesId = order.id.toString().contains(query) ||
                    "#${order.id}".contains(query, ignoreCase = true)
            matchesProduct || matchesStatus || matchesId
        }
        _ordersState.value = UiState.Success(filtered)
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