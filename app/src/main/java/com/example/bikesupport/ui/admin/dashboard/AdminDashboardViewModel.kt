package com.example.bikesupport.ui.admin.dashboard

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.bikesupport.data.remote.RetrofitClient
import com.example.bikesupport.data.remote.dto.OrderStatus
import com.example.bikesupport.data.remote.dto.ProductDto
import com.example.bikesupport.data.repository.OrderRepository
import com.example.bikesupport.data.repository.ProductRepository
import com.example.bikesupport.util.UiState
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AdminDashboardSummary(
    val totalRevenue: Double = 0.0,
    val completedOrdersCount: Int = 0,
    val waitingConfirmationCount: Int = 0,
    val activeOrdersCount: Int = 0,
    val totalProductsCount: Int = 0,
    val lowStockProducts: List<ProductDto> = emptyList()
)

class AdminDashboardViewModel(
    private val orderRepository: OrderRepository,
    private val productRepository: ProductRepository
) : ViewModel() {

    private val _dashboardState = MutableStateFlow<UiState<AdminDashboardSummary>>(UiState.Idle)
    val dashboardState: StateFlow<UiState<AdminDashboardSummary>> = _dashboardState.asStateFlow()

    init {
        loadDashboard()
    }

    fun loadDashboard() {
        viewModelScope.launch {
            _dashboardState.value = UiState.Loading
            try {
                coroutineScope {
                    val ordersDeferred = async { orderRepository.getOrders() }
                    val productsDeferred = async { productRepository.getProducts() }

                    val ordersResult = ordersDeferred.await()
                    val productsResult = productsDeferred.await()

                    val error = ordersResult.exceptionOrNull() ?: productsResult.exceptionOrNull()
                    if (error != null) {
                        _dashboardState.value = UiState.Error(
                            error.message ?: "Gagal memuat ringkasan dashboard."
                        )
                        return@coroutineScope
                    }

                    val orders = ordersResult.getOrDefault(emptyList())
                    val products = productsResult.getOrDefault(emptyList())

                    val completedOrders = orders.filter { it.status == OrderStatus.COMPLETED }
                    val activeStatuses = setOf(
                        OrderStatus.WAITING_CONFIRMATION,
                        OrderStatus.PROCESSING,
                        OrderStatus.SHIPPED
                    )
                    val waitingCount = orders.count { it.status == OrderStatus.WAITING_CONFIRMATION }
                    val activeCount = orders.count { it.status in activeStatuses }
                    val lowStockList = products
                        .filter { it.isLowStock }
                        .sortedBy { it.stock }

                    _dashboardState.value = UiState.Success(
                        AdminDashboardSummary(
                            totalRevenue = completedOrders.sumOf { it.totalAmount },
                            completedOrdersCount = completedOrders.size,
                            waitingConfirmationCount = waitingCount,
                            activeOrdersCount = activeCount,
                            totalProductsCount = products.size,
                            lowStockProducts = lowStockList
                        )
                    )
                }
            } catch (e: Exception) {
                _dashboardState.value = UiState.Error(
                    e.message ?: "Gagal memuat ringkasan dashboard."
                )
            }
        }
    }

    companion object {
        fun provideFactory(context: Context): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    val orderRepository = OrderRepository(
                        RetrofitClient.getOrderApiService(context)
                    )
                    val productRepository = ProductRepository(
                        RetrofitClient.getProductApiService(context)
                    )
                    return AdminDashboardViewModel(orderRepository, productRepository) as T
                }
            }
        }
    }
}