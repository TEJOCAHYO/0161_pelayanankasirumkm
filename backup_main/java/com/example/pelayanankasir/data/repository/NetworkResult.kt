package com.example.pelayanankasir.data.repository

import com.example.pelayanankasir.data.model.ApiResponse
import com.google.gson.Gson
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException
import java.net.SocketTimeoutException

sealed class NetworkResult<out T> {
    data class Success<out T>(val data: T) : NetworkResult<T>()
    data class Error(val message: String, val code: Int? = null) : NetworkResult<Nothing>()
}

suspend fun <T> safeApiCall(apiCall: suspend () -> Response<ApiResponse<T>>): NetworkResult<T> {
    return try {
        val response = apiCall()
        if (response.isSuccessful) {
            val body = response.body()
            if (body != null && body.success && body.data != null) {
                NetworkResult.Success(body.data)
            } else {
                NetworkResult.Error(
                    message = body?.message ?: "Data tidak ditemukan.",
                    code = response.code()
                )
            }
        } else {
            NetworkResult.Error(
                message = parseErrorMessage(response),
                code = response.code()
            )
        }
    } catch (_: SocketTimeoutException) {
        NetworkResult.Error("Koneksi habis waktu. Pastikan server aktif.")
    } catch (_: IOException) {
        NetworkResult.Error("Gagal terhubung ke server. Periksa koneksi jaringan.")
    } catch (e: HttpException) {
        NetworkResult.Error("Terjadi kesalahan HTTP (${e.code()}).", e.code())
    } catch (e: Exception) {
        NetworkResult.Error(e.localizedMessage ?: "Terjadi kesalahan aplikasi.")
    }
}

suspend fun safeUnitApiCall(apiCall: suspend () -> Response<ApiResponse<Any>>): NetworkResult<String> {
    return try {
        val response = apiCall()
        if (response.isSuccessful) {
            val body = response.body()
            if (body != null && body.success) {
                NetworkResult.Success(body.message ?: "Berhasil.")
            } else {
                NetworkResult.Error(
                    message = body?.message ?: "Operasi gagal.",
                    code = response.code()
                )
            }
        } else {
            NetworkResult.Error(
                message = parseErrorMessage(response),
                code = response.code()
            )
        }
    } catch (_: SocketTimeoutException) {
        NetworkResult.Error("Koneksi habis waktu. Pastikan server aktif.")
    } catch (_: IOException) {
        NetworkResult.Error("Gagal terhubung ke server. Periksa koneksi jaringan.")
    } catch (e: HttpException) {
        NetworkResult.Error("Terjadi kesalahan HTTP (${e.code()}).", e.code())
    } catch (e: Exception) {
        NetworkResult.Error(e.localizedMessage ?: "Terjadi kesalahan aplikasi.")
    }
}

private fun <T> parseErrorMessage(response: Response<T>): String {
    val defaultMessage = when (response.code()) {
        400 -> "Data yang dimasukkan tidak valid. Periksa kembali input Anda."
        401 -> "Sesi berakhir atau tidak valid. Silakan login kembali."
        403 -> "Akses ditolak. Peran Anda tidak memiliki izin untuk fitur ini."
        404 -> "Data tidak ditemukan."
        500 -> "Terjadi gangguan pada server."
        else -> "Gagal memproses permintaan (${response.code()})."
    }

    return try {
        val raw = response.errorBody()?.string()
        if (!raw.isNullOrBlank()) {
            val parsed = Gson().fromJson(raw, ApiResponse::class.java)
            parsed?.message?.takeIf { it.isNotBlank() } ?: defaultMessage
        } else {
            defaultMessage
        }
    } catch (_: Exception) {
        defaultMessage
    }
}