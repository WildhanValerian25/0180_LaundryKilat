package com.example.laundrykilat.data.remote

import com.example.laundrykilat.data.model.Alamat
import com.example.laundrykilat.data.model.AlamatRequest
import com.example.laundrykilat.data.model.ApiResponse
import com.example.laundrykilat.data.model.BeratRequest
import com.example.laundrykilat.data.model.Jadwal
import com.example.laundrykilat.data.model.JadwalRequest
import com.example.laundrykilat.data.model.JadwalStatusRequest
import com.example.laundrykilat.data.model.JadwalUbahRequest
import com.example.laundrykilat.data.model.Layanan
import com.example.laundrykilat.data.model.LayananRequest
import com.example.laundrykilat.data.model.LoginData
import com.example.laundrykilat.data.model.LoginRequest
import com.example.laundrykilat.data.model.Pengguna
import com.example.laundrykilat.data.model.PenggunaRequest
import com.example.laundrykilat.data.model.Pesanan
import com.example.laundrykilat.data.model.PesananRequest
import com.example.laundrykilat.data.model.Profil
import com.example.laundrykilat.data.model.ProfilRequest
import com.example.laundrykilat.data.model.RefreshRequest
import com.example.laundrykilat.data.model.RegisterRequest
import com.example.laundrykilat.data.model.StatusRequest
import com.example.laundrykilat.data.model.UserDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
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

    @GET("auth/me")
    suspend fun getProfil(): Response<ApiResponse<Profil>>

    @PUT("auth/me")
    suspend fun ubahProfil(@Body body: ProfilRequest): Response<ApiResponse<Profil>>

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

    // ---------- Pesanan ----------
    @GET("pesanan")
    suspend fun getPesanan(
        @Query("search") search: String?,
        @Query("status") status: String?
    ): Response<ApiResponse<List<Pesanan>>>

    @GET("pesanan/{id}")
    suspend fun getPesananDetail(@Path("id") id: Int): Response<ApiResponse<Pesanan>>

    @POST("pesanan")
    suspend fun buatPesanan(@Body body: PesananRequest): Response<ApiResponse<Any>>

    @PUT("pesanan/{id}")
    suspend fun ubahPesanan(@Path("id") id: Int, @Body body: PesananRequest): Response<ApiResponse<Any>>

    @PUT("pesanan/{id}")
    suspend fun isiBerat(@Path("id") id: Int, @Body body: BeratRequest): Response<ApiResponse<Any>>

    @PATCH("pesanan/{id}/status")
    suspend fun ubahStatusPesanan(@Path("id") id: Int, @Body body: StatusRequest): Response<ApiResponse<Any>>

    @PATCH("pesanan/{id}/batal")
    suspend fun batalPesanan(@Path("id") id: Int): Response<ApiResponse<Any>>

    @DELETE("pesanan/{id}")
    suspend fun hapusPesanan(@Path("id") id: Int): Response<ApiResponse<Any>>

    // ---------- Jadwal Antar-Jemput ----------
    @GET("jadwal")
    suspend fun getJadwal(
        @Query("search") search: String?,
        @Query("status") status: String?,
        @Query("jenis") jenis: String?,
        @Query("tanggal") tanggal: String?
    ): Response<ApiResponse<List<Jadwal>>>

    @POST("jadwal")
    suspend fun buatJadwal(@Body body: JadwalRequest): Response<ApiResponse<Any>>

    @PUT("jadwal/{id}")
    suspend fun ubahJadwal(@Path("id") id: Int, @Body body: JadwalUbahRequest): Response<ApiResponse<Any>>

    @PATCH("jadwal/{id}/status")
    suspend fun ubahStatusJadwal(@Path("id") id: Int, @Body body: JadwalStatusRequest): Response<ApiResponse<Any>>

    @DELETE("jadwal/{id}")
    suspend fun hapusJadwal(@Path("id") id: Int): Response<ApiResponse<Any>>

    // ---------- Pengguna (admin) ----------
    @GET("pengguna")
    suspend fun getPengguna(
        @Query("search") search: String?,
        @Query("role") role: String?
    ): Response<ApiResponse<List<Pengguna>>>

    @POST("pengguna")
    suspend fun tambahPengguna(@Body body: PenggunaRequest): Response<ApiResponse<Any>>

    @PUT("pengguna/{id}")
    suspend fun ubahPengguna(@Path("id") id: Int, @Body body: PenggunaRequest): Response<ApiResponse<Any>>

    @DELETE("pengguna/{id}")
    suspend fun hapusPengguna(@Path("id") id: Int): Response<ApiResponse<Any>>
}
