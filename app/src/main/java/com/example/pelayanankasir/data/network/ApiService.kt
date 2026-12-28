package com.example.pelayanankasir.data.network

import com.example.pelayanankasir.data.model.*
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.HTTP
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {

    // ==========================================
    // AUTH
    // ==========================================

    @POST("auth/login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<ApiResponse<AuthData>>

    @POST("auth/register")
    suspend fun register(
        @Body request: RegisterRequest
    ): Response<ApiResponse<AuthData>>

    @POST("auth/refresh")
    suspend fun refreshToken(
        @Body request: RefreshTokenRequest
    ): Response<ApiResponse<AuthData>>

    @GET("auth/profile")
    suspend fun getMe(): Response<ApiResponse<UserDto>>

    @POST("auth/logout")
    suspend fun logout(
        @Body request: RefreshTokenRequest
    ): Response<ApiResponse<Any>>

    // ==========================================
    // USERS
    // ==========================================

    @GET("users")
    suspend fun getUsers(): Response<ApiResponse<List<UserDto>>>

    @GET("users/{id}")
    suspend fun getUserById(
        @Path("id") id: Long
    ): Response<ApiResponse<UserDto>>

    @POST("users")
    suspend fun createUser(
        @Body request: CreateUserRequest
    ): Response<ApiResponse<UserDto>>

    @PUT("users/{id}")
    suspend fun updateUser(
        @Path("id") id: Long,
        @Body request: UpdateUserRequest
    ): Response<ApiResponse<UserDto>>

    @PATCH("users/{id}/status")
    suspend fun updateUserStatus(
        @Path("id") id: Long,
        @Body request: UpdateUserStatusRequest
    ): Response<ApiResponse<UserDto>>

    // ==========================================
    // MENU CATEGORIES
    // ==========================================

    @GET("menu-categories")
    suspend fun getMenuCategories(
        @Query("status") status: String? = null
    ): Response<ApiResponse<List<MenuCategoryDto>>>

    @POST("menu-categories")
    suspend fun createMenuCategory(
        @Body request: MenuCategoryRequest
    ): Response<ApiResponse<MenuCategoryDto>>

    @PUT("menu-categories/{id}")
    suspend fun updateMenuCategory(
        @Path("id") id: Long,
        @Body request: MenuCategoryRequest
    ): Response<ApiResponse<MenuCategoryDto>>

    @DELETE("menu-categories/{id}")
    suspend fun deleteMenuCategory(
        @Path("id") id: Long
    ): Response<ApiResponse<Any>>

    // ==========================================
    // MENUS
    // ==========================================

    @GET("menus")
    suspend fun getMenus(
        @Query("kategori_id") categoryId: Long? = null,
        @Query("search") search: String? = null,
        @Query("status") status: String? = null
    ): Response<ApiResponse<List<MenuDto>>>

    @GET("menus/{id}")
    suspend fun getMenuById(
        @Path("id") id: Long
    ): Response<ApiResponse<MenuDto>>

    @POST("menus")
    suspend fun createMenu(
        @Body request: CreateMenuRequest
    ): Response<ApiResponse<MenuDto>>

    @PUT("menus/{id}")
    suspend fun updateMenu(
        @Path("id") id: Long,
        @Body request: UpdateMenuRequest
    ): Response<ApiResponse<MenuDto>>

    @DELETE("menus/{id}")
    suspend fun deleteMenu(
        @Path("id") id: Long
    ): Response<ApiResponse<Any>>

    // ==========================================
    // SALES TRANSACTIONS
    // ==========================================

    @GET("transactions")
    suspend fun getTransactions(
        @Query("tanggal") date: String? = null,
        @Query("status") status: String? = null,
        @Query("search") search: String? = null,
        @Query("metode_pembayaran") paymentMethod: String? = null
    ): Response<ApiResponse<List<SalesTransactionDto>>>

    @GET("transactions/{id}")
    suspend fun getTransactionById(
        @Path("id") id: Long
    ): Response<ApiResponse<SalesTransactionDto>>

    @POST("transactions")
    suspend fun createTransaction(
        @Body request: CreateTransactionRequest
    ): Response<ApiResponse<SalesTransactionDto>>

    @PUT("transactions/{id}")
    suspend fun updateTransaction(
        @Path("id") id: Long,
        @Body request: UpdateTransactionRequest
    ): Response<ApiResponse<SalesTransactionDto>>

    @HTTP(method = "DELETE", path = "transactions/{id}", hasBody = true)
    suspend fun cancelTransaction(
        @Path("id") id: Long,
        @Body request: CancelReasonRequest
    ): Response<ApiResponse<Any>>

    // ==========================================
    // EXPENSE CATEGORIES
    // ==========================================

    @GET("expense-categories")
    suspend fun getExpenseCategories(
        @Query("status") status: String? = null
    ): Response<ApiResponse<List<ExpenseCategoryDto>>>

    @POST("expense-categories")
    suspend fun createExpenseCategory(
        @Body request: ExpenseCategoryRequest
    ): Response<ApiResponse<ExpenseCategoryDto>>

    @PUT("expense-categories/{id}")
    suspend fun updateExpenseCategory(
        @Path("id") id: Long,
        @Body request: ExpenseCategoryRequest
    ): Response<ApiResponse<ExpenseCategoryDto>>

    @DELETE("expense-categories/{id}")
    suspend fun deleteExpenseCategory(
        @Path("id") id: Long
    ): Response<ApiResponse<Any>>

    // ==========================================
    // EXPENSES
    // ==========================================

    @GET("expenses")
    suspend fun getExpenses(
        @Query("search") search: String?,
        @Query("tanggal") date: String?,
        @Query("category_id") categoryId: Long?
    ): Response<ApiResponse<List<ExpenseDto>>>

    @GET("expenses/{id}")
    suspend fun getExpenseById(
        @Path("id") id: Long
    ): Response<ApiResponse<ExpenseDto>>

    @POST("expenses")
    suspend fun createExpense(
        @Body request: CreateExpenseRequest
    ): Response<ApiResponse<ExpenseDto>>

    @PUT("expenses/{id}")
    suspend fun updateExpense(
        @Path("id") id: Long,
        @Body request: UpdateExpenseRequest
    ): Response<ApiResponse<ExpenseDto>>

    @DELETE("expenses/{id}")
    suspend fun cancelExpense(
        @Path("id") id: Long
    ): Response<ApiResponse<Any>>

    // ==========================================
    // DAILY CASH CLOSING
    // ==========================================

    @GET("cash-closings")
    suspend fun getCashRecap(
        @Query("tanggal") date: String
    ): Response<ApiResponse<CashRecapResponseDto>>

    @POST("cash-closings")
    suspend fun closeCash(
        @Body request: CloseCashRequest
    ): Response<ApiResponse<DailyCashClosingDto>>


    @POST("cash-closings/{id}/reopen")
    suspend fun reopenCash(
        @Path("id") id: Long,
        @Body request: ReopenCashRequest
    ): Response<ApiResponse<DailyCashClosingDto>>

    // ==========================================
    // REPORTS & ACTIVITY LOGS
    // ==========================================

    @GET("reports/summary")
    suspend fun getFinancialReport(
        @Query("from") startDate: String? = null,
        @Query("to") endDate: String? = null
    ): Response<ApiResponse<FinancialReportDto>>

    @GET("activity-logs")
    suspend fun getActivityLogs(
        @Query("start_date") startDate: String? = null,
        @Query("end_date") endDate: String? = null,
        @Query("user_id") userId: Long? = null
    ): Response<ApiResponse<List<ActivityLogDto>>>
}