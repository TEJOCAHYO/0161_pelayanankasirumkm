package com.example.pelayanankasir.data.repository

import com.example.pelayanankasir.data.model.ActivityLogDto
import com.example.pelayanankasir.data.model.FinancialReportDto
import com.example.pelayanankasir.data.network.ApiService

class LaporanRepository(private val apiService: ApiService) {

    suspend fun getFinancialReport(
        fromDate: String,
        toDate: String
    ): NetworkResult<FinancialReportDto> {
        return safeApiCall { apiService.getFinancialReport(fromDate, toDate) }
    }

    suspend fun getActivityLogs(): NetworkResult<List<ActivityLogDto>> {
        return safeApiCall { apiService.getActivityLogs() }
    }
}