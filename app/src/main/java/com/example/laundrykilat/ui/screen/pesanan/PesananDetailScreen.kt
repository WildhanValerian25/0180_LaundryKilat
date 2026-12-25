package com.example.laundrykilat.ui.screen.pesanan

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import com.example.laundrykilat.data.model.LogStatus
import com.example.laundrykilat.data.model.Pesanan
import com.example.laundrykilat.ui.component.StatusChip
import com.example.laundrykilat.ui.util.angkaPolos
import com.example.laundrykilat.ui.util.formatRupiah
import com.example.laundrykilat.ui.util.formatWaktu
import com.example.laundrykilat.ui.util.labelStatus
import com.example.laundrykilat.ui.util.statusBerikutnyaAdmin
import com.example.laundrykilat.viewmodel.PesananViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PesananDetailScreen(
    viewModel: PesananViewModel,
    pesananId: Int,
    isAdmin: Boolean,
    onBack: () -> Unit,
    onTugaskanKurir: (Int) -> Unit = {}
) {
    val state by viewModel.uiState.collectAsState()
    val pesanUi = LocalPesan.current
    var dialog by remember { mutableStateOf<String?>(null) } // "ubah", "berat", "batal", "hapus"

    LaunchedEffect(pesananId) {
        viewModel.muatDetail(pesananId)
        if (!isAdmin) viewModel.muatPilihan()
    }
    LaunchedEffect(state.pesan) {
        state.pesan?.let {
            pesanUi.tampil(it)
            viewModel.pesanDitampilkan()
        }
    }
    LaunchedEffect(state.sudahDihapus) {
        if (state.sudahDihapus) onBack()
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        topBar = {
            HeaderHalaman(judul = "Detail Pesanan #$pesananId", subjudul = "Info, aksi, dan riwayat status", emoji = "📋", onBack = onBack)
        }
    ) { padding ->
        val p = state.detail
        if (p == null || p.id != pesananId) {
            Box(Modifier.padding(padding).fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            InfoPesanan(p, isAdmin)
            AksiPesanan(
                pesanan = p,
                isAdmin = isAdmin,
                isLoading = state.isLoading,
                onDialog = { dialog = it },
                onLanjutStatus = { status -> viewModel.ubahStatus(p.id, status) },
                onTugaskanKurir = { onTugaskanKurir(p.id) }
            )

            Text("Riwayat Status", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            TimelineStatus(p.logStatus.orEmpty())

            if (!p.jadwal.isNullOrEmpty()) {
                Text("Jadwal Kurir", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                p.jadwal.forEach { j ->
                    KartuKilat(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(12.dp)) {
                            Text("${j.jenis.replaceFirstChar { it.uppercase() }} oleh ${j.namaKurir ?: "-"}", fontWeight = FontWeight.Bold)
                            Text("Waktu: ${formatWaktu(j.waktuJadwal)}  •  ${labelStatus(j.status)}")
                        }
                    }
                }
            }
        }

        // ---------- Dialog ----------
        when (dialog) {
            "ubah" -> PesananFormDialog(
                awal = p,
                pilihanLayanan = state.pilihanLayanan,
                pilihanAlamat = state.pilihanAlamat,
                isLoading = state.isLoading,
                onDismiss = { dialog = null },
                onSimpan = { layananId, alamatId, catatan ->
                    viewModel.simpan(p.id, layananId, alamatId, catatan) { dialog = null }
                }
            )
            "berat" -> BeratDialog(
                awal = p.beratKg,
                hargaPerKg = p.hargaPerKg ?: 0.0,
                onDismiss = { dialog = null },
                onSimpan = { berat -> viewModel.isiBerat(p.id, berat) { dialog = null } }
            )
            "batal" -> KonfirmasiDialog(
                judul = "Batalkan pesanan?",
                isi = "Pesanan #${p.id} akan dibatalkan.",
                tombol = "Batalkan Pesanan",
                onDismiss = { dialog = null },
                onYa = {
                    if (isAdmin) viewModel.ubahStatus(p.id, "dibatalkan") else viewModel.batal(p.id)
                    dialog = null
                }
            )
            "hapus" -> KonfirmasiDialog(
                judul = "Hapus pesanan?",
                isi = "Data pesanan #${p.id} beserta riwayatnya akan dihapus permanen.",
                tombol = "Hapus",
                onDismiss = { dialog = null },
                onYa = {
                    viewModel.hapus(p.id)
                    dialog = null
                }
            )
        }
    }
}

@Composable
private fun InfoPesanan(p: Pesanan, isAdmin: Boolean) {
    KartuKilat(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(p.namaLayanan ?: "-", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                StatusChip(p.status)
            }
            if (isAdmin) Text("Pelanggan: ${p.namaPelanggan ?: "-"} (${p.noHp ?: "tanpa no. HP"})")
            Text("Alamat: ${p.labelAlamat ?: "-"} - ${p.alamatLengkap ?: "-"}")
            if (!p.catatan.isNullOrBlank()) Text("Catatan: ${p.catatan}")
            Text("Berat: ${p.beratKg?.let { "${angkaPolos(it)} kg" } ?: "belum ditimbang"}")
            Text("Harga: ${p.hargaPerKg?.let { formatRupiah(it) } ?: "-"}/kg")
            Text(
                "Total: ${p.totalHarga?.let { formatRupiah(it) } ?: "-"}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text("Estimasi selesai: ${formatWaktu(p.estimasiSelesai)}")
            Text("Dibuat: ${formatWaktu(p.createdAt)}", style = MaterialTheme.typography.bodySmall)
        }
    }
}

// Tombol aksi menyesuaikan role dan status pesanan
@Composable
private fun AksiPesanan(
    pesanan: Pesanan,
    isAdmin: Boolean,
    isLoading: Boolean,
    onDialog: (String) -> Unit,
    onLanjutStatus: (String) -> Unit,
    onTugaskanKurir: () -> Unit
) {
    // Jenis tugas kurir yang dibutuhkan pesanan ini (alur F-06 no. 1)
    val jenisPerlu = when (pesanan.status) {
        "menunggu_jemput" -> "jemput"
        "siap_antar" -> "antar"
        else -> null
    }
    val sudahAdaJadwal = pesanan.jadwal.orEmpty().any { it.jenis == jenisPerlu }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (isAdmin) {
            if (jenisPerlu != null && !sudahAdaJadwal) {
                Button(onClick = onTugaskanKurir, modifier = Modifier.fillMaxWidth()) {
                    Text("Tugaskan Kurir (${jenisPerlu.replaceFirstChar { it.uppercase() }})")
                }
            }
            if (pesanan.status == "dijemput" || pesanan.status == "dicuci") {
                OutlinedButton(onClick = { onDialog("berat") }, modifier = Modifier.fillMaxWidth()) {
                    Text(if (pesanan.beratKg == null) "Input Berat Cucian" else "Ubah Berat Cucian")
                }
            }
            statusBerikutnyaAdmin(pesanan.status)?.let { berikut ->
                Button(
                    // Status "dicuci" butuh berat cucian terlebih dahulu
                    enabled = !isLoading && !(berikut == "dicuci" && pesanan.beratKg == null),
                    onClick = { onLanjutStatus(berikut) },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Ubah status ke: ${labelStatus(berikut)}") }
            }
            if (pesanan.status == "menunggu_jemput") {
                OutlinedButton(onClick = { onDialog("batal") }, modifier = Modifier.fillMaxWidth()) { Text("Batalkan Pesanan") }
            }
            // FR-PSN-04: admin hanya dapat menghapus pesanan yang dibatalkan
            if (pesanan.status == "dibatalkan") {
                OutlinedButton(onClick = { onDialog("hapus") }, modifier = Modifier.fillMaxWidth()) { Text("Hapus Pesanan") }
            }
        } else if (pesanan.status == "menunggu_jemput") {
            OutlinedButton(onClick = { onDialog("ubah") }, modifier = Modifier.fillMaxWidth()) { Text("Ubah Pesanan") }
            OutlinedButton(onClick = { onDialog("batal") }, modifier = Modifier.fillMaxWidth()) { Text("Batalkan Pesanan") }
        }
    }
}

// Timeline vertikal riwayat status (dari tabel log_status)
@Composable
private fun TimelineStatus(log: List<LogStatus>) {
    if (log.isEmpty()) {
        Text("Belum ada riwayat")
        return
    }
    Column {
        log.forEachIndexed { index, item ->
            val terakhir = index == log.lastIndex
            Row(verticalAlignment = Alignment.Top) {
                Box(
                    Modifier
                        .padding(top = 4.dp)
                        .size(12.dp)
                        .background(
                            if (terakhir) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                            CircleShape
                        )
                )
                Spacer(Modifier.width(12.dp))
                Column(Modifier.padding(bottom = 12.dp)) {
                    Text(labelStatus(item.status), fontWeight = if (terakhir) FontWeight.Bold else FontWeight.Normal)
                    Text(
                        "${formatWaktu(item.createdAt)} • ${item.namaPengubah ?: "-"}",
                        style = MaterialTheme.typography.bodySmall
                    )
                    if (!item.keterangan.isNullOrBlank()) {
                        Text(item.keterangan, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

@Composable
private fun BeratDialog(
    awal: Double?,
    hargaPerKg: Double,
    onDismiss: () -> Unit,
    onSimpan: (String) -> Unit
) {
    var berat by remember { mutableStateOf(awal?.let { angkaPolos(it) } ?: "") }
    val perkiraan = berat.replace(',', '.').toDoubleOrNull()?.let { it * hargaPerKg }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Input Berat Cucian") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = berat,
                    onValueChange = { berat = it },
                    label = { Text("Berat (kg) *") },
                    isError = berat.isNotEmpty() && !((berat.replace(',', '.').toDoubleOrNull() ?: 0.0) > 0),
                    supportingText = {
                        if (berat.isNotEmpty() && !((berat.replace(',', '.').toDoubleOrNull() ?: 0.0) > 0)) Text("Berat harus lebih dari 0")
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )
                Text("Perkiraan total: ${perkiraan?.let { formatRupiah(it) } ?: "-"}")
                Text("Estimasi selesai dihitung otomatis dari durasi layanan.", style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = {
            TextButton(
                enabled = (berat.replace(',', '.').toDoubleOrNull() ?: 0.0) > 0,
                onClick = { onSimpan(berat) }
            ) { Text("Simpan") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}

@Composable
private fun KonfirmasiDialog(
    judul: String,
    isi: String,
    tombol: String,
    onDismiss: () -> Unit,
    onYa: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(judul) },
        text = { Text(isi) },
        confirmButton = { TextButton(onClick = onYa) { Text(tombol) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Tidak") } }
    )
}
