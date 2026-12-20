package com.example.bikesupport.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

@Serializable
data class StockMovementProductDto(
    @SerialName("id")
    val id: Int = 0,
    @SerialName("name")
    val name: String = "",
    @SerialName("stock")
    val stock: Int = 0,
    @SerialName("min_stock")
    val minStock: Int = 5,
    @SerialName("image_url")
    val imageUrl: String? = null
) {
    val isLowStock: Boolean
        get() = stock <= minStock
}

@Serializable
data class StockMovementDto(
    @SerialName("id")
    val id: Int = 0,
    @SerialName("product_id")
    val productId: Int = 0,
    @SerialName("type")
    val type: String = "MASUK",
    @SerialName("quantity")
    val quantity: Int = 0,
    @SerialName("notes")
    val notes: String? = null,
    @SerialName("extra_attributes")
    val extraAttributes: JsonElement? = null,
    @SerialName("created_at")
    val createdAtSnake: String? = null,
    @SerialName("createdAt")
    val createdAtCamel: String? = null,
    @SerialName("product")
    val product: StockMovementProductDto? = null
) {
    val createdAt: String?
        get() = createdAtSnake ?: createdAtCamel

    val productName: String
        get() = product?.name.orEmpty().ifBlank { "Produk #$productId" }

    val isIncoming: Boolean
        get() = type.equals("MASUK", ignoreCase = true)

    val isOrderLinked: Boolean
        get() {
            val obj = extraAttributes as? JsonObject ?: return false
            val orderIdVal = (obj["order_id"] as? JsonPrimitive)?.contentOrNull
            return !orderIdVal.isNullOrBlank()
        }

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
        return extractExtraAttributesMap().entries.map { (k, v) -> "$k: $v" }
    }
}

@Serializable
data class CreateStockMovementRequest(
    @SerialName("product_id")
    val productId: Int,
    @SerialName("type")
    val type: String,
    @SerialName("quantity")
    val quantity: Int,
    @SerialName("notes")
    val notes: String? = null,
    @SerialName("extra_attributes")
    val extraAttributes: Map<String, String>? = null
)

@Serializable
data class UpdateStockMovementRequest(
    @SerialName("type")
    val type: String,
    @SerialName("quantity")
    val quantity: Int,
    @SerialName("notes")
    val notes: String? = null,
    @SerialName("extra_attributes")
    val extraAttributes: Map<String, String>? = null
)