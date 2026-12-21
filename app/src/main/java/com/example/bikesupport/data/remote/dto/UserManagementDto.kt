package com.example.bikesupport.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

object UserRole {
    const val ADMIN = "Admin"
    const val CUSTOMER = "Customer"

    val ALL = listOf(ADMIN, CUSTOMER)
}

object UserStatus {
    const val ACTIVE = "Aktif"
    const val INACTIVE = "Nonaktif"

    val ALL = listOf(ACTIVE, INACTIVE)
}

@Serializable
data class UserAccountDto(
    @SerialName("id")
    val id: Int = 0,
    @SerialName("name")
    val name: String = "",
    @SerialName("email")
    val email: String = "",
    @SerialName("role")
    val role: String = UserRole.CUSTOMER,
    @SerialName("status")
    val status: String = UserStatus.ACTIVE
) {
    val isAdmin: Boolean
        get() = role.equals(UserRole.ADMIN, ignoreCase = true)

    val isActive: Boolean
        get() = status.equals(UserStatus.ACTIVE, ignoreCase = true)
}

@Serializable
data class CreateUserRequest(
    @SerialName("name")
    val name: String,
    @SerialName("email")
    val email: String,
    @SerialName("password")
    val password: String,
    @SerialName("role")
    val role: String = UserRole.ADMIN,
    @SerialName("status")
    val status: String = UserStatus.ACTIVE
)

@Serializable
data class UpdateUserRequest(
    @SerialName("name")
    val name: String,
    @SerialName("email")
    val email: String,
    @SerialName("role")
    val role: String,
    @SerialName("status")
    val status: String,
    // Kirim string kosong "" saat sandi tidak diubah agar dilewati oleh backend
    @SerialName("password")
    val password: String = ""
)

@Serializable
data class UpdateUserStatusRequest(
    @SerialName("status")
    val status: String
)