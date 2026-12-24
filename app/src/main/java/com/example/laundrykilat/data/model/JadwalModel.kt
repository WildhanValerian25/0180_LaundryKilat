package com.example.laundrykilat.data.model

import com.google.gson.annotations.SerializedName

data class Jadwal(
    val id: Int,
    @SerializedName("pesanan_id") val pesananId: Int,
    @SerializedName("kurir_id") val kurirId: Int,
    val jenis: String,
    @SerializedName("waktu_jadwal") val waktuJadwal: String,
    val status: String,
    @SerializedName("foto_bukti") val fotoBukti: String?,
    @SerializedName("nama_kurir") val namaKurir: String?,
    @SerializedName("status_pesanan") val statusPesanan: String?,
    @SerializedName("nama_pelanggan") val namaPelanggan: String?,
    @SerializedName("no_hp_pelanggan") val noHpPelanggan: String?,
    @SerializedName("label_alamat") val labelAlamat: String?,
    @SerializedName("alamat_lengkap") val alamatLengkap: String?
)

data class JadwalRequest(
    @SerializedName("pesanan_id") val pesananId: Int,
    @SerializedName("kurir_id") val kurirId: Int,
    val jenis: String,
    @SerializedName("waktu_jadwal") val waktuJadwal: String
)

data class JadwalUbahRequest(
    @SerializedName("kurir_id") val kurirId: Int,
    @SerializedName("waktu_jadwal") val waktuJadwal: String
)

data class JadwalStatusRequest(
    val status: String,
    @SerializedName("foto_bukti") val fotoBukti: String? = null
)
