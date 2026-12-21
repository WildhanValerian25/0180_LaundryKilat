package com.example.laundrykilat.data.repository

import com.example.laundrykilat.data.model.ApiResponse
import com.google.gson.Gson
import retrofit2.Response

// Membungkus pemanggilan API: sukses -> body, gagal -> pesan error dari server
suspend fun <T> safeApiCall(call: suspend () -> Response<ApiResponse<T>>): Result<ApiResponse<T>> {
    return try {
        val response = call()
        val body = response.body()
        if (response.isSuccessful && body != null) {
            Result.success(body)
        } else {
            Result.failure(Exception(pesanError(response)))
        }
    } catch (e: Exception) {
        Result.failure(Exception("Tidak dapat terhubung ke server"))
    }
}

// Ambil "message" dari body error API, misalnya "Alamat sedang dipakai pesanan aktif"
fun pesanError(response: Response<*>): String {
    if (response.code() == 401) return "Sesi berakhir, silakan login ulang"
    return try {
        val json = response.errorBody()?.string()
        Gson().fromJson(json, ApiResponse::class.java)?.message ?: "Terjadi kesalahan"
    } catch (e: Exception) {
        "Terjadi kesalahan"
    }
}
