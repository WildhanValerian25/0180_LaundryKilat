package com.example.laundrykilat.ui.util

val SEMUA_STATUS_PESANAN = listOf(
    "menunggu_jemput", "dijemput", "dicuci", "siap_antar", "diantar", "selesai", "dibatalkan"
)

fun labelStatus(status: String): String = when (status) {
    "menunggu_jemput" -> "Menunggu Jemput"
    "dijemput" -> "Sudah Dijemput"
    "dicuci" -> "Sedang Dicuci"
    "siap_antar" -> "Siap Diantar"
    "diantar" -> "Sedang Diantar"
    "selesai" -> "Selesai"
    "dibatalkan" -> "Dibatalkan"
    "dijadwalkan" -> "Dijadwalkan"
    "berjalan" -> "Berjalan"
    else -> status
}

// Status yang digeser admin di laundry (jemput/antar digeser otomatis oleh kurir)
fun statusBerikutnyaAdmin(status: String): String? = when (status) {
    "dijemput" -> "dicuci"
    "dicuci" -> "siap_antar"
    else -> null
}
