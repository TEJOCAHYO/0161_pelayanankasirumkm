package com.example.pelayanankasir.data.repository

import com.example.pelayanankasir.data.model.CreateUserRequest
import com.example.pelayanankasir.data.model.UpdateUserRequest
import com.example.pelayanankasir.data.model.UpdateUserStatusRequest
import com.example.pelayanankasir.data.model.UserDto
import com.example.pelayanankasir.data.network.ApiService

class UserRepository(private val apiService: ApiService) {

    suspend fun getUsers(): NetworkResult<List<UserDto>> =
        safeApiCall { apiService.getUsers() }

    suspend fun createKasir(name: String, username: String, password: String): NetworkResult<UserDto> =
        safeApiCall {
            apiService.createUser(
                CreateUserRequest(nama = name.trim(), username = username.trim(), password = password, peran = "KASIR")
            )
        }

    suspend fun updateKasir(id: Long, name: String, password: String?): NetworkResult<UserDto> =
        safeApiCall { apiService.updateUser(id, UpdateUserRequest(name.trim(), password)) }

    suspend fun updateUserStatus(id: Long, isActive: Boolean): NetworkResult<UserDto> =
        safeApiCall { apiService.updateUserStatus(id, UpdateUserStatusRequest(isActive = isActive)) }
}