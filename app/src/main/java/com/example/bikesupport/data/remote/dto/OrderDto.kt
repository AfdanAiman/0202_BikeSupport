package com.example.bikesupport.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

object OrderStatus {
    const val WAITING_CONFIRMATION = "Menunggu Konfirmasi"
    const val PROCESSING = "Diproses"
    const val COMPLETED = "Selesai"
    const val CANCELLED = "Dibatalkan"

    val ALL = listOf(
        WAITING_CONFIRMATION,
        PROCESSING,
        COMPLETED,
        CANCELLED
    )

    fun selectableStatuses(currentStatus: String): List<String> {
        return when (currentStatus) {
            WAITING_CONFIRMATION -> listOf(WAITING_CONFIRMATION, PROCESSING, CANCELLED)
            PROCESSING -> listOf(PROCESSING, COMPLETED, CANCELLED)
            COMPLETED -> listOf(COMPLETED)
            CANCELLED -> listOf(CANCELLED)
            else -> ALL
        }
    }
}

@Serializable
data class OrderUserDto(
    @SerialName("id")
    val id: Int = 0,
    @SerialName("name")
    val name: String = "",
    @SerialName("email")
    val email: String = ""
)

@Serializable
data class OrderProductDto(
    @SerialName("id")
    val id: Int = 0,
    @SerialName("name")
    val name: String = "",
    @SerialName("image_url")
    val imageUrl: String? = null,
    @SerialName("price")
    val price: Double = 0.0,
    @SerialName("stock")
    val stock: Int = 0
)

@Serializable
data class OrderItemDto(
    @SerialName("id")
    val id: Int = 0,
    @SerialName("product_id")
    val productId: Int = 0,
    @SerialName("quantity")
    val quantity: Int = 0,
    @SerialName("price")
    val price: Double = 0.0,
    @SerialName("product")
    val product: OrderProductDto? = null
) {
    val productName: String
        get() = product?.name.orEmpty().ifBlank { "Produk #$productId" }

    val subtotal: Double
        get() = price * quantity
}

@Serializable
data class OrderDto(
    @SerialName("id")
    val id: Int = 0,
    @SerialName("user_id")
    val userId: Int = 0,
    @SerialName("total_amount")
    val totalAmount: Double = 0.0,
    @SerialName("shipping_address")
    val shippingAddress: String = "",
    @SerialName("payment_proof_url")
    val paymentProofUrl: String? = null,
    @SerialName("status")
    val status: String = OrderStatus.WAITING_CONFIRMATION,
    @SerialName("extra_attributes")
    val extraAttributes: JsonElement? = null,
    @SerialName("created_at")
    val createdAtSnake: String? = null,
    @SerialName("createdAt")
    val createdAtCamel: String? = null,
    @SerialName("user")
    val user: OrderUserDto? = null,
    @SerialName("items")
    val items: List<OrderItemDto> = emptyList()
) {
    val createdAt: String?
        get() = createdAtSnake ?: createdAtCamel

    val customerName: String
        get() = user?.name.orEmpty().ifBlank { "Pelanggan #$userId" }

    val customerEmail: String
        get() = user?.email.orEmpty()

    val hasPaymentProof: Boolean
        get() = !paymentProofUrl.isNullOrBlank()

    val isFinalStatus: Boolean
        get() = status == OrderStatus.COMPLETED || status == OrderStatus.CANCELLED

    val canBeDeleted: Boolean
        get() = status == OrderStatus.CANCELLED

    val totalItemQuantity: Int
        get() = items.sumOf { it.quantity }

    fun extractExtraAttributesMap(): Map<String, String> {
        val obj = extraAttributes as? JsonObject ?: return emptyMap()
        val result = linkedMapOf<String, String>()
        for ((key, value) in obj) {
            val cleanKey = key.trim()
            val cleanVal = when (value) {
                is JsonPrimitive -> value.contentOrNull?.trim().orEmpty()
                else -> value.toString().trim()
            }
            if (cleanKey.isNotEmpty() && cleanVal.isNotEmpty()) {
                result[cleanKey] = cleanVal
            }
        }
        return result
    }

    fun extractExtraAttributesDisplay(): List<String> {
        return extractExtraAttributesMap().entries.map { (k, v) -> "$k:$v" }
    }
}

@Serializable
data class CreateOrderItemRequest(
    @SerialName("product_id")
    val productId: Int,
    @SerialName("quantity")
    val quantity: Int
)

@Serializable
data class CreateOrderRequest(
    @SerialName("shipping_address")
    val shippingAddress: String,
    @SerialName("items")
    val items: List<CreateOrderItemRequest>,
    @SerialName("extra_attributes")
    val extraAttributes: Map<String, String>? = null
)

@Serializable
data class UpdateOrderAdminRequest(
    @SerialName("status")
    val status: String,
    @SerialName("extra_attributes")
    val extraAttributes: Map<String, String>? = null
)