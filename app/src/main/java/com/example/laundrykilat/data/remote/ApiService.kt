package com.example.laundrykilat.data.remote

import com.example.laundrykilat.data.model.Alamat
import com.example.laundrykilat.data.model.AlamatRequest
import com.example.laundrykilat.data.model.ApiResponse
import com.example.laundrykilat.data.model.Layanan
import com.example.laundrykilat.data.model.LayananRequest
import com.example.laundrykilat.data.model.LoginData
import com.example.laundrykilat.data.model.LoginRequest
import com.example.laundrykilat.data.model.RefreshRequest
import com.example.laundrykilat.data.model.RegisterRequest
import com.example.laundrykilat.data.model.UserDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {

    // ---------- Auth ----------
    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequest): Response<ApiResponse<UserDto>>

    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): Response<ApiResponse<LoginData>>

    @POST("auth/logout")
    suspend fun logout(@Body body: RefreshRequest): Response<ApiResponse<Any>>

    // ---------- Layanan Express ----------
    @GET("layanan")
    suspend fun getLayanan(@Query("search") search: String?): Response<ApiResponse<List<Layanan>>>

    @POST("layanan")
    suspend fun tambahLayanan(@Body body: LayananRequest): Response<ApiResponse<Layanan>>

    @PUT("layanan/{id}")
    suspend fun ubahLayanan(@Path("id") id: Int, @Body body: LayananRequest): Response<ApiResponse<Any>>

    @DELETE("layanan/{id}")
    suspend fun hapusLayanan(@Path("id") id: Int): Response<ApiResponse<Any>>

    // ---------- Alamat (pelanggan) ----------
    @GET("alamat")
    suspend fun getAlamat(@Query("search") search: String?): Response<ApiResponse<List<Alamat>>>

    @POST("alamat")
    suspend fun tambahAlamat(@Body body: AlamatRequest): Response<ApiResponse<Alamat>>

    @PUT("alamat/{id}")
    suspend fun ubahAlamat(@Path("id") id: Int, @Body body: AlamatRequest): Response<ApiResponse<Any>>

    @DELETE("alamat/{id}")
    suspend fun hapusAlamat(@Path("id") id: Int): Response<ApiResponse<Any>>
}
