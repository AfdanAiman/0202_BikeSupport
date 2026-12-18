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
    fun extractExtraAttributesMap(): Map<String, String> {
        return when (val element = extraAttributes) {
            is JsonObject -> element.entries.mapNotNull { (key, value) ->
                val cleanKey = key.trim()
                if (cleanKey.isEmpty()) return@mapNotNull null
                val cleanVal = (value as? JsonPrimitive)?.contentOrNull?.trim().orEmpty()
                cleanKey to cleanVal
            }.toMap()
            is JsonArray -> element.mapNotNull { item ->
                val text = (item as? JsonPrimitive)?.contentOrNull?.trim()
                if (text.isNullOrEmpty()) null else text to ""
            }.toMap()
            else -> emptyMap()
        }
    }

    fun extractExtraAttributes(): List<String> {
        return extractExtraAttributesMap().map { (k, v) ->
            if (v.isNotEmpty()) "$k: $v" else k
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
    val extraAttributes: Map<String, String>? = null
)