package com.example.pelayanankasir.data.repository

import com.example.pelayanankasir.data.model.CreateMenuRequest
import com.example.pelayanankasir.data.model.MenuCategoryDto
import com.example.pelayanankasir.data.model.MenuDto
import com.example.pelayanankasir.data.model.UpdateMenuRequest
import com.example.pelayanankasir.data.network.ApiService

class MenuRepository(private val apiService: ApiService) {

    suspend fun getMenuCategories(): NetworkResult<List<MenuCategoryDto>> {
        return safeApiCall { apiService.getMenuCategories() }
    }

    suspend fun getMenus(
        search: String? = null,
        categoryId: Long? = null,
        status: String? = null
    ): NetworkResult<List<MenuDto>> {
        return safeApiCall {
            apiService.getMenus(
                search = search?.takeIf { it.isNotBlank() },
                categoryId = categoryId,
                status = status?.takeIf { it.isNotBlank() }
            )
        }
    }

    suspend fun createMenu(
        categoryId: Long,
        name: String,
        sellingPrice: Double,
        costPrice: Double? = null,
        status: String = "Tersedia",
        description: String? = null,
        imagePath: String? = null
    ): NetworkResult<MenuDto> {
        val isTersedia = !status.equals("Habis", ignoreCase = true)
        return safeApiCall {
            apiService.createMenu(
                CreateMenuRequest(
                    categoryId = categoryId,
                    name = name.trim(),
                    sellingPrice = sellingPrice,
                    costPrice = costPrice,
                    status = if (isTersedia) "Tersedia" else "Habis",
                    tersedia = isTersedia,
                    description = description?.trim(),
                    imagePath = imagePath
                )
            )
        }
    }

    suspend fun updateMenu(
        id: Long,
        categoryId: Long,
        name: String,
        sellingPrice: Double,
        costPrice: Double? = null,
        status: String = "Tersedia",
        description: String? = null,
        imagePath: String? = null
    ): NetworkResult<MenuDto> {
        val isTersedia = !status.equals("Habis", ignoreCase = true)
        return safeApiCall {
            apiService.updateMenu(
                id = id,
                request = UpdateMenuRequest(
                    categoryId = categoryId,
                    name = name.trim(),
                    sellingPrice = sellingPrice,
                    costPrice = costPrice,
                    status = if (isTersedia) "Tersedia" else "Habis",
                    tersedia = isTersedia,
                    description = description?.trim() ?: "",
                    imagePath = imagePath ?: ""
                )
            )
        }
    }

    suspend fun deleteMenu(id: Long): NetworkResult<String> {
        return safeUnitApiCall { apiService.deleteMenu(id) }
    }
}