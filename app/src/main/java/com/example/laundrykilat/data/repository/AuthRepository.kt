package com.example.laundrykilat.data.repository

import com.example.laundrykilat.data.local.TokenManager
import com.example.laundrykilat.data.model.ApiResponse
import com.example.laundrykilat.data.model.LoginRequest
import com.example.laundrykilat.data.model.RefreshRequest
import com.example.laundrykilat.data.model.RegisterRequest
import com.example.laundrykilat.data.model.UserDto
import com.example.laundrykilat.data.remote.ApiService
import com.google.gson.Gson
import kotlinx.coroutines.flow.first
import retrofit2.Response

class AuthRepository(
    private val api: ApiService,
    private val tokenManager: TokenManager
) {

    suspend fun login(email: String, password: String): Result<UserDto> {
        return try {
            val response = api.login(LoginRequest(email, password))
            val body = response.body()
            if (response.isSuccessful && body?.data != null) {
                tokenManager.save(body.data)
                Result.success(body.data.user)
            } else {
                Result.failure(Exception(pesanError(response)))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Tidak dapat terhubung ke server"))
        }
    }

    suspend fun register(nama: String, email: String, password: String, noHp: String?): Result<String> {
        return try {
            val response = api.register(RegisterRequest(nama, email, password, noHp))
            if (response.isSuccessful) {
                Result.success(response.body()?.message ?: "Registrasi berhasil")
            } else {
                Result.failure(Exception(pesanError(response)))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Tidak dapat terhubung ke server"))
        }
    }

    suspend fun logout() {
        val session = tokenManager.session.first()
        try {
            if (session != null) api.logout(RefreshRequest(session.refreshToken))
        } catch (_: Exception) {
            // Tetap hapus sesi lokal walaupun server tidak bisa dihubungi
        }
        tokenManager.clear()
    }

    // Ambil "message" dari body error API, misalnya "Email sudah terdaftar"
    private fun pesanError(response: Response<*>): String {
        return try {
            val json = response.errorBody()?.string()
            Gson().fromJson(json, ApiResponse::class.java)?.message ?: "Terjadi kesalahan"
        } catch (e: Exception) {
            "Terjadi kesalahan"
        }
    }
}
