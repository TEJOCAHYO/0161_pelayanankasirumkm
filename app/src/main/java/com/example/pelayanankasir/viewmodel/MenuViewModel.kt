package com.example.pelayanankasir.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pelayanankasir.data.model.MenuCategoryDto
import com.example.pelayanankasir.data.model.MenuDto
import com.example.pelayanankasir.data.repository.KategoriMenuRepository
import com.example.pelayanankasir.data.repository.MenuRepository
import com.example.pelayanankasir.data.repository.NetworkResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MenuUiState(
    val isLoading: Boolean = false,
    val categories: List<MenuCategoryDto> = emptyList(),
    val menus: List<MenuDto> = emptyList(),
    val searchQuery: String = "",
    val selectedCategoryId: Long? = null,
    val selectedAvailability: String? = null,
    val errorMessage: String? = null,
    val actionMessage: String? = null,
    val isSaveSuccess: Boolean = false
)

class MenuViewModel(
    private val menuRepository: MenuRepository,
    private val kategoriMenuRepository: KategoriMenuRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(MenuUiState())
    val uiState: StateFlow<MenuUiState> = _uiState.asStateFlow()

    init {
        refreshAll()
    }

    fun refreshAll() {
        loadCategories()
        loadMenus()
    }

    fun loadCategories(search: String? = null) {
        viewModelScope.launch {
            when (val res = kategoriMenuRepository.getAll(search)) {
                is NetworkResult.Success -> {
                    _uiState.update { it.copy(categories = res.data) }
                }
                is NetworkResult.Error -> {
                    _uiState.update { it.copy(errorMessage = res.message) }
                }
            }
        }
    }

    fun loadMenus() {
        val state = _uiState.value
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val statusFilter = state.selectedAvailability?.replaceFirstChar { it.uppercase() }
            when (
                val res = menuRepository.getMenus(
                    search = state.searchQuery.takeIf { it.isNotBlank() },
                    categoryId = state.selectedCategoryId,
                    status = statusFilter
                )
            ) {
                is NetworkResult.Success -> {
                    _uiState.update { it.copy(isLoading = false, menus = res.data) }
                }
                is NetworkResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
                }
            }
        }
    }

    fun onSearchChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        loadMenus()
    }

    fun onFilterCategory(categoryId: Long?) {
        _uiState.update { it.copy(selectedCategoryId = categoryId) }
        loadMenus()
    }

    fun onFilterAvailability(availability: String?) {
        _uiState.update { it.copy(selectedAvailability = availability) }
        loadMenus()
    }

    fun saveCategory(id: Long?, name: String, description: String?) {
        if (name.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Nama kategori wajib diisi.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val res = if (id == null || id == 0L) {
                kategoriMenuRepository.create(name.trim(), description?.trim()?.takeIf { it.isNotBlank() })
            } else {
                kategoriMenuRepository.update(id, name.trim(), description?.trim()?.takeIf { it.isNotBlank() })
            }
            when (res) {
                is NetworkResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            actionMessage = "Kategori berhasil disimpan",
                            isSaveSuccess = true
                        )
                    }
                    loadCategories()
                }
                is NetworkResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
                }
            }
        }
    }

    fun deleteCategory(id: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = kategoriMenuRepository.delete(id)) {
                is NetworkResult.Success -> {
                    _uiState.update { it.copy(isLoading = false, actionMessage = "Kategori berhasil dinonaktifkan.") }
                    loadCategories()
                }
                is NetworkResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
                }
            }
        }
    }

    fun saveMenu(
        id: Long?,
        categoryId: Long,
        name: String,
        description: String?,
        sellingPriceText: String,
        costPriceText: String,
        availability: String,
        imagePath: String? = null
    ) {
        val sellingPrice = sellingPriceText.toDoubleOrNull()
        val costPrice = costPriceText.takeIf { it.isNotBlank() }?.toDoubleOrNull()

        if (categoryId <= 0L) {
            _uiState.update { it.copy(errorMessage = "Pilih kategori menu terlebih dahulu.") }
            return
        }
        if (name.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Nama menu wajib diisi.") }
            return
        }
        if (sellingPrice == null || sellingPrice <= 0.0) {
            _uiState.update { it.copy(errorMessage = "Harga jual harus lebih dari Rp0 (REQ-MNU-06).") }
            return
        }
        if (costPrice != null && costPrice < 0.0) {
            _uiState.update { it.copy(errorMessage = "Harga modal tidak boleh negatif.") }
            return
        }

        val statusFormatted = if (availability.equals("habis", ignoreCase = true)) "Habis" else "Tersedia"
        val cleanName = name.trim()
        val cleanDesc = description?.trim()?.takeIf { it.isNotBlank() }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, isSaveSuccess = false) }
            val res = if (id == null || id == 0L) {
                menuRepository.createMenu(
                    categoryId = categoryId,
                    name = cleanName,
                    sellingPrice = sellingPrice,
                    costPrice = costPrice,
                    status = statusFormatted,
                    description = cleanDesc,
                    imagePath = imagePath
                )
            } else {
                menuRepository.updateMenu(
                    id = id,
                    categoryId = categoryId,
                    name = cleanName,
                    sellingPrice = sellingPrice,
                    costPrice = costPrice,
                    status = statusFormatted,
                    description = cleanDesc,
                    imagePath = imagePath
                )
            }
            when (res) {
                is NetworkResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            actionMessage = "Menu berhasil disimpan",
                            isSaveSuccess = true
                        )
                    }
                    loadMenus()
                }
                is NetworkResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
                }
            }
        }
    }

    fun deleteMenu(id: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = menuRepository.deleteMenu(id)) {
                is NetworkResult.Success -> {
                    _uiState.update { it.copy(isLoading = false, actionMessage = "Menu berhasil dinonaktifkan.") }
                    loadMenus()
                }
                is NetworkResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
                }
            }
        }
    }

    fun clearMessage() {
        _uiState.update { it.copy(errorMessage = null, actionMessage = null, isSaveSuccess = false) }
    }
}