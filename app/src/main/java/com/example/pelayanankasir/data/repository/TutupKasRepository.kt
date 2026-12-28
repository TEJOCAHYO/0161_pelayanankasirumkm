package com.example.pelayanankasir.data.repository

import com.example.pelayanankasir.data.model.CloseCashRequest
import com.example.pelayanankasir.data.model.DailyCashClosingDto
import com.example.pelayanankasir.data.model.ReopenCashRequest
import com.example.pelayanankasir.data.network.ApiService

class TutupKasRepository(private val apiService: ApiService) {

    suspend fun getCashRecap(date: String): NetworkResult<DailyCashClosingDto> {
        return when (val res = safeApiCall { apiService.getCashRecap(date) }) {
            is NetworkResult.Success -> {
                val raw = res.data
                val tutup = raw.tutup_kas
                val sum = raw.ringkasan
                val dto = DailyCashClosingDto(
                    id = tutup?.id,
                    date = raw.tanggal.ifBlank { date },
                    openingCash = tutup?.openingCash ?: 0.0,
                    totalSales = sum?.total_penjualan ?: tutup?.totalSales ?: 0.0,
                    cashSales = sum?.penjualan_tunai ?: 0.0,
                    nonCashSales = (sum?.penjualan_transfer ?: 0.0) + (sum?.penjualan_qris ?: 0.0),
                    cashExpenses = sum?.pengeluaran_tunai ?: 0.0,
                    expectedCash = tutup?.expectedCash ?: 0.0,
                    actualCash = tutup?.actualCash,
                    difference = tutup?.difference,
                    transactionCount = sum?.jumlah_transaksi ?: 0,
                    status = tutup?.status ?: "TERBUKA",
                    notes = tutup?.notes
                )
                NetworkResult.Success(dto)
            }
            is NetworkResult.Error -> res
        }
    }

    suspend fun closeCash(request: CloseCashRequest): NetworkResult<DailyCashClosingDto> {
        return safeApiCall { apiService.closeCash(request) }
    }

    suspend fun reopenCash(id: Long, reason: String): NetworkResult<DailyCashClosingDto> {
        return safeApiCall {
            apiService.reopenCash(id, ReopenCashRequest(alasanBukaKembali = reason.trim()))
        }
    }
}