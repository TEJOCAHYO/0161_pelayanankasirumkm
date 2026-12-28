package com.example.pelayanankasir.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pelayanankasir.data.model.CloseCashRequest
import com.example.pelayanankasir.data.model.DailyCashClosingDto
import com.example.pelayanankasir.data.repository.NetworkResult
import com.example.pelayanankasir.data.repository.TutupKasRepository
import com.example.pelayanankasir.util.FormatTanggal
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TutupKasUiState(
    val isLoading: Boolean = false,
    val selectedDate: String = FormatTanggal.todayIso(),
    val recap: DailyCashClosingDto = DailyCashClosingDto(),
    val openingCashText: String = "0",
    val actualCashText: String = "",
    val notesText: String = "",
    val errorMessage: String? = null,
    val actionMessage: String? = null
) {
    val openingCash: Double get() = openingCashText.toDoubleOrNull() ?: 0.0
    val calculatedExpectedCash: Double
        get() = openingCash + recap.cashSales - recap.cashExpenses
    val actualCash: Double get() = actualCashText.toDoubleOrNull() ?: 0.0
    val difference: Double get() = actualCash - calculatedExpectedCash
}

class TutupKasViewModel(
    private val tutupKasRepository: TutupKasRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(TutupKasUiState())
    val uiState: StateFlow<TutupKasUiState> = _uiState.asStateFlow()

    init {
        loadRecap(_uiState.value.selectedDate)
    }

    fun loadRecap(date: String) {
        _uiState.update { it.copy(selectedDate = date, isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            when (val res = tutupKasRepository.getCashRecap(date)) {
                is NetworkResult.Success -> {
                    val data = res.data
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            recap = data,
                            openingCashText = if (data.openingCash > 0) data.openingCash.toLong().toString() else it.openingCashText,
                            actualCashText = data.actualCash?.toLong()?.toString() ?: "",
                            notesText = data.notes ?: ""
                        )
                    }
                }
                is NetworkResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
                }
            }
        }
    }

    fun onOpeningCashChange(value: String) = _uiState.update { it.copy(openingCashText = value) }
    fun onActualCashChange(value: String) = _uiState.update { it.copy(actualCashText = value) }
    fun onNotesChange(value: String) = _uiState.update { it.copy(notesText = value) }

    fun submitTutupKas() {
        val state = _uiState.value
        val actual = state.actualCashText.toDoubleOrNull()
        val opening = state.openingCashText.toDoubleOrNull() ?: 0.0

        if (opening < 0.0) {
            _uiState.update { it.copy(errorMessage = "Kas awal tidak boleh negatif.") }
            return
        }
        if (actual == null || actual < 0.0) {
            _uiState.update { it.copy(errorMessage = "Masukkan nominal uang fisik aktual yang valid.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val request = CloseCashRequest(
                closingDate = state.selectedDate,
                openingCash = opening,
                actualCash = actual,
                notes = state.notesText.takeIf { it.isNotBlank() }
            )
            when (val res = tutupKasRepository.closeCash(request)) {
                is NetworkResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            recap = res.data,
                            actionMessage = "Tutup kas tanggal ${state.selectedDate} berhasil disimpan"
                        )
                    }
                }
                is NetworkResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
                }
            }
        }
    }

    // UC-17: Pembukaan kembali kas khusus Pemilik
    fun reopenKas(reason: String) {
        if (reason.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Alasan pembukaan kembali kas wajib diisi.") }
            return
        }
        val id = _uiState.value.recap.id
        if (id == null || id == 0L) {
            _uiState.update { it.copy(errorMessage = "Data tutup kas tidak ditemukan.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = tutupKasRepository.reopenCash(id, reason)) {
                is NetworkResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            recap = res.data,
                            actionMessage = "Kas berhasil dibuka kembali"
                        )
                    }
                }
                is NetworkResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
                }
            }
        }
    }

    fun clearMessage() = _uiState.update { it.copy(errorMessage = null, actionMessage = null) }
}