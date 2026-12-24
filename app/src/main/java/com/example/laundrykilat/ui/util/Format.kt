package com.example.laundrykilat.ui.util

import java.text.NumberFormat
import java.util.Locale

private val formatAngka = NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID"))

// 15000.0 -> "Rp 15.000"
fun formatRupiah(nilai: Double): String = "Rp " + formatAngka.format(nilai)

// 15000.0 -> "15000", 12.5 -> "12.5" (untuk isi awal TextField)
fun angkaPolos(nilai: Double): String =
    if (nilai % 1.0 == 0.0) nilai.toLong().toString() else nilai.toString()

private val formatIso = java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US).apply {
    timeZone = java.util.TimeZone.getTimeZone("UTC")
}
private val formatTampil = java.text.SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.forLanguageTag("id-ID"))

// "2026-12-22T07:00:00.000Z" (UTC dari API) -> "22 Des 2026, 14:00" (waktu HP)
fun formatWaktu(iso: String?): String {
    if (iso.isNullOrBlank()) return "-"
    return try {
        formatTampil.format(formatIso.parse(iso)!!)
    } catch (e: Exception) {
        iso
    }
}
