package com.example.pelayanankasir.data.repository

import com.example.pelayanankasir.data.model.CreateExpenseRequest
import com.example.pelayanankasir.data.model.ExpenseDto
import com.example.pelayanankasir.data.model.UpdateExpenseRequest
import com.example.pelayanankasir.data.network.ApiService

class PengeluaranRepository(private val apiService: ApiService) {

    suspend fun getExpenses(
        search: String? = null,
        date: String? = null,
        categoryId: Long? = null
    ): NetworkResult<List<ExpenseDto>> {
        return safeApiCall {
            apiService.getExpenses(
                search = search?.takeIf { it.isNotBlank() },
                date = date?.takeIf { it.isNotBlank() },
                categoryId = categoryId
            )
        }
    }

    suspend fun createExpense(request: CreateExpenseRequest): NetworkResult<ExpenseDto> {
        return safeApiCall { apiService.createExpense(request) }
    }

    suspend fun updateExpense(id: Long, request: UpdateExpenseRequest): NetworkResult<ExpenseDto> {
        return safeApiCall { apiService.updateExpense(id, request) }
    }

    suspend fun cancelExpense(id: Long, reason: String): NetworkResult<String> {
        return safeUnitApiCall {
            apiService.cancelExpense(id)
        }
    }
}