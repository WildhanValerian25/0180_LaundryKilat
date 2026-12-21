package com.example.laundrykilat.data.model

import com.google.gson.annotations.SerializedName

// Format respons seragam dari API: { "message": "...", "data": ... }
data class ApiResponse<T>(
    val message: String,
    val data: T?
)

data class RegisterRequest(
    val nama: String,
    val email: String,
    val password: String,
    @SerializedName("no_hp") val noHp: String?
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class RefreshRequest(
    val refreshToken: String
)

data class UserDto(
    val id: Int,
    val nama: String,
    val email: String,
    val role: String
)

data class LoginData(
    val accessToken: String,
    val refreshToken: String,
    val user: UserDto
)

data class RefreshData(
    val accessToken: String
)
