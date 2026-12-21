package com.example.laundrykilat.data.model

import com.google.gson.annotations.SerializedName

data class Alamat(
    val id: Int,
    val label: String,
    @SerializedName("alamat_lengkap") val alamatLengkap: String,
    val catatan: String?
)

data class AlamatRequest(
    val label: String,
    @SerializedName("alamat_lengkap") val alamatLengkap: String,
    val catatan: String?
)
