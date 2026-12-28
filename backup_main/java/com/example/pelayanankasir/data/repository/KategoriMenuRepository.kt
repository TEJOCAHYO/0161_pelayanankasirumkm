package com.example.pelayanankasir.data.repository

import com.example.pelayanankasir.data.model.MenuCategoryDto
import com.example.pelayanankasir.data.model.MenuCategoryRequest
import com.example.pelayanankasir.data.network.ApiService

class KategoriMenuRepository(private val apiService: ApiService) {

    suspend fun getAll(search: String? = null): NetworkResult<List<MenuCategoryDto>> {
        val result = safeApiCall { apiService.getMenuCategories() }
        val keyword = search?.trim()
        return if (result is NetworkResult.Success && !keyword.isNullOrEmpty()) {
            NetworkResult.Success(
                result.data.filter { it.name.contains(keyword, ignoreCase = true) }
            )
        } else {
            result
        }
    }

    suspend fun create(name: String, description: String? = null): NetworkResult<MenuCategoryDto> =
        safeApiCall { apiService.createMenuCategory(MenuCategoryRequest(name = name, description = description)) }

    suspend fun update(id: Long, name: String, description: String? = null): NetworkResult<MenuCategoryDto> =
        safeApiCall { apiService.updateMenuCategory(id, MenuCategoryRequest(name = name, description = description)) }

    suspend fun delete(id: Long): NetworkResult<Any> =
        safeApiCall { apiService.deleteMenuCategory(id) }
}