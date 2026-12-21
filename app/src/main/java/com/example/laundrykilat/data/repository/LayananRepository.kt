package com.example.laundrykilat.data.repository

import com.example.laundrykilat.data.model.Layanan
import com.example.laundrykilat.data.model.LayananRequest
import com.example.laundrykilat.data.remote.ApiService

class LayananRepository(private val api: ApiService) {

    suspend fun getAll(search: String): Result<List<Layanan>> =
        safeApiCall { api.getLayanan(search.ifBlank { null }) }.map { it.data ?: emptyList() }

    // id null = tambah baru, id ada = ubah
    suspend fun simpan(id: Int?, request: LayananRequest): Result<String> =
        if (id == null) {
            safeApiCall { api.tambahLayanan(request) }.map { it.message }
        } else {
            safeApiCall { api.ubahLayanan(id, request) }.map { it.message }
        }

    suspend fun hapus(id: Int): Result<String> =
        safeApiCall { api.hapusLayanan(id) }.map { it.message }
}
