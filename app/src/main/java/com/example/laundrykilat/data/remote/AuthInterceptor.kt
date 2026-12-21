package com.example.laundrykilat.data.remote

import com.example.laundrykilat.data.local.TokenManager
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

// Menempelkan header "Authorization: Bearer <accessToken>" ke setiap request
class AuthInterceptor(private val tokenManager: TokenManager) : Interceptor {

    private val tanpaToken = listOf("auth/login", "auth/register", "auth/refresh")

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val path = request.url.encodedPath
        if (tanpaToken.any { path.endsWith(it) }) return chain.proceed(request)

        val token = runBlocking { tokenManager.session.first()?.accessToken }
            ?: return chain.proceed(request)

        val requestBaru = request.newBuilder()
            .header("Authorization", "Bearer $token")
            .build()
        return chain.proceed(requestBaru)
    }
}
