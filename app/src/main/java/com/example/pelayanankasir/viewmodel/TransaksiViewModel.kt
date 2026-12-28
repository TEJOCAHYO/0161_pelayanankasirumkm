package com.example.pelayanankasir.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pelayanankasir.data.model.CreateTransactionItemRequest
import com.example.pelayanankasir.data.model.CreateTransactionRequest
import com.example.pelayanankasir.data.model.MenuDto
import com.example.pelayanankasir.data.model.SalesTransactionDto
import com.example.pelayanankasir.data.repository.MenuRepository
import com.example.pelayanankasir.data.repository.NetworkResult
import com.example.pelayanankasir.data.repository.TransaksiRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CartItem(
    val menu: MenuDto,
    val quantity: Int = 1,
    val note: String = ""
) {
    val subtotal: Double get() = menu.sellingPrice * quantity
}

data class TransaksiUiState(
    val isLoading: Boolean = false,
    val availableMenus: List<MenuDto> = emptyList(),
    val cart: List<CartItem> = emptyList(),
    val serviceType: String = "Makan di Tempat",
    val paymentMethod: String = "Tunai",
    val discountText: String = "",
    val amountPaidText: String = "",
    val transactions: List<SalesTransactionDto> = emptyList(),
    val selectedTransaction: SalesTransactionDto? = null,
    val lastCreatedTransaction: SalesTransactionDto? = null,
    val searchQuery: String = "",
    val filterPayment: String? = null,
    val errorMessage: String? = null,
    val actionMessage: String? = null
) {
    val subtotal: Double get() = cart.sumOf { it.subtotal }
    val discount: Double get() = discountText.toDoubleOrNull() ?: 0.0
    val grandTotal: Double get() = (subtotal - discount).coerceAtLeast(0.0)
    val amountPaid: Double
        get() = if (paymentMethod == "Tunai") {
            amountPaidText.toDoubleOrNull() ?: 0.0
        } else {
            grandTotal
        }
    val changeAmount: Double
        get() = if (paymentMethod == "Tunai") {
            (amountPaid - grandTotal).coerceAtLeast(0.0)
        } else {
            0.0
        }
}

class TransaksiViewModel(
    private val transaksiRepository: TransaksiRepository,
    private val menuRepository: MenuRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(TransaksiUiState())
    val uiState: StateFlow<TransaksiUiState> = _uiState.asStateFlow()

    fun loadAvailableMenus() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = menuRepository.getMenus(status = "Tersedia")) {
                is NetworkResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            availableMenus = res.data.filter { menu -> menu.isTersedia }
                        )
                    }
                }
                is NetworkResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
                }
            }
        }
    }

    fun addToCart(menu: MenuDto) {
        _uiState.update { state ->
            val existing = state.cart.find { it.menu.id == menu.id }
            val updatedCart = if (existing != null) {
                state.cart.map {
                    if (it.menu.id == menu.id) it.copy(quantity = it.quantity + 1) else it
                }
            } else {
                state.cart + CartItem(menu = menu, quantity = 1)
            }
            state.copy(cart = updatedCart, errorMessage = null)
        }
    }

    fun updateCartQuantity(menuId: Long, delta: Int) {
        _uiState.update { state ->
            val updatedCart = state.cart.mapNotNull { item ->
                if (item.menu.id == menuId) {
                    val newQty = item.quantity + delta
                    if (newQty > 0) item.copy(quantity = newQty) else null
                } else {
                    item
                }
            }
            state.copy(cart = updatedCart)
        }
    }

    fun updateItemNote(menuId: Long, note: String) {
        _uiState.update { state ->
            state.copy(
                cart = state.cart.map {
                    if (it.menu.id == menuId) it.copy(note = note) else it
                }
            )
        }
    }

    fun setServiceType(type: String) = _uiState.update { it.copy(serviceType = type) }
    fun setPaymentMethod(method: String) = _uiState.update { it.copy(paymentMethod = method) }
    fun setDiscountText(value: String) = _uiState.update { it.copy(discountText = value) }
    fun setAmountPaidText(value: String) = _uiState.update { it.copy(amountPaidText = value) }

    fun submitTransaction() {
        val state = _uiState.value
        if (state.cart.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Keranjang pesanan masih kosong.") }
            return
        }
        if (state.paymentMethod == "Tunai" && state.amountPaid < state.grandTotal) {
            _uiState.update {
                it.copy(errorMessage = "Uang tunai yang diterima kurang dari total tagihan.")
            }
            return
        }

        val apiServiceType = when (state.serviceType) {
            "Bungkus" -> "TAKE_AWAY"
            else -> "DINE_IN"
        }
        val apiPaymentMethod = when (state.paymentMethod.uppercase()) {
            "QRIS" -> "QRIS"
            "TRANSFER" -> "TRANSFER"
            else -> "TUNAI"
        }

        val request = CreateTransactionRequest(
            serviceType = apiServiceType,
            paymentMethod = apiPaymentMethod,
            discount = state.discount,
            amountPaid = state.amountPaid,
            items = state.cart.map { item ->
                CreateTransactionItemRequest(
                    menuId = item.menu.id,
                    quantity = item.quantity,
                    note = item.note.trim().takeIf { it.isNotEmpty() }
                )
            }
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = transaksiRepository.createTransaction(request)) {
                is NetworkResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            cart = emptyList(),
                            discountText = "",
                            amountPaidText = "",
                            lastCreatedTransaction = res.data,
                            actionMessage = "Transaksi berhasil disimpan."
                        )
                    }
                }
                is NetworkResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
                }
            }
        }
    }

    fun loadTransactions() {
        val state = _uiState.value
        val apiPaymentFilter = when (state.filterPayment?.uppercase()) {
            "TUNAI" -> "TUNAI"
            "QRIS" -> "QRIS"
            "TRANSFER" -> "TRANSFER"
            else -> null
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (
                val res = transaksiRepository.getTransactions(
                    search = state.searchQuery.takeIf { it.isNotBlank() },
                    paymentMethod = apiPaymentFilter
                )
            ) {
                is NetworkResult.Success -> {
                    _uiState.update { it.copy(isLoading = false, transactions = res.data) }
                }
                is NetworkResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
                }
            }
        }
    }

    fun onSearchTransactions(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        loadTransactions()
    }

    fun onFilterPayment(method: String?) {
        _uiState.update { it.copy(filterPayment = method) }
        loadTransactions()
    }

    fun loadTransactionDetail(id: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = transaksiRepository.getTransactionById(id)) {
                is NetworkResult.Success -> {
                    _uiState.update { it.copy(isLoading = false, selectedTransaction = res.data) }
                }
                is NetworkResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
                }
            }
        }
    }

    fun cancelTransaction(id: Long, reason: String) {
        if (reason.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Alasan pembatalan wajib diisi.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = transaksiRepository.cancelTransaction(id, reason.trim())) {
                is NetworkResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            actionMessage = "Transaksi berhasil dibatalkan."
                        )
                    }
                    loadTransactionDetail(id)
                    loadTransactions()
                }
                is NetworkResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
                }
            }
        }
    }

    fun clearMessage() {
        _uiState.update {
            it.copy(
                errorMessage = null,
                actionMessage = null,
                lastCreatedTransaction = null
            )
        }
    }
}