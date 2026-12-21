package com.example.laundrykilat.data.model

import com.google.gson.annotations.SerializedName

data class Layanan(
    val id: Int,
    @SerializedName("nama_layanan") val namaLayanan: String,
    @SerializedName("durasi_jam") val durasiJam: Int,
    @SerializedName("harga_per_kg") val hargaPerKg: Double,
    val deskripsi: String?
)

data class LayananRequest(
    @SerializedName("nama_layanan") val namaLayanan: String,
    @SerializedName("durasi_jam") val durasiJam: Int,
    @SerializedName("harga_per_kg") val hargaPerKg: Double,
    val deskripsi: String?
)
