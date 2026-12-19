package com.example.bikesupport.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ProductCategoryDto(
    @SerialName("id")
    val id: Int = 0,
    @SerialName("name")
    val name: String = "",
    @SerialName("description")
    val description: String? = null
)

@Serializable
data class ProductAttributeDto(
    @SerialName("id")
    val id: Int = 0,
    @SerialName("attribute_key")
    val attributeKey: String = "",
    @SerialName("attribute_value")
    val attributeValue: String = ""
)

@Serializable
data class ProductAttributeRequest(
    @SerialName("attribute_key")
    val attributeKey: String,
    @SerialName("attribute_value")
    val attributeValue: String
)

@Serializable
data class ProductDto(
    @SerialName("id")
    val id: Int = 0,
    @SerialName("category_id")
    val categoryId: Int = 0,
    @SerialName("name")
    val name: String = "",
    @SerialName("description")
    val description: String? = null,
    @SerialName("price")
    val price: Double = 0.0,
    @SerialName("stock")
    val stock: Int = 0,
    @SerialName("min_stock")
    val minStock: Int = 5,
    @SerialName("image_url")
    val imageUrl: String? = null,
    @SerialName("category")
    val category: ProductCategoryDto? = null,
    @SerialName("attributes")
    val attributes: List<ProductAttributeDto> = emptyList()
) {
    val isLowStock: Boolean
        get() = stock <= minStock

    val categoryName: String
        get() = category?.name.orEmpty()
}