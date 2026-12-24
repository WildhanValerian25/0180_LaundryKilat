package com.example.laundrykilat.data.repository

import com.example.laundrykilat.data.model.Pengguna
import com.example.laundrykilat.data.model.PenggunaRequest
import com.example.laundrykilat.data.remote.ApiService

class PenggunaRepository(private val api: ApiService) {

    suspend fun getAll(search: String, role: String?): Result<List<Pengguna>> =
        safeApiCall { api.getPengguna(search.ifBlank { null }, role) }.map { it.data ?: emptyList() }

    suspend fun simpan(id: Int?, request: PenggunaRequest): Result<String> =
        if (id == null) {
            safeApiCall { api.tambahPengguna(request) }.map { it.message }
        } else {
            safeApiCall { api.ubahPengguna(id, request) }.map { it.message }
        }

    suspend fun hapus(id: Int): Result<String> =
        safeApiCall { api.hapusPengguna(id) }.map { it.message }
}
