package com.example.bikesupport.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

@Serializable
data class CategoryDto(
    @SerialName("id")
    val id: Int = 0,
    @SerialName("name")
    val name: String = "",
    @SerialName("description")
    val description: String? = null,
    @SerialName("extra_attributes")
    val extraAttributes: JsonElement? = null
) {
    /**
     * Mengekstrak daftar nama atribut dinamis dari kolom JSON extra_attributes
     * agar aman dibaca baik berupa JSON Array maupun JSON Object.
     */
    fun extractExtraAttributes(): List<String> {
        return when (val element = extraAttributes) {
            is JsonArray -> element.mapNotNull { item ->
                (item as? JsonPrimitive)?.contentOrNull?.trim()?.takeIf { it.isNotEmpty() }
            }
            is JsonObject -> element.keys.map { it.trim() }.filter { it.isNotEmpty() }
            is JsonPrimitive -> element.contentOrNull
                ?.split(",")
                ?.map { it.trim() }
                ?.filter { it.isNotEmpty() }
                ?: emptyList()
            else -> emptyList()
        }
    }
}

@Serializable
data class CategoryRequest(
    @SerialName("name")
    val name: String,
    @SerialName("description")
    val description: String? = null,
    @SerialName("extra_attributes")
    val extraAttributes: List<String>? = null
)