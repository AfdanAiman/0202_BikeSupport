package com.example.bikesupport.data.local

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class CartItem(
    val productId: Int,
    val name: String,
    val price: Double,
    val availableStock: Int,
    val imageUrl: String? = null,
    val quantity: Int = 1
) {
    val subtotal: Double
        get() = price * quantity
}

/**
 * Pengelola state keranjang belanja lokal secara reaktif (StateFlow).
 * Dipakai bersama oleh layar Detail Produk, Keranjang/Checkout, dan aksi Logout.
 */
object CartManager {

    private val _items = MutableStateFlow<List<CartItem>>(emptyList())
    val items: StateFlow<List<CartItem>> = _items.asStateFlow()

    fun addItem(
        productId: Int,
        name: String,
        price: Double,
        availableStock: Int,
        imageUrl: String?,
        quantity: Int = 1
    ): Result<String> {
        if (availableStock <= 0) {
            return Result.failure(Exception("Stok produk \"$name\" sedang habis."))
        }
        if (quantity <= 0) {
            return Result.failure(Exception("Jumlah pembelian minimal adalah 1."))
        }

        val existing = _items.value.firstOrNull { it.productId == productId }
        val newQuantity = (existing?.quantity ?: 0) + quantity

        if (newQuantity > availableStock) {
            return Result.failure(
                Exception("Total di keranjang ($newQuantity) melebihi stok tersedia ($availableStock).")
            )
        }

        _items.update { current ->
            if (existing == null) {
                current + CartItem(
                    productId = productId,
                    name = name,
                    price = price,
                    availableStock = availableStock,
                    imageUrl = imageUrl,
                    quantity = quantity
                )
            } else {
                current.map { item ->
                    if (item.productId == productId) {
                        item.copy(
                            name = name,
                            price = price,
                            availableStock = availableStock,
                            imageUrl = imageUrl,
                            quantity = newQuantity
                        )
                    } else {
                        item
                    }
                }
            }
        }

        return Result.success("\"$name\" ditambahkan ke keranjang.")
    }

    fun updateQuantity(productId: Int, newQuantity: Int): Result<Unit> {
        val existing = _items.value.firstOrNull { it.productId == productId }
            ?: return Result.failure(Exception("Produk tidak ditemukan di keranjang."))

        if (newQuantity <= 0) {
            removeItem(productId)
            return Result.success(Unit)
        }

        if (newQuantity > existing.availableStock) {
            return Result.failure(
                Exception("Stok maksimal untuk \"${existing.name}\" adalah ${existing.availableStock}.")
            )
        }

        _items.update { current ->
            current.map { item ->
                if (item.productId == productId) item.copy(quantity = newQuantity) else item
            }
        }
        return Result.success(Unit)
    }

    fun removeItem(productId: Int) {
        _items.update { current -> current.filterNot { it.productId == productId } }
    }

    fun clearCart() {
        _items.value = emptyList()
    }
}