package com.example.laundrykilat.ui.screen.layanan

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.laundrykilat.ui.component.HeaderHalaman
import com.example.laundrykilat.ui.component.KartuKilat
import com.example.laundrykilat.ui.component.KosongState
import com.example.laundrykilat.ui.component.LocalPesan
import com.example.laundrykilat.data.model.Layanan
import androidx.compose.foundation.layout.width
import com.example.laundrykilat.ui.component.IkonBulat
import com.example.laundrykilat.ui.theme.KuningMuda
import com.example.laundrykilat.ui.util.angkaPolos
import com.example.laundrykilat.ui.util.formatRupiah
import com.example.laundrykilat.viewmodel.LayananViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LayananScreen(
    viewModel: LayananViewModel,
    isAdmin: Boolean,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val pesanUi = LocalPesan.current

    var formTerbuka by remember { mutableStateOf(false) }
    var layananDiedit by remember { mutableStateOf<Layanan?>(null) }
    var layananDihapus by remember { mutableStateOf<Layanan?>(null) }

    LaunchedEffect(state.pesan) {
        state.pesan?.let {
            pesanUi.tampil(it)
            viewModel.pesanDitampilkan()
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        topBar = {
            HeaderHalaman(judul = if (isAdmin) "Kelola Layanan Express" else "Layanan Express", subjudul = "Paket cuci 3, 6, dan 12 jam", emoji = "⚡", onBack = onBack)
        },
        floatingActionButton = {
            if (isAdmin) {
                ExtendedFloatingActionButton(onClick = {
                    layananDiedit = null
                    formTerbuka = true
                }) { Text("+ Tambah Layanan") }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            OutlinedTextField(
                value = state.search,
                onValueChange = viewModel::ubahSearch,
                label = { Text("Cari layanan") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))

            when {
                state.isLoading && state.daftar.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
                state.daftar.isEmpty() -> KosongState("⚡", "Belum ada layanan", if (isAdmin) "Tekan + Tambah Layanan untuk membuat paket express." else "Layanan express akan segera tersedia.")
                else -> LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 88.dp)
                ) {
                    items(state.daftar, key = { it.id }) { layanan ->
                        LayananItem(
                            layanan = layanan,
                            isAdmin = isAdmin,
                            onEdit = {
                                layananDiedit = layanan
                                formTerbuka = true
                            },
                            onHapus = { layananDihapus = layanan }
                        )
                    }
                }
            }
        }
    }

    if (formTerbuka) {
        LayananFormDialog(
            awal = layananDiedit,
            isLoading = state.isLoading,
            onDismiss = { formTerbuka = false },
            onSimpan = { nama, durasi, harga, deskripsi ->
                viewModel.simpan(layananDiedit?.id, nama, durasi, harga, deskripsi) { formTerbuka = false }
            }
        )
    }

    layananDihapus?.let { layanan ->
        AlertDialog(
            onDismissRequest = { layananDihapus = null },
            title = { Text("Hapus layanan?") },
            text = { Text("Layanan \"${layanan.namaLayanan}\" akan dihapus.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.hapus(layanan.id)
                    layananDihapus = null
                }) { Text("Hapus") }
            },
            dismissButton = { TextButton(onClick = { layananDihapus = null }) { Text("Batal") } }
        )
    }
}

@Composable
private fun LayananItem(
    layanan: Layanan,
    isAdmin: Boolean,
    onEdit: () -> Unit,
    onHapus: () -> Unit
) {
    KartuKilat(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IkonBulat("⚡", KuningMuda)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(layanan.namaLayanan, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("Selesai dalam ${layanan.durasiJam} jam", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(formatRupiah(layanan.hargaPerKg), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Text("per kg", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            if (!layanan.deskripsi.isNullOrBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(layanan.deskripsi, style = MaterialTheme.typography.bodySmall)
            }
            if (isAdmin) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onEdit) { Text("Edit") }
                    TextButton(onClick = onHapus) { Text("Hapus") }
                }
            }
        }
    }
}

@Composable
private fun LayananFormDialog(
    awal: Layanan?,
    isLoading: Boolean,
    onDismiss: () -> Unit,
    onSimpan: (String, String, String, String) -> Unit
) {
    var nama by rememberSaveable { mutableStateOf(awal?.namaLayanan ?: "") }
    var durasi by rememberSaveable { mutableStateOf(awal?.durasiJam?.toString() ?: "") }
    var harga by rememberSaveable { mutableStateOf(awal?.hargaPerKg?.let { angkaPolos(it) } ?: "") }
    var deskripsi by rememberSaveable { mutableStateOf(awal?.deskripsi ?: "") }

    // Validasi FR-LAY-06: nama wajib, durasi bilangan bulat > 0, harga > 0
    val durasiValid = (durasi.toIntOrNull() ?: 0) > 0
    val hargaValid = (harga.toDoubleOrNull() ?: 0.0) > 0
    val bisaSimpan = nama.isNotBlank() && durasiValid && hargaValid

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (awal == null) "Tambah Layanan" else "Edit Layanan") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = nama, onValueChange = { nama = it }, label = { Text("Nama layanan *") }, singleLine = true)
                OutlinedTextField(
                    value = durasi, onValueChange = { durasi = it }, label = { Text("Durasi (jam) *") }, singleLine = true,
                    isError = durasi.isNotEmpty() && !durasiValid,
                    supportingText = { if (durasi.isNotEmpty() && !durasiValid) Text("Durasi harus bilangan bulat lebih dari 0") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                OutlinedTextField(
                    value = harga, onValueChange = { harga = it }, label = { Text("Harga per kg *") }, singleLine = true,
                    isError = harga.isNotEmpty() && !hargaValid,
                    supportingText = { if (harga.isNotEmpty() && !hargaValid) Text("Harga harus lebih dari 0") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )
                OutlinedTextField(value = deskripsi, onValueChange = { deskripsi = it }, label = { Text("Deskripsi (opsional)") })
            }
        },
        confirmButton = {
            TextButton(enabled = !isLoading && bisaSimpan, onClick = { onSimpan(nama, durasi, harga, deskripsi) }) {
                Text(if (isLoading) "Menyimpan..." else "Simpan")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}
