package com.example.pelayanankasir.data.repository

import com.example.pelayanankasir.data.local.TokenManager
import com.example.pelayanankasir.data.model.AuthData
import com.example.pelayanankasir.data.model.LoginRequest
import com.example.pelayanankasir.data.model.RegisterRequest
import com.example.pelayanankasir.data.model.UserDto
import com.example.pelayanankasir.data.network.ApiService
import kotlinx.coroutines.flow.Flow

class AuthRepository(
    private val apiService: ApiService,
    private val tokenManager: TokenManager
) {
    val currentUserFlow: Flow<UserDto?> = tokenManager.currentUserFlow

    suspend fun login(username: String, password: String): NetworkResult<AuthData> {
        val result = safeApiCall {
            apiService.login(LoginRequest(username = username.trim(), password = password))
        }
        if (result is NetworkResult.Success) {
            tokenManager.saveSession(
                accessToken = result.data.accessToken,
                refreshToken = result.data.refreshToken,
                user = result.data.user
            )
        }
        return result
    }

    suspend fun register(name: String, username: String, password: String): NetworkResult<AuthData> {
        val result = safeApiCall {
            apiService.register(
                RegisterRequest(
                    name = name.trim(),
                    username = username.trim(),
                    password = password
                )
            )
        }
        if (result is NetworkResult.Success) {
            tokenManager.saveSession(
                accessToken = result.data.accessToken,
                refreshToken = result.data.refreshToken,
                user = result.data.user
            )
        }
        return result
    }

    suspend fun logout() {
        tokenManager.markLoggedOutKeepToken()
    }
}
