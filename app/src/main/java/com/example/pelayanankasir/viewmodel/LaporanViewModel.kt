package com.example.pelayanankasir.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pelayanankasir.data.model.FinancialReportDto
import com.example.pelayanankasir.data.repository.LaporanRepository
import com.example.pelayanankasir.data.repository.NetworkResult
import com.example.pelayanankasir.util.FormatTanggal
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class PeriodeLaporan(val label: String) {
    HARIAN("Harian"),
    MINGGUAN("Mingguan"),
    BULANAN("Bulanan"),
    KUSTOM("Rentang Tanggal")
}

data class LaporanUiState(
    val isLoading: Boolean = false,
    val periode: PeriodeLaporan = PeriodeLaporan.HARIAN,
    val fromDate: String = FormatTanggal.todayIso(),
    val toDate: String = FormatTanggal.todayIso(),
    val report: FinancialReportDto = FinancialReportDto(),
    val errorMessage: String? = null,
    val exportMessage: String? = null
)

class LaporanViewModel(
    private val laporanRepository: LaporanRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LaporanUiState())
    val uiState: StateFlow<LaporanUiState> = _uiState.asStateFlow()

    init {
        loadReport()
    }

    fun selectPeriode(periode: PeriodeLaporan) {
        val (from, to) = when (periode) {
            PeriodeLaporan.HARIAN -> FormatTanggal.todayIso() to FormatTanggal.todayIso()
            PeriodeLaporan.MINGGUAN -> FormatTanggal.daysAgoIso(6) to FormatTanggal.todayIso()
            PeriodeLaporan.BULANAN -> FormatTanggal.firstDayOfMonthIso() to FormatTanggal.todayIso()
            PeriodeLaporan.KUSTOM -> _uiState.value.fromDate to _uiState.value.toDate
        }
        _uiState.update { it.copy(periode = periode, fromDate = from, toDate = to) }
        if (periode != PeriodeLaporan.KUSTOM) {
            loadReport()
        }
    }

    fun onFromDateChange(date: String) = _uiState.update { it.copy(fromDate = date) }
    fun onToDateChange(date: String) = _uiState.update { it.copy(toDate = date) }

    fun loadReport() {
        val state = _uiState.value
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = laporanRepository.getFinancialReport(state.fromDate, state.toDate)) {
                is NetworkResult.Success -> {
                    _uiState.update { it.copy(isLoading = false, report = res.data) }
                }
                is NetworkResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
                }
            }
        }
    }

    fun setExportMessage(message: String?) {
        _uiState.update { it.copy(exportMessage = message) }
    }
}