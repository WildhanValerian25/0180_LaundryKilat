package com.example.laundrykilat.data.remote

import com.example.laundrykilat.data.local.TokenManager
import com.example.laundrykilat.data.model.ApiResponse
import com.example.laundrykilat.data.model.RefreshData
import com.example.laundrykilat.data.model.RefreshRequest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.POST

// API khusus refresh token (tanpa interceptor/authenticator supaya tidak berputar-putar)
interface RefreshApi {
    @POST("auth/refresh")
    fun refresh(@Body body: RefreshRequest): Call<ApiResponse<RefreshData>>
}

// Dipanggil OkHttp otomatis saat server membalas 401 (access token kedaluwarsa).
// Minta access token baru dengan refresh token, simpan, lalu ulangi request yang gagal.
class TokenAuthenticator(
    private val tokenManager: TokenManager,
    private val refreshApi: RefreshApi
) : Authenticator {

    @Synchronized
    override fun authenticate(route: Route?, response: Response): Request? {
        // Jangan ulangi lebih dari sekali, dan jangan untuk endpoint auth
        if (response.priorResponse != null) return null
        if (response.request.url.encodedPath.contains("/auth/")) return null

        val session = runBlocking { tokenManager.session.first() } ?: return null

        // Kalau token sudah diperbarui oleh request lain, langsung pakai token itu
        val tokenDipakai = response.request.header("Authorization")?.removePrefix("Bearer ")
        if (tokenDipakai != null && tokenDipakai != session.accessToken) {
            return response.request.newBuilder()
                .header("Authorization", "Bearer ${session.accessToken}")
                .build()
        }

        val hasil = try {
            refreshApi.refresh(RefreshRequest(session.refreshToken)).execute()
        } catch (e: Exception) {
            return null // server tidak bisa dihubungi, sesi tetap disimpan
        }

        val tokenBaru = hasil.body()?.data?.accessToken
        if (!hasil.isSuccessful || tokenBaru == null) {
            // Refresh token juga sudah tidak berlaku -> paksa login ulang
            runBlocking { tokenManager.clear() }
            return null
        }

        runBlocking { tokenManager.updateAccessToken(tokenBaru) }
        return response.request.newBuilder()
            .header("Authorization", "Bearer $tokenBaru")
            .build()
    }
}
