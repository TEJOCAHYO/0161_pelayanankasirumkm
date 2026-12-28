package com.example.pelayanankasir.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pelayanankasir.data.model.ActivityLogDto
import com.example.pelayanankasir.data.model.UserDto
import com.example.pelayanankasir.data.repository.AuthRepository
import com.example.pelayanankasir.data.repository.LaporanRepository
import com.example.pelayanankasir.data.repository.NetworkResult
import com.example.pelayanankasir.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PengaturanUiState(
    val isLoading: Boolean = false,
    val users: List<UserDto> = emptyList(),
    val activityLogs: List<ActivityLogDto> = emptyList(),
    val errorMessage: String? = null,
    val actionMessage: String? = null,
    val isLoggedOut: Boolean = false
)

class PengaturanViewModel(
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository,
    private val laporanRepository: LaporanRepository
) : ViewModel() {

    val currentUser: StateFlow<UserDto?> = authRepository.currentUserFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private val _uiState = MutableStateFlow(PengaturanUiState())
    val uiState: StateFlow<PengaturanUiState> = _uiState.asStateFlow()

    fun loadKasirUsers() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = userRepository.getUsers()) {
                is NetworkResult.Success -> {
                    _uiState.update { it.copy(isLoading = false, users = res.data) }
                }
                is NetworkResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
                }
            }
        }
    }

    fun createKasir(name: String, username: String, password: String) {
        val cleanName = name.trim()
        val cleanUsername = username.trim()
        if (cleanName.isBlank() || cleanUsername.isBlank() || password.length < 8) {
            _uiState.update {
                it.copy(errorMessage = "Nama, username, dan password (min. 8 karakter) wajib diisi")
            }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = userRepository.createKasir(cleanName, cleanUsername, password)) {
                is NetworkResult.Success -> {
                    _uiState.update {
                        it.copy(isLoading = false, actionMessage = "Akun Kasir berhasil dibuat")
                    }
                    loadKasirUsers()
                }
                is NetworkResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
                }
            }
        }
    }

    fun updateKasir(id: Long, name: String, password: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, actionMessage = null) }
            when (val res = userRepository.updateKasir(id, name, password.ifBlank { null })) {
                is NetworkResult.Success -> {
                    _uiState.update { it.copy(isLoading = false, actionMessage = "Akun Kasir diperbarui") }
                    loadKasirUsers()
                }
                is NetworkResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
                }
            }
        }
    }

    fun toggleUserStatus(user: UserDto) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (
                val res = userRepository.updateUserStatus(
                    id = user.id,
                    isActive = !user.isActive
                )
            ) {
                is NetworkResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            actionMessage = if (!user.isActive) "Akun diaktifkan" else "Akun dinonaktifkan"
                        )
                    }
                    loadKasirUsers()
                }
                is NetworkResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
                }
            }
        }
    }

    fun loadActivityLogs() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = laporanRepository.getActivityLogs()) {
                is NetworkResult.Success -> {
                    _uiState.update { it.copy(isLoading = false, activityLogs = res.data) }
                }
                is NetworkResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
                }
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            authRepository.logout()
            _uiState.update { it.copy(isLoading = false, isLoggedOut = true) }
        }
    }

    fun clearMessage() = _uiState.update { it.copy(errorMessage = null, actionMessage = null) }
}