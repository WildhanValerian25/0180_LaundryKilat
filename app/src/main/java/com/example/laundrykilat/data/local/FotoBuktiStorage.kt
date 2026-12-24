package com.example.laundrykilat.data.local

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

// Simpan & baca foto bukti antar-jemput di penyimpanan internal aplikasi:
// /data/data/com.example.laundrykilat/files/bukti/bukti_[idJadwal]_[timestamp].jpg
class FotoBuktiStorage(private val context: Context) {

    private val folder: File
        get() = File(context.filesDir, "bukti").apply { mkdirs() }

    private fun namaFileBaru(idJadwal: Int) = "bukti_${idJadwal}_${System.currentTimeMillis()}.jpg"

    // Dari kamera (TakePicturePreview menghasilkan Bitmap)
    fun simpanBitmap(idJadwal: Int, bitmap: Bitmap): String {
        val nama = namaFileBaru(idJadwal)
        FileOutputStream(File(folder, nama)).use { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 85, out)
        }
        return nama
    }

    // Dari galeri (Uri disalin ke penyimpanan internal)
    fun simpanDariUri(idJadwal: Int, uri: Uri): String {
        val nama = namaFileBaru(idJadwal)
        val input = context.contentResolver.openInputStream(uri) ?: throw IOException("Gambar tidak bisa dibaca")
        input.use { masuk ->
            File(folder, nama).outputStream().use { keluar -> masuk.copyTo(keluar) }
        }
        return nama
    }

    // Baca foto dan perkecil supaya hemat memori saat ditampilkan
    fun baca(nama: String?, ukuranMaks: Int = 800): Bitmap? {
        if (nama.isNullOrBlank()) return null
        val file = File(folder, nama)
        if (!file.exists()) return null

        val batas = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.absolutePath, batas)
        var skala = 1
        while (batas.outWidth / skala > ukuranMaks || batas.outHeight / skala > ukuranMaks) skala *= 2

        return BitmapFactory.decodeFile(file.absolutePath, BitmapFactory.Options().apply { inSampleSize = skala })
    }

    fun hapus(nama: String?) {
        if (!nama.isNullOrBlank()) File(folder, nama).delete()
    }
}
