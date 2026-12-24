package com.example.laundrykilat.data.model

import com.google.gson.annotations.SerializedName

data class Profil(
    val id: Int,
    val nama: String,
    val email: String,
    @SerializedName("no_hp") val noHp: String?,
    val role: String
)

// password_lama & password_baru boleh null jika password tidak diganti
data class ProfilRequest(
    val nama: String,
    @SerializedName("no_hp") val noHp: String?,
    @SerializedName("password_lama") val passwordLama: String?,
    @SerializedName("password_baru") val passwordBaru: String?
)
