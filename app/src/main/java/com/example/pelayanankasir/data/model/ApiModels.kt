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
    val sellingPrice: Double,
    @SerializedName("harga_modal")
    val costPrice: Double? = null,
    val status: String = "Tersedia",
    val tersedia: Boolean = true,
    @SerializedName("deskripsi")
    val description: String? = null,
    @SerializedName("foto_path")
    val imagePath: String? = null
)

data class UpdateMenuRequest(
    @SerializedName("kategori_id")
    val categoryId: Long?,
    @SerializedName("nama_menu")
    val name: String,
    @SerializedName("harga")
    val sellingPrice: Double,
    @SerializedName("harga_modal")
    val costPrice: Double? = null,
    val status: String = "Tersedia",
    val tersedia: Boolean = true,
    @SerializedName("deskripsi")
    val description: String? = null,
    @SerializedName("foto_path")
    val imagePath: String? = null
)

// ==========================================
// SALES TRANSACTIONS
// ==========================================

data class CreateTransactionItemRequest(
    @SerializedName("menu_id")
    val menuId: Long,
    @SerializedName("jumlah")
    val quantity: Int,
    @SerializedName("catatan")
    val note: String? = null
)

data class CreateTransactionRequest(
    @SerializedName("jenis_layanan")
    val serviceType: String = "DINE_IN",
    @SerializedName("metode_pembayaran")
    val paymentMethod: String = "TUNAI",
    @SerializedName("diskon")
    val discount: Double = 0.0,
    @SerializedName("jumlah_bayar")
    val amountPaid: Double,
    @SerializedName("catatan")
    val note: String? = null,
    val items: List<CreateTransactionItemRequest>
)

data class UpdateTransactionRequest(
    @SerializedName("jenis_layanan")
    val serviceType: String = "DINE_IN",
    @SerializedName("metode_pembayaran")
    val paymentMethod: String = "TUNAI",
    @SerializedName("diskon")
    val discount: Double = 0.0,
    @SerializedName("jumlah_bayar")
    val amountPaid: Double,
    @SerializedName("catatan")
    val note: String? = null,
    val items: List<CreateTransactionItemRequest>
)

data class TransactionItemDto(
    val id: Long = 0L,
    @SerializedName("menuId", alternate = ["menu_id"])
    val menuId: Long = 0L,
    @SerializedName("menuName", alternate = ["menu_name", "nama_menu", "namaMenu"])
    val menuName: String = "",
    @SerializedName("quantity", alternate = ["jumlah"])
    val quantity: Int = 0,
    @SerializedName("unitPrice", alternate = ["unit_price", "harga_satuan", "hargaSatuan", "harga"])
    val unitPrice: Double = 0.0,
    val subtotal: Double = 0.0,
    @SerializedName("note", alternate = ["catatan"])
    val note: String? = null
)

data class SalesTransactionDto(
    val id: Long = 0L,
    @SerializedName("transactionNumber", alternate = ["transaction_number", "receiptNumber", "receipt_number", "nomor_struk", "kode_transaksi"])
    val transactionNumber: String = "",
    @SerializedName("userId", alternate = ["user_id", "pengguna_id"])
    val userId: Long = 0L,
    @SerializedName("cashierName", alternate = ["cashier_name", "nama_kasir", "namaKasir"])
    val cashierName: String = "",
    @SerializedName("serviceType", alternate = ["service_type", "jenis_layanan"])
    val serviceType: String = "DINE_IN",
    @SerializedName("paymentMethod", alternate = ["payment_method", "metode_pembayaran"])
    val paymentMethod: String = "TUNAI",
    val subtotal: Double = 0.0,
    @SerializedName("discount", alternate = ["diskon"])
    val discount: Double = 0.0,
    @SerializedName("grandTotal", alternate = ["grand_total", "totalAmount", "total_amount", "total_harga", "total"])
    val grandTotal: Double = 0.0,
    @SerializedName("amountPaid", alternate = ["amount_paid", "uang_diterima", "jumlah_bayar"])
    val amountPaid: Double = 0.0,
    @SerializedName("changeAmount", alternate = ["change_amount", "kembalian"])
    val changeAmount: Double = 0.0,
    val status: String = "SELESAI",
    @SerializedName("cancelReason", alternate = ["cancel_reason", "alasan_batal"])
    val cancelReason: String? = null,
    @SerializedName("note", alternate = ["catatan"])
    val note: String? = null,
    @SerializedName("transactionDate", alternate = ["transaction_date", "createdAt", "created_at", "tanggal"])
    val transactionDate: String = "",
    val items: List<TransactionItemDto> = emptyList()
)

data class CancelReasonRequest(
    @SerializedName("alasan_batal", alternate = ["reason", "alasan"])
    val reason: String
)

// ==========================================
// EXPENSE CATEGORIES & EXPENSES
// ==========================================

data class ExpenseCategoryDto(
    val id: Long = 0L,
    @SerializedName("nama_kategori", alternate = ["name", "nama"])
    val name: String = "",
    @SerializedName("deskripsi", alternate = ["description", "keterangan"])
    val description: String? = null,
    @SerializedName("aktif", alternate = ["isActive", "is_active"])
    val isActive: Boolean = true
)

)