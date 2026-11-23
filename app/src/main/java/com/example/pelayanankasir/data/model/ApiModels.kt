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

