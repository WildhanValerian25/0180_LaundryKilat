package com.example.laundrykilat.ui.component

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.AssistChip
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.laundrykilat.ui.theme.AquaMuda
import com.example.laundrykilat.ui.theme.BiruMuda
import com.example.laundrykilat.ui.theme.BiruTua
import com.example.laundrykilat.ui.theme.HijauMuda
import com.example.laundrykilat.ui.theme.HijauSegar
import com.example.laundrykilat.ui.theme.KuningMuda
import com.example.laundrykilat.ui.theme.MerahLembut
import com.example.laundrykilat.ui.theme.MerahMuda
import com.example.laundrykilat.ui.theme.TeksGelap
import com.example.laundrykilat.ui.theme.Ungu
import com.example.laundrykilat.ui.theme.UnguMuda
import com.example.laundrykilat.ui.util.labelStatus

// Dropdown sederhana: tombol berisi pilihan saat ini, klik untuk membuka daftar
@Composable
fun <T> PilihanDropdown(
    label: String,
    opsi: List<T>,
    terpilih: T?,
    teks: (T) -> String,
    onPilih: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    var terbuka by remember { mutableStateOf(false) }
    Column(modifier) {
        Text(label, style = MaterialTheme.typography.labelMedium)
        Box {
            OutlinedButton(onClick = { terbuka = true }, modifier = Modifier.fillMaxWidth()) {
                Text(terpilih?.let(teks) ?: if (opsi.isEmpty()) "Tidak ada pilihan" else "Pilih...")
            }
            DropdownMenu(expanded = terbuka, onDismissRequest = { terbuka = false }) {
                opsi.forEach { item ->
                    DropdownMenuItem(
                        text = { Text(teks(item)) },
                        onClick = {
                            onPilih(item)
                            terbuka = false
                        }
                    )
                }
            }
        }
    }
}

// Baris chip filter yang bisa di-scroll ke samping, chip pertama = "Semua"
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterChipRow(
    opsi: List<String>,
    terpilih: String?,
    onPilih: (String?) -> Unit,
    label: (String) -> String = ::labelStatus
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FilterChip(selected = terpilih == null, onClick = { onPilih(null) }, label = { Text("Semua") })
        opsi.forEach { item ->
            FilterChip(selected = terpilih == item, onClick = { onPilih(item) }, label = { Text(label(item)) })
        }
    }
}

// Label status kecil di kartu
@Composable
fun StatusChip(status: String) {
    // Warna label mengikuti tahap status supaya mudah dibaca sekilas
    val (latar, teks) = when (status) {
        "menunggu_jemput", "dijadwalkan" -> KuningMuda to TeksGelap
        "dijemput", "berjalan" -> AquaMuda to TeksGelap
        "dicuci" -> BiruMuda to BiruTua
        "siap_antar", "diantar" -> UnguMuda to Ungu
        "selesai" -> HijauMuda to HijauSegar
        "dibatalkan" -> MerahMuda to MerahLembut
        else -> BiruMuda to BiruTua
    }
    LabelPil(labelStatus(status), latar, teks)
}
