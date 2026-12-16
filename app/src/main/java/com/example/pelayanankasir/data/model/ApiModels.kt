package com.example.pelayanankasir.data.model

import com.google.gson.annotations.SerializedName

// ==========================================
// GENERIC API RESPONSE WRAPPER
// ==========================================

data class ApiResponse<T>(
    val success: Boolean = false,
    val message: String = "",
    val data: T? = null
)

// ==========================================
// AUTH & USERS
// ==========================================

data class LoginRequest(
    val username: String,
    val password: String
)

data class RegisterRequest(
    val name: String,
    val username: String,
    val password: String,
    val role: String = "PEMILIK"
)

data class RefreshTokenRequest(
    @SerializedName("refreshToken", alternate = ["refresh_token"])
    val refreshToken: String
)

data class AuthData(
    @SerializedName("user", alternate = ["pengguna"])
    val user: UserDto? = null,
    @SerializedName("accessToken", alternate = ["access_token"])
    val accessToken: String = "",
    @SerializedName("refreshToken", alternate = ["refresh_token"])
    val refreshToken: String = ""
)

data class UserDto(
    val id: Long = 0L,
    @SerializedName("name", alternate = ["nama"])
    val name: String = "",
    val username: String = "",
    @SerializedName("role", alternate = ["peran"])
    val role: String = "KASIR",
    @SerializedName("isActive", alternate = ["aktif", "is_active"])
    val isActive: Boolean = true
) {
    val isPemilik: Boolean
        get() = role.equals("PEMILIK", ignoreCase = true)
}

data class CreateUserRequest(
    @SerializedName("nama") val nama: String,
    @SerializedName("username") val username: String,
    @SerializedName("password") val password: String,
    @SerializedName("peran") val peran: String = "KASIR"
)

