package com.example.laundrykilat.data.repository

import com.example.laundrykilat.data.model.Jadwal
import com.example.laundrykilat.data.model.JadwalRequest
import com.example.laundrykilat.data.model.JadwalStatusRequest
import com.example.laundrykilat.data.model.JadwalUbahRequest
import com.example.laundrykilat.data.remote.ApiService

class JadwalRepository(private val api: ApiService) {

    suspend fun getAll(search: String, status: String?, jenis: String?, tanggal: String?): Result<List<Jadwal>> =
        safeApiCall { api.getJadwal(search.ifBlank { null }, status, jenis, tanggal) }.map { it.data ?: emptyList() }

    suspend fun buat(request: JadwalRequest): Result<String> =
        safeApiCall { api.buatJadwal(request) }.map { it.message }

    suspend fun ubah(id: Int, request: JadwalUbahRequest): Result<String> =
        safeApiCall { api.ubahJadwal(id, request) }.map { it.message }

    suspend fun ubahStatus(id: Int, status: String, fotoBukti: String? = null): Result<String> =
        safeApiCall { api.ubahStatusJadwal(id, JadwalStatusRequest(status, fotoBukti)) }.map { it.message }

    suspend fun hapus(id: Int): Result<String> =
        safeApiCall { api.hapusJadwal(id) }.map { it.message }
}
