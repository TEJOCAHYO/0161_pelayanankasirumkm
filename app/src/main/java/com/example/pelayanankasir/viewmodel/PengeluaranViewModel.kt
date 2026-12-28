package com.example.pelayanankasir.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pelayanankasir.data.model.CreateExpenseRequest
import com.example.pelayanankasir.data.model.ExpenseCategoryDto
import com.example.pelayanankasir.data.model.ExpenseDto
import com.example.pelayanankasir.data.model.UpdateExpenseRequest
import com.example.pelayanankasir.data.repository.KategoriPengeluaranRepository
import com.example.pelayanankasir.data.repository.NetworkResult
import com.example.pelayanankasir.data.repository.PengeluaranRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PengeluaranUiState(
    val isLoading: Boolean = false,
    val expenses: List<ExpenseDto> = emptyList(),
    val categories: List<ExpenseCategoryDto> = emptyList(),
    val searchQuery: String = "",
    val filterDate: String? = null,
    val filterCategoryId: Long? = null,
    val errorMessage: String? = null,
    val actionMessage: String? = null,
    val isSaveSuccess: Boolean = false
)

class PengeluaranViewModel(
    private val pengeluaranRepository: PengeluaranRepository,
    private val kategoriPengeluaranRepository: KategoriPengeluaranRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PengeluaranUiState())
    val uiState: StateFlow<PengeluaranUiState> = _uiState.asStateFlow()

    fun refreshAll() {
        loadCategories()
        loadExpenses()
    }

    fun loadCategories() {
        viewModelScope.launch {
            when (val res = kategoriPengeluaranRepository.getExpenseCategories()) {
                is NetworkResult.Success -> _uiState.update { it.copy(categories = res.data) }
                is NetworkResult.Error -> _uiState.update { it.copy(errorMessage = res.message) }
            }
        }
    }

    fun loadExpenses() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = pengeluaranRepository.getExpenses(
                search = _uiState.value.searchQuery.takeIf { it.isNotBlank() },
                date = _uiState.value.filterDate,
                categoryId = _uiState.value.filterCategoryId
            )
            when (result) {
                is NetworkResult.Success -> _uiState.update {
                    it.copy(isLoading = false, expenses = result.data)
                }
                is NetworkResult.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = result.message)
                }
            }
        }
    }

    fun onSearchChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        loadExpenses()
    }

    fun saveExpense(
        id: Long?,
        categoryId: Long,
        expenseDate: String,
        amountText: String,
        fundingSource: String,
        description: String,
        supplier: String?,
        receiptFilePath: String?
    ) {
        val amount = amountText.toDoubleOrNull() ?: 0.0
        if (categoryId <= 0L) {
            _uiState.update { it.copy(errorMessage = "Pilih kategori pengeluaran terlebih dahulu.") }
            return
        }
        if (amount <= 0.0) {
            _uiState.update { it.copy(errorMessage = "Nominal pengeluaran harus lebih dari 0.") }
            return
        }
        if (description.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Keterangan pengeluaran wajib diisi.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, isSaveSuccess = false) }
            val result = if (id == null) {
                pengeluaranRepository.createExpense(
                    CreateExpenseRequest(
                        categoryId = categoryId,
                        expenseDate = expenseDate,
                        amount = amount,
                        fundingSource = fundingSource,
                        description = description.trim(),
                        supplier = supplier?.trim()?.takeIf { it.isNotEmpty() },
                        receiptFilePath = receiptFilePath
                    )
                )
            } else {
                pengeluaranRepository.updateExpense(
                    id = id,
                    request = UpdateExpenseRequest(
                        categoryId = categoryId,
                        expenseDate = expenseDate,
                        amount = amount,
                        fundingSource = fundingSource,
                        description = description.trim(),
                        supplier = supplier?.trim()?.takeIf { it.isNotEmpty() },
                        receiptFilePath = receiptFilePath
                    )
                )
            }

            when (result) {
                is NetworkResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isSaveSuccess = true,
                            actionMessage = "Catatan pengeluaran berhasil disimpan."
                        )
                    }
                    loadExpenses()
                }
                is NetworkResult.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = result.message)
                }
            }
        }
    }

    fun cancelExpense(id: Long, reason: String) {
        if (reason.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Alasan pembatalan wajib diisi.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = pengeluaranRepository.cancelExpense(id, reason)) {
                is NetworkResult.Success -> {
                    _uiState.update {
                        it.copy(isLoading = false, actionMessage = "Pengeluaran berhasil dibatalkan.")
                    }
                    loadExpenses()
                }
                is NetworkResult.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = res.message)
                }
            }
        }
    }

    fun saveCategory(id: Long?, name: String, description: String?) {
        if (name.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Nama kategori wajib diisi.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val res = if (id == null) {
                kategoriPengeluaranRepository.createExpenseCategory(name, description)
            } else {
                kategoriPengeluaranRepository.updateExpenseCategory(id, name, description)
            }
            when (res) {
                is NetworkResult.Success -> {
                    _uiState.update {
                        it.copy(isLoading = false, actionMessage = "Kategori pengeluaran disimpan.")
                    }
                    loadCategories()
                }
                is NetworkResult.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = res.message)
                }
            }
        }
    }

    fun deleteCategory(id: Long) {
        viewModelScope.launch {
            when (val res = kategoriPengeluaranRepository.deleteExpenseCategory(id)) {
                is NetworkResult.Success -> {
                    _uiState.update { it.copy(actionMessage = "Kategori dihapus.") }
                    loadCategories()
                }
                is NetworkResult.Error -> _uiState.update { it.copy(errorMessage = res.message) }
            }
        }
    }

    fun clearMessage() {
        _uiState.update {
            it.copy(errorMessage = null, actionMessage = null, isSaveSuccess = false)
        }
    }
}