package com.example.laundrykilat.data.remote

import com.example.laundrykilat.data.model.ApiResponse
import com.example.laundrykilat.data.model.LoginData
import com.example.laundrykilat.data.model.LoginRequest
import com.example.laundrykilat.data.model.RefreshRequest
import com.example.laundrykilat.data.model.RegisterRequest
import com.example.laundrykilat.data.model.UserDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface ApiService {

    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequest): Response<ApiResponse<UserDto>>

    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): Response<ApiResponse<LoginData>>

    @POST("auth/logout")
    suspend fun logout(@Body body: RefreshRequest): Response<ApiResponse<Any>>
}
