package com.example.laundrykilat.ui.screen.pesanan

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import com.example.laundrykilat.data.model.Alamat
import com.example.laundrykilat.data.model.Layanan
import com.example.laundrykilat.data.model.Pesanan
import com.example.laundrykilat.ui.component.PilihanDropdown
import com.example.laundrykilat.ui.util.formatRupiah

// Form pelanggan untuk membuat / mengubah pesanan (selama belum dijemput)
@Composable
fun PesananFormDialog(
    awal: Pesanan?,
    pilihanLayanan: List<Layanan>,
    pilihanAlamat: List<Alamat>,
    isLoading: Boolean,
    onDismiss: () -> Unit,
    onSimpan: (Int?, Int?, String) -> Unit
) {
    var layananId by rememberSaveable { mutableStateOf(awal?.layananId) }
    var alamatId by rememberSaveable { mutableStateOf(awal?.alamatId) }
    var catatan by rememberSaveable { mutableStateOf(awal?.catatan ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (awal == null) "Pesan Laundry Kilat" else "Ubah Pesanan #${awal.id}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                PilihanDropdown(
                    label = "Layanan express *",
                    opsi = pilihanLayanan,
                    terpilih = pilihanLayanan.find { it.id == layananId },
                    teks = { "${it.namaLayanan} (${formatRupiah(it.hargaPerKg)}/kg)" },
                    onPilih = { layananId = it.id }
                )
                PilihanDropdown(
                    label = "Alamat penjemputan *",
                    opsi = pilihanAlamat,
                    terpilih = pilihanAlamat.find { it.id == alamatId },
                    teks = { "${it.label} - ${it.alamatLengkap}" },
                    onPilih = { alamatId = it.id }
                )
                if (pilihanAlamat.isEmpty()) {
                    Text("Tambahkan alamat dulu di menu Alamat Saya", style = MaterialTheme.typography.bodySmall)
                }
                OutlinedTextField(value = catatan, onValueChange = { catatan = it }, label = { Text("Catatan (opsional)") })
                Text(
                    "Total harga dihitung setelah cucian ditimbang di laundry.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        },
        confirmButton = {
            TextButton(enabled = !isLoading && layananId != null && alamatId != null, onClick = { onSimpan(layananId, alamatId, catatan) }) {
                Text(if (isLoading) "Menyimpan..." else "Simpan")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}
