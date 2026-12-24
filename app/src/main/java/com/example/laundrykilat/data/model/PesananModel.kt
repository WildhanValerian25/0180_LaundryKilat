package com.example.laundrykilat.data.model

import com.google.gson.annotations.SerializedName

data class Pesanan(
    val id: Int,
    @SerializedName("pelanggan_id") val pelangganId: Int,
    @SerializedName("layanan_id") val layananId: Int,
    @SerializedName("alamat_id") val alamatId: Int,
    @SerializedName("berat_kg") val beratKg: Double?,
    @SerializedName("total_harga") val totalHarga: Double?,
    val status: String,
    @SerializedName("estimasi_selesai") val estimasiSelesai: String?,
    val catatan: String?,
    @SerializedName("created_at") val createdAt: String?,
    @SerializedName("nama_layanan") val namaLayanan: String?,
    @SerializedName("durasi_jam") val durasiJam: Int?,
    @SerializedName("harga_per_kg") val hargaPerKg: Double?,
    @SerializedName("nama_pelanggan") val namaPelanggan: String?,
    @SerializedName("no_hp") val noHp: String?,
    @SerializedName("label_alamat") val labelAlamat: String?,
    @SerializedName("alamat_lengkap") val alamatLengkap: String?,
    // Hanya terisi pada endpoint detail GET /pesanan/{id}
    @SerializedName("log_status") val logStatus: List<LogStatus>?,
    val jadwal: List<Jadwal>?
)

data class LogStatus(
    val id: Int,
    val status: String,
    val keterangan: String?,
    @SerializedName("nama_pengubah") val namaPengubah: String?,
    @SerializedName("created_at") val createdAt: String?
)

data class PesananRequest(
    @SerializedName("layanan_id") val layananId: Int,
    @SerializedName("alamat_id") val alamatId: Int,
    val catatan: String?
)

data class BeratRequest(
    @SerializedName("berat_kg") val beratKg: Double
)

data class StatusRequest(
    val status: String,
    val keterangan: String? = null
)
