package com.example.pelayanankasir.data.repository


import com.example.pelayanankasir.data.model.ExpenseCategoryDto
import com.example.pelayanankasir.data.model.ExpenseCategoryRequest
import com.example.pelayanankasir.data.network.ApiService

class KategoriPengeluaranRepository(private val apiService: ApiService) {

    suspend fun getExpenseCategories(): NetworkResult<List<ExpenseCategoryDto>> {
        return safeApiCall { apiService.getExpenseCategories() }
    }

    suspend fun createExpenseCategory(
        name: String,
        description: String?
    ): NetworkResult<ExpenseCategoryDto> {
        return safeApiCall {
            apiService.createExpenseCategory(
                ExpenseCategoryRequest(name = name.trim(), description = description?.trim())
            )
        }
    }

    suspend fun updateExpenseCategory(
        id: Long,
        name: String,
        description: String?
    ): NetworkResult<ExpenseCategoryDto> {
        return safeApiCall {
            apiService.updateExpenseCategory(
                id = id,
                request = ExpenseCategoryRequest(name = name.trim(), description = description?.trim())
            )
        }
    }

    suspend fun deleteExpenseCategory(id: Long): NetworkResult<String> {
        return safeUnitApiCall { apiService.deleteExpenseCategory(id) }
    }
}