package com.example.pelayanankasir.data.repository

import com.example.pelayanankasir.data.model.CancelReasonRequest
import com.example.pelayanankasir.data.model.CreateTransactionRequest
import com.example.pelayanankasir.data.model.SalesTransactionDto
import com.example.pelayanankasir.data.model.UpdateTransactionRequest
import com.example.pelayanankasir.data.network.ApiService

class TransaksiRepository(private val apiService: ApiService) {

    suspend fun getTransactions(
        search: String? = null,
        date: String? = null,
        status: String? = null,
        paymentMethod: String? = null
    ): NetworkResult<List<SalesTransactionDto>> {
        return safeApiCall {
            apiService.getTransactions(
                date = date,
                status = status,
                search = search,
                paymentMethod = paymentMethod
            )
        }
    }

    suspend fun getTransactionById(id: Long): NetworkResult<SalesTransactionDto> {
        return safeApiCall {
            apiService.getTransactionById(id)
        }
    }

    suspend fun createTransaction(request: CreateTransactionRequest): NetworkResult<SalesTransactionDto> {
        return safeApiCall {
            apiService.createTransaction(request)
        }
    }

    suspend fun updateTransaction(
        id: Long,
        request: UpdateTransactionRequest
    ): NetworkResult<SalesTransactionDto> {
        return safeApiCall {
            apiService.updateTransaction(id, request)
        }
    }

    suspend fun cancelTransaction(id: Long, reason: String): NetworkResult<String> {
        return safeUnitApiCall {
            apiService.cancelTransaction(id, CancelReasonRequest(reason = reason))
        }
    }
}