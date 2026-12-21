package com.example.laundrykilat.data.repository

import com.example.laundrykilat.data.model.Alamat
import com.example.laundrykilat.data.model.AlamatRequest
import com.example.laundrykilat.data.remote.ApiService

class AlamatRepository(private val api: ApiService) {

    suspend fun getAll(search: String): Result<List<Alamat>> =
        safeApiCall { api.getAlamat(search.ifBlank { null }) }.map { it.data ?: emptyList() }

    suspend fun simpan(id: Int?, request: AlamatRequest): Result<String> =
        if (id == null) {
            safeApiCall { api.tambahAlamat(request) }.map { it.message }
        } else {
            safeApiCall { api.ubahAlamat(id, request) }.map { it.message }
        }

    suspend fun hapus(id: Int): Result<String> =
        safeApiCall { api.hapusAlamat(id) }.map { it.message }
}
