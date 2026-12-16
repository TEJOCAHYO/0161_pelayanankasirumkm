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
