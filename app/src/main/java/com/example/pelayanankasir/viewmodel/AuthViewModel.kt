package com.example.pelayanankasir.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pelayanankasir.data.model.UserDto
import com.example.pelayanankasir.data.repository.AuthRepository
import com.example.pelayanankasir.data.repository.NetworkResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class UserSessionState(
    val user: UserDto? = null,
    val isLoggedIn: Boolean = false,
    val isPemilik: Boolean = false
)

data class AuthUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val isAuthSuccess: Boolean = false
)
