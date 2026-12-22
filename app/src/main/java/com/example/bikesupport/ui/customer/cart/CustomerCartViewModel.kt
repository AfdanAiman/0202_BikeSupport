package com.example.bikesupport.ui.customer.cart

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.bikesupport.data.local.CartItem
import com.example.bikesupport.data.local.CartManager
import com.example.bikesupport.data.remote.RetrofitClient
import com.example.bikesupport.data.remote.dto.CreateOrderItemRequest
import com.example.bikesupport.data.remote.dto.OrderDto
import com.example.bikesupport.data.repository.OrderRepository
import com.example.bikesupport.util.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CustomerCartViewModel(
    private val orderRepository: OrderRepository
) : ViewModel() {

    val cartItems: StateFlow<List<CartItem>> = CartManager.items

    private val _checkoutState = MutableStateFlow<UiState<OrderDto>>(UiState.Idle)
    val checkoutState: StateFlow<UiState<OrderDto>> = _checkoutState.asStateFlow()

    fun incrementQuantity(item: CartItem): Result<Unit> {
        return CartManager.updateQuantity(item.productId, item.quantity + 1)
    }

    fun decrementQuantity(item: CartItem): Result<Unit> {
        return CartManager.updateQuantity(item.productId, item.quantity - 1)
    }

    fun removeItem(productId: Int) {
        CartManager.removeItem(productId)
    }

    fun clearCart() {
        CartManager.clearCart()
    }

    fun checkout(
        shippingAddress: String,
        extraAttributes: Map<String, String>?
    ) {
        val currentItems = cartItems.value
        if (currentItems.isEmpty()) {
            _checkoutState.value = UiState.Error("Keranjang belanja masih kosong.")
            return
        }

        val cleanAddress = shippingAddress.trim()
        if (cleanAddress.isBlank()) {
            _checkoutState.value = UiState.Error("Alamat pengiriman wajib diisi.")
            return
        }

        val requestItems = currentItems.map { item ->
            CreateOrderItemRequest(
                productId = item.productId,
                quantity = item.quantity
            )
        }

        viewModelScope.launch {
            _checkoutState.value = UiState.Loading
            orderRepository.createOrder(
                shippingAddress = cleanAddress,
                items = requestItems,
                extraAttributes = extraAttributes
            ).onSuccess { createdOrder ->
                CartManager.clearCart()
                _checkoutState.value = UiState.Success(createdOrder)
            }.onFailure { error ->
                _checkoutState.value = UiState.Error(
                    error.message ?: "Gagal membuat pesanan."
                )
            }
        }
    }

    fun resetCheckoutState() {
        _checkoutState.value = UiState.Idle
    }

    companion object {
        fun provideFactory(context: Context): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    val repository = OrderRepository(
                        RetrofitClient.getOrderApiService(context)
                    )
                    return CustomerCartViewModel(repository) as T
                }
            }
        }
    }
}