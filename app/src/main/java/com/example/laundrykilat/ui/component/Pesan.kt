package com.example.laundrykilat.ui.component

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.staticCompositionLocalOf
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

// Menampilkan pesan berhasil/gagal dengan Snackbar dari halaman mana pun (standar UI SRS Bab 4)
class PesanUi(
    private val host: SnackbarHostState,
    private val scope: CoroutineScope
) {
    fun tampil(teks: String) {
        scope.launch {
            host.currentSnackbarData?.dismiss() // ganti pesan lama dengan yang baru
            host.showSnackbar(teks)
        }
    }
}

val LocalPesan = staticCompositionLocalOf<PesanUi> { error("PesanUi belum disediakan di MainActivity") }
