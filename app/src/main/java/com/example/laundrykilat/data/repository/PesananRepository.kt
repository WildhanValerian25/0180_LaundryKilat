package com.example.laundrykilat.data.repository

import com.example.laundrykilat.data.model.BeratRequest
import com.example.laundrykilat.data.model.Pesanan
import com.example.laundrykilat.data.model.PesananRequest
import com.example.laundrykilat.data.model.StatusRequest
import com.example.laundrykilat.data.remote.ApiService

class PesananRepository(private val api: ApiService) {

    suspend fun getAll(search: String, status: String?): Result<List<Pesanan>> =
        safeApiCall { api.getPesanan(search.ifBlank { null }, status) }.map { it.data ?: emptyList() }

    suspend fun getDetail(id: Int): Result<Pesanan> =
        safeApiCall { api.getPesananDetail(id) }.mapCatching { it.data ?: throw Exception("Pesanan tidak ditemukan") }

    suspend fun simpan(id: Int?, request: PesananRequest): Result<String> =
        if (id == null) {
            safeApiCall { api.buatPesanan(request) }.map { it.message }
        } else {
            safeApiCall { api.ubahPesanan(id, request) }.map { it.message }
        }

    suspend fun isiBerat(id: Int, berat: Double): Result<String> =
        safeApiCall { api.isiBerat(id, BeratRequest(berat)) }.map { it.message }

    suspend fun ubahStatus(id: Int, status: String): Result<String> =
        safeApiCall { api.ubahStatusPesanan(id, StatusRequest(status)) }.map { it.message }

    suspend fun batal(id: Int): Result<String> =
        safeApiCall { api.batalPesanan(id) }.map { it.message }

    suspend fun hapus(id: Int): Result<String> =
        safeApiCall { api.hapusPesanan(id) }.map { it.message }
}
