package com.example.pelayanankasir.data.repository

import com.example.pelayanankasir.data.model.CreateUserRequest
import com.example.pelayanankasir.data.model.UpdateUserStatusRequest
import com.example.pelayanankasir.data.model.UserDto
import com.example.pelayanankasir.data.network.ApiService

class UserRepository(private val apiService: ApiService) {

    suspend fun getUsers(): NetworkResult<List<UserDto>> {
        return safeApiCall { apiService.getUsers() }
    }

    suspend fun createKasir(
        name: String,
        username: String,
        password: String
    ): NetworkResult<UserDto> {
        return safeApiCall {
            apiService.createUser(
                CreateUserRequest(
                    nama = name.trim(),
                    username = username.trim(),
                    password = password,
                    peran = "KASIR"
                )
            )
        }
    }

    suspend fun updateUserStatus(id: Long, isActive: Boolean): NetworkResult<UserDto> {
        return safeApiCall {
            apiService.updateUserStatus(
                id = id,
                request = UpdateUserStatusRequest(isActive = isActive)
            )
        }
    }
}