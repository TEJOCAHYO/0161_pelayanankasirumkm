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

data class ExpenseCategoryRequest(
    @SerializedName("nama_kategori")
    val name: String,
    @SerializedName("deskripsi")
    val description: String? = null
)

data class ExpenseDto(
    val id: Long = 0L,
    @SerializedName("nomor_pengeluaran", alternate = ["expenseNumber", "expense_number"])
    val expenseNumber: String = "",
    @SerializedName("kategori_id", alternate = ["categoryId", "category_id"])
    val categoryId: Long? = null,
    @SerializedName("nama_kategori", alternate = ["categoryName", "category_name", "kategori"])
    val categoryName: String = "",
    @SerializedName("nama_pencatat", alternate = ["userName", "user_name", "nama_pengguna"])
    val userName: String = "",
    @SerializedName("tanggal", alternate = ["expenseDate", "expense_date"])
    val expenseDate: String = "",
    @SerializedName("jumlah", alternate = ["amount", "nominal"])
    val amount: Double = 0.0,
    @SerializedName("sumber_dana", alternate = ["fundingSource", "funding_source"])
    val fundingSource: String = "KAS_TUNAI",
    @SerializedName("keterangan", alternate = ["description", "title", "nama_pengeluaran", "judul"])
    val description: String = "",
    @SerializedName("pemasok", alternate = ["supplier"])
    val supplier: String? = null,
    @SerializedName("bukti_foto_path", alternate = ["receiptFilePath", "receipt_file_path", "bukti_nota"])
    val receiptFilePath: String? = null,
    val status: String = "AKTIF",
    @SerializedName("created_at", alternate = ["createdAt"])
    val createdAt: String = ""
)

data class CreateExpenseRequest(
    @SerializedName("kategori_id")
    val categoryId: Long?,
    @SerializedName("tanggal")
    val expenseDate: String,
    @SerializedName("jumlah")
    val amount: Double,
    @SerializedName("sumber_dana")
    val fundingSource: String,
    @SerializedName("keterangan")
    val description: String,
    @SerializedName("pemasok")
    val supplier: String? = null,
    @SerializedName("bukti_foto_path")
    val receiptFilePath: String? = null
)

data class UpdateExpenseRequest(
    @SerializedName("kategori_id")
    val categoryId: Long?,
    @SerializedName("tanggal")
    val expenseDate: String,
    @SerializedName("jumlah")
    val amount: Double,
    @SerializedName("sumber_dana")
    val fundingSource: String,
    @SerializedName("keterangan")
    val description: String,
    @SerializedName("pemasok")
    val supplier: String? = null,
    @SerializedName("bukti_foto_path")
    val receiptFilePath: String? = null
)

// ==========================================
// DAILY CASH CLOSING
// ==========================================

data class CloseCashRequest(
    @SerializedName("tanggal")
    val closingDate: String,
    @SerializedName("saldo_awal")
    val openingCash: Double,
    @SerializedName("uang_fisik")
    val actualCash: Double,
    @SerializedName("catatan")
    val notes: String? = null
)

data class ReopenCashRequest(
    @SerializedName("alasan_buka_kembali")
    val alasanBukaKembali: String
)

data class CashRecapSummaryDto(
    val jumlah_transaksi: Int = 0,
    val total_penjualan: Double = 0.0,
    val penjualan_tunai: Double = 0.0,
    val penjualan_transfer: Double = 0.0,
    val penjualan_qris: Double = 0.0,
    val total_pengeluaran: Double = 0.0,
    val pengeluaran_tunai: Double = 0.0
)

data class CashRecapResponseDto(
    val tanggal: String = "",
    val tutup_kas: DailyCashClosingDto? = null,
    val ringkasan: CashRecapSummaryDto? = null
)

data class DailyCashClosingDto(
    val id: Long? = null,
    @SerializedName("date", alternate = ["closing_date", "tanggal"])
    val date: String = "",
    @SerializedName("openingCash", alternate = ["opening_cash", "openingBalance", "opening_balance", "saldo_awal"])
    val openingCash: Double = 0.0,
    @SerializedName("totalSales", alternate = ["total_sales", "total_penjualan"])
    val totalSales: Double = 0.0,
    @SerializedName("cashSales", alternate = ["cash_sales", "totalCashSales", "total_cash_sales", "penjualan_tunai"])
    val cashSales: Double = 0.0,
    @SerializedName("nonCashSales", alternate = ["non_cash_sales", "totalNonCashSales", "total_non_cash_sales"])
    val nonCashSales: Double = 0.0,
    @SerializedName("cashExpenses", alternate = ["cash_expenses", "totalExpenses", "total_expenses", "pengeluaran_tunai", "total_pengeluaran"])
    val cashExpenses: Double = 0.0,
    @SerializedName("expectedCash", alternate = ["expected_cash", "systemBalance", "system_balance", "saldo_akhir", "saldo_sistem"])
    val expectedCash: Double = 0.0,
    @SerializedName("actualCash", alternate = ["actual_cash", "uang_fisik", "uang_fisik_aktual"])
    val actualCash: Double? = null,
    @SerializedName("difference", alternate = ["selisih"])
    val difference: Double? = null,
    @SerializedName("transactionCount", alternate = ["transaction_count", "jumlah_transaksi"])
    val transactionCount: Int = 0,
    val status: String = "TERBUKA",
    @SerializedName("notes", alternate = ["note", "catatan"])
    val notes: String? = null
) {
    val isDitutup: Boolean
        get() = status.equals("DITUTUP", ignoreCase = true) ||
                status.equals("CLOSED", ignoreCase = true)
}

// ==========================================
// FINANCIAL REPORTS & ACTIVITY LOGS
// ==========================================

data class DailyReportItemDto(
    val date: String = "",
    @SerializedName("totalSales", alternate = ["total_sales"])
    val totalSales: Double = 0.0,
    @SerializedName("totalExpenses", alternate = ["total_expenses"])
    val totalExpenses: Double = 0.0,
    @SerializedName("netProfit", alternate = ["net_profit"])
    val netProfit: Double = 0.0
)

data class TopMenuDto(
    @SerializedName("menuName", alternate = ["menu_name", "nama_menu"])
    val menuName: String = "",
    @SerializedName("totalQty", alternate = ["total_qty", "total_terjual", "jumlah_terjual"])
    val totalQty: Int = 0,
    @SerializedName("totalRevenue", alternate = ["total_revenue", "total_pendapatan", "omzet"])
    val totalRevenue: Double = 0.0
)

data class FinancialReportDto(
    val from: String = "",
    val to: String = "",
    @SerializedName("totalSales", alternate = ["total_sales", "total_penjualan", "totalRevenue", "total_revenue"])
    val totalSales: Double = 0.0,
    @SerializedName("cashSales", alternate = ["cash_sales", "penjualan_tunai"])
    val cashSales: Double = 0.0,
    @SerializedName("nonCashSales", alternate = ["non_cash_sales", "penjualan_non_tunai"])
    val nonCashSales: Double = 0.0,
    @SerializedName("totalExpenses", alternate = ["total_expenses", "total_pengeluaran"])
    val totalExpenses: Double = 0.0,
    @SerializedName("netProfit", alternate = ["net_profit", "laba_rugi", "laba_bersih"])
    val netProfit: Double = 0.0,
    @SerializedName("transactionCount", alternate = ["transaction_count", "jumlah_transaksi"])
    val transactionCount: Int = 0,
    @SerializedName("dailyBreakdown", alternate = ["daily_breakdown"])
    val dailyBreakdown: List<DailyReportItemDto> = emptyList(),
    @SerializedName("topMenus", alternate = ["top_menus", "menu_terlaris"])
    val topMenus: List<TopMenuDto> = emptyList()
)

data class ActivityLogDto(
    val id: Long = 0L,
    @SerializedName("userId", alternate = ["user_id", "pengguna_id"])
    val userId: Long = 0L,
    @SerializedName("userName", alternate = ["user_name", "nama_pengguna", "nama"])
    val userName: String = "",
    @SerializedName("actionType", alternate = ["action_type", "action", "aksi", "aktivitas"])
    val actionType: String = "",
    @SerializedName("entityName", alternate = ["entity_name", "entitas"])
    val entityName: String = "",
    @SerializedName("entityId", alternate = ["entity_id"])
    val entityId: Long = 0L,
    @SerializedName("description", alternate = ["deskripsi", "keterangan"])
    val description: String = "",
    @SerializedName("createdAt", alternate = ["created_at", "tanggal"])
    val createdAt: String = ""
)