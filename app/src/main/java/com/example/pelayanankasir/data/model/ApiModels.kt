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

data class UpdateUserStatusRequest(
    @SerializedName("isActive", alternate = ["aktif", "is_active"])
    val isActive: Boolean
)

// ==========================================
// MENU CATEGORIES
// ==========================================

data class MenuCategoryDto(
    val id: Long = 0L,
    @SerializedName("nama_kategori", alternate = ["name", "namaKategori", "nama"])
    val name: String = "",
    @SerializedName("deskripsi", alternate = ["description", "keterangan"])
    val description: String? = null,
    @SerializedName("aktif", alternate = ["isActive", "is_active"])
    val isActive: Boolean = true
)

data class MenuCategoryRequest(
    @SerializedName("nama_kategori")
    val name: String,
    @SerializedName("deskripsi")
    val description: String? = null
)

// ==========================================
// MENUS
// ==========================================

data class MenuDto(
    val id: Long = 0L,
    @SerializedName("kategori_id", alternate = ["categoryId", "category_id", "kategoriId"])
    val categoryId: Long? = null,
    @SerializedName("nama_kategori", alternate = ["categoryName", "category_name", "namaKategori"])
    val categoryName: String = "",
    @SerializedName("nama_menu", alternate = ["name", "namaMenu", "nama"])
    val name: String = "",
    @SerializedName("harga", alternate = ["sellingPrice", "selling_price", "price", "harga_jual"])
    val sellingPrice: Double = 0.0,
    @SerializedName("harga_modal", alternate = ["costPrice", "cost_price"])
    val costPrice: Double? = null,
    @SerializedName("stok", alternate = ["stock"])
    val stock: Int = 0,
    val status: String = "Tersedia",
    @SerializedName("deskripsi", alternate = ["description"])
    val description: String? = null,
    @SerializedName("foto_path", alternate = ["imagePath", "image_path", "imageUrl", "image_url", "foto_url", "gambar"])
    val imagePath: String? = null,
    @SerializedName("tersedia", alternate = ["isAvailable", "is_available", "aktif"])
    val isAvailable: Boolean = true
) {
    val isTersedia: Boolean
        get() = isAvailable
}

data class CreateMenuRequest(
    @SerializedName("kategori_id")
    val categoryId: Long?,
    @SerializedName("nama_menu")
    val name: String,
    @SerializedName("harga")
   