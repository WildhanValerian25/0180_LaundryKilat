package com.example.laundrykilat.data.model

import com.google.gson.annotations.SerializedName

data class Pengguna(
    val id: Int,
    val nama: String,
    val email: String,
    @SerializedName("no_hp") val noHp: String?,
    val role: String
)

// password boleh null saat edit (berarti tidak diganti)
data class PenggunaRequest(
    val nama: String,
    val email: String,
    val password: String?,
    @SerializedName("no_hp") val noHp: String?,
    val role: String
)
