package com.example.laundrykilat.data.remote

import android.content.Context
import com.example.laundrykilat.data.local.TokenManager
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    // 10.0.2.2 = localhost laptop jika aplikasi dijalankan di emulator
    private const val BASE_URL = "http://10.0.2.2:3000/api/"

    private lateinit var tokenManager: TokenManager

    // Wajib dipanggil sekali di MainActivity sebelum apiService dipakai
    fun init(context: Context) {
        if (!::tokenManager.isInitialized) {
            tokenManager = TokenManager(context.applicationContext)
        }
    }

    private val logging = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private fun retrofit(client: OkHttpClient): Retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    private val refreshApi: RefreshApi by lazy {
        retrofit(OkHttpClient.Builder().addInterceptor(logging).build())
            .create(RefreshApi::class.java)
    }

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(tokenManager))
            .authenticator(TokenAuthenticator(tokenManager, refreshApi))
            .addInterceptor(logging)
            .build()
    }

    val apiService: ApiService by lazy {
        retrofit(client).create(ApiService::class.java)
    }
}
