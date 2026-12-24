package com.example.laundrykilat.data.repository

import com.example.laundrykilat.data.local.TokenManager
import com.example.laundrykilat.data.model.Profil
import com.example.laundrykilat.data.model.ProfilRequest
import com.example.laundrykilat.data.remote.ApiService

class ProfilRepository(
    private val api: ApiService,
    private val tokenManager: TokenManager
) {

    suspend fun getProfil(): Result<Profil> =
        safeApiCall { api.getProfil() }.mapCatching { it.data ?: throw Exception("Profil tidak ditemukan") }

    // Simpan ke server, lalu perbarui nama di sesi lokal supaya dashboard ikut berubah
    suspend fun simpan(request: ProfilRequest): Result<String> =
        safeApiCall { api.ubahProfil(request) }.map { respons ->
            respons.data?.let { tokenManager.updateNama(it.nama) }
            respons.message
        }
}
