package com.example.laundrykilat.ui.util

import java.text.NumberFormat
import java.util.Locale

private val formatAngka = NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID"))

// 15000.0 -> "Rp 15.000"
fun formatRupiah(nilai: Double): String = "Rp " + formatAngka.format(nilai)

// 15000.0 -> "15000", 12.5 -> "12.5" (untuk isi awal TextField)
fun angkaPolos(nilai: Double): String =
    if (nilai % 1.0 == 0.0) nilai.toLong().toString() else nilai.toString()
