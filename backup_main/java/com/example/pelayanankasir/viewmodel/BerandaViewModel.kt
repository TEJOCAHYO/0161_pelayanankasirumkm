package com.example.pelayanankasir.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pelayanankasir.data.repository.AuthRepository
import com.example.pelayanankasir.data.repository.LaporanRepository
import com.example.pelayanankasir.data.repository.NetworkResult
import com.example.pelayanankasir.data.repository.TutupKasRepository
import com.example.pelayanankasir.util.FormatTanggal
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BerandaUiState(
    val isLoading: Boolean = false,
    val name: String = "",
    val username: String = "",
    val role: String = "Kasir",
    val totalSales: Double = 0.0,
    val transactionCount: Int = 0,
    val totalExpenses: Double = 0.0,
    val isDitutup: Boolean = false,
    val errorMessage: String? = null
) {
    val isPemilik: Boolean
        get() = role.equals("Pemilik", ignoreCase = true)
}

class BerandaViewModel(
    private val authRepository: AuthRepository,
    private val tutupKasRepository: TutupKasRepository,
    private val laporanRepository: LaporanRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(BerandaUiState())
    val uiState: StateFlow<BerandaUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            authRepository.currentUserFlow.collect { user ->
                if (user != null) {
                    _uiState.update {
                        it.copy(
                            name = user.name,
                            username = user.username,
                            role = user.role
                        )
                    }
                }
            }
        }
        loadSummary()
    }

    fun loadSummary() {
        val today = FormatTanggal.todayIso()
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            when (val recapRes = tutupKasRepository.getCashRecap(today)) {
                is NetworkResult.Success -> {
                    val data = recapRes.data
                    _uiState.update {
                        it.copy(
                            totalSales = data.totalSales,
                            transactionCount = data.transactionCount,
                            totalExpenses = data.cashExpenses,
                            isDitutup = data.isDitutup
                        )
                    }
                }
                is NetworkResult.Error -> {
                    _uiState.update { it.copy(errorMessage = recapRes.message) }
                }
            }

            when (val reportRes = laporanRepository.getFinancialReport(today, today)) {
                is NetworkResult.Success -> {
                    val report = reportRes.data
                    _uiState.update {
                        it.copy(
                            totalSales = report.totalSales,
                            transactionCount = report.transactionCount,
                            totalExpenses = report.totalExpenses
                        )
                    }
                }
                is NetworkResult.Error -> Unit
            }

            _uiState.update { it.copy(isLoading = false) }
        }
    }
}