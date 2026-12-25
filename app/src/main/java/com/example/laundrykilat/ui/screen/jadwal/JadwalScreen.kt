package com.example.laundrykilat.ui.screen.jadwal

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.laundrykilat.ui.component.HeaderHalaman
import com.example.laundrykilat.ui.component.KartuKilat
import com.example.laundrykilat.ui.component.KosongState
import com.example.laundrykilat.ui.component.LocalPesan
import com.example.laundrykilat.data.model.Jadwal
import com.example.laundrykilat.data.model.Pengguna
import com.example.laundrykilat.data.model.Pesanan
import com.example.laundrykilat.ui.component.FilterChipRow
import com.example.laundrykilat.ui.component.PilihanDropdown
import com.example.laundrykilat.ui.component.StatusChip
import com.example.laundrykilat.ui.util.formatWaktu
import com.example.laundrykilat.ui.util.labelStatus
import com.example.laundrykilat.viewmodel.JadwalViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val STATUS_JADWAL = listOf("dijadwalkan", "berjalan", "selesai")
private val JENIS_JADWAL = listOf("jemput", "antar")
private val FORMAT_WAKTU_FORM = Regex("""\d{4}-\d{2}-\d{2} \d{2}:\d{2}""")

private fun tanggalDariHariIni(tambahHari: Int): String =
    SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(System.currentTimeMillis() + tambahHari * 24L * 60 * 60 * 1000))

private fun labelJenis(jenis: String) = jenis.replaceFirstChar { it.uppercase() }

// "yyyy-MM-dd HH:mm" -> format yang diminta API
private fun waktuDefault(): String =
    SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date(System.currentTimeMillis() + 60 * 60 * 1000))

private fun waktuUntukForm(iso: String): String = try {
    val parser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US).apply {
        timeZone = java.util.TimeZone.getTimeZone("UTC")
    }
    SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(parser.parse(iso)!!)
} catch (e: Exception) {
    waktuDefault()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JadwalScreen(
    viewModel: JadwalViewModel,
    isAdmin: Boolean,
    onBack: () -> Unit,
    pesananAwalId: Int? = null // diisi saat admin menekan "Tugaskan Kurir" dari detail pesanan
) {
    val state by viewModel.uiState.collectAsState()
    val pesanUi = LocalPesan.current

    var formBaru by remember { mutableStateOf(pesananAwalId != null) }
    var jadwalDiedit by remember { mutableStateOf<Jadwal?>(null) }
    var jadwalDihapus by remember { mutableStateOf<Jadwal?>(null) }
    var jadwalDiselesaikan by remember { mutableStateOf<Jadwal?>(null) }

    // Ambil foto dari kamera (thumbnail Bitmap) atau galeri (Uri), lalu simpan ke penyimpanan lokal
    val kameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
        val jadwal = jadwalDiselesaikan
        if (bitmap != null && jadwal != null) viewModel.selesaikanDenganKamera(jadwal, bitmap)
        jadwalDiselesaikan = null
    }
    val galeriLauncher = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        val jadwal = jadwalDiselesaikan
        if (uri != null && jadwal != null) viewModel.selesaikanDenganGaleri(jadwal, uri)
        jadwalDiselesaikan = null
    }

    LaunchedEffect(Unit) {
        viewModel.muat()
        if (isAdmin) viewModel.muatPilihan()
    }
    LaunchedEffect(state.pesan) {
        state.pesan?.let {
            pesanUi.tampil(it)
            viewModel.pesanDitampilkan()
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        topBar = {
            HeaderHalaman(judul = if (isAdmin) "Jadwal Antar-Jemput" else "Tugas Saya", subjudul = if (isAdmin) "Tugaskan kurir ke pelanggan" else "Jemput & antar cucian pelanggan", emoji = "🛵", onBack = onBack)
        },
        floatingActionButton = {
            if (isAdmin) {
                ExtendedFloatingActionButton(onClick = { formBaru = true }) { Text("+ Buat Jadwal") }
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
                label = { Text("Cari pelanggan / alamat") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            FilterChipRow(opsi = STATUS_JADWAL, terpilih = state.filterStatus, onPilih = viewModel::ubahFilter)
            Spacer(Modifier.height(4.dp))
            FilterChipRow(opsi = JENIS_JADWAL, terpilih = state.filterJenis, onPilih = viewModel::ubahFilterJenis, label = ::labelJenis)
            Spacer(Modifier.height(4.dp))
            // Filter tanggal: Semua / Hari ini / Besok
            val hariIni = tanggalDariHariIni(0)
            val besok = tanggalDariHariIni(1)
            FilterChipRow(
                opsi = listOf(hariIni, besok),
                terpilih = state.filterTanggal,
                onPilih = viewModel::ubahFilterTanggal,
                label = { if (it == hariIni) "Hari ini" else "Besok" }
            )
            Spacer(Modifier.height(8.dp))

            when {
                state.isLoading && state.daftar.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
                state.daftar.isEmpty() -> KosongState(
                    "🛵",
                    if (isAdmin) "Belum ada jadwal" else "Belum ada tugas",
                    if (isAdmin) "Buka pesanan lalu tekan Tugaskan Kurir, atau tekan + Buat Jadwal." else "Tugas antar-jemput dari admin akan muncul di sini."
                )
                else -> LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 88.dp)
                ) {
                    items(state.daftar, key = { it.id }) { jadwal ->
                        JadwalItem(
                            jadwal = jadwal,
                            isAdmin = isAdmin,
                            isLoading = state.isLoading,
                            bacaFoto = viewModel::bacaFoto,
                            onEdit = { jadwalDiedit = jadwal },
                            onHapus = { jadwalDihapus = jadwal },
                            onMulai = { viewModel.mulai(jadwal.id) },
                            onSelesai = { jadwalDiselesaikan = jadwal }
                        )
                    }
                }
            }
        }
    }

    if (formBaru) {
        JadwalBaruDialog(
            pilihanPesanan = state.pilihanPesanan,
            pilihanKurir = state.pilihanKurir,
            pesananAwalId = pesananAwalId,
            onDismiss = { formBaru = false },
            onSimpan = { pesanan, kurirId, waktu -> viewModel.buat(pesanan, kurirId, waktu) { formBaru = false } }
        )
    }

    jadwalDiedit?.let { jadwal ->
        JadwalUbahDialog(
            jadwal = jadwal,
            pilihanKurir = state.pilihanKurir,
            onDismiss = { jadwalDiedit = null },
            onSimpan = { kurirId, waktu -> viewModel.ubah(jadwal.id, kurirId, waktu) { jadwalDiedit = null } }
        )
    }

    jadwalDihapus?.let { jadwal ->
        AlertDialog(
            onDismissRequest = { jadwalDihapus = null },
            title = { Text("Hapus jadwal?") },
            text = { Text("Jadwal ${jadwal.jenis} pesanan #${jadwal.pesananId} akan dihapus.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.hapus(jadwal.id)
                    jadwalDihapus = null
                }) { Text("Hapus") }
            },
            dismissButton = { TextButton(onClick = { jadwalDihapus = null }) { Text("Batal") } }
        )
    }

    // Kurir memilih sumber foto bukti sebelum menyelesaikan tugas
    jadwalDiselesaikan?.let { jadwal ->
        AlertDialog(
            onDismissRequest = { jadwalDiselesaikan = null },
            title = { Text("Foto Bukti ${jadwal.jenis.replaceFirstChar { it.uppercase() }}") },
            text = { Text("Ambil foto cucian sebagai bukti. Foto disimpan di penyimpanan HP.") },
            confirmButton = {
                TextButton(onClick = { kameraLauncher.launch(null) }) { Text("Kamera") }
            },
            dismissButton = {
                TextButton(onClick = {
                    galeriLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }) { Text("Galeri") }
            }
        )
    }
}

@Composable
private fun JadwalItem(
    jadwal: Jadwal,
    isAdmin: Boolean,
    isLoading: Boolean,
    bacaFoto: (String?) -> android.graphics.Bitmap?,
    onEdit: () -> Unit,
    onHapus: () -> Unit,
    onMulai: () -> Unit,
    onSelesai: () -> Unit
) {
    val foto = remember(jadwal.fotoBukti) { bacaFoto(jadwal.fotoBukti) }

    KartuKilat(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "${jadwal.jenis.uppercase()} • Pesanan #${jadwal.pesananId}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                StatusChip(jadwal.status)
            }
            Text("Pelanggan: ${jadwal.namaPelanggan ?: "-"} (${jadwal.noHpPelanggan ?: "tanpa no. HP"})")
            Text("Alamat: ${jadwal.labelAlamat ?: "-"} - ${jadwal.alamatLengkap ?: "-"}")
            Text("Waktu: ${formatWaktu(jadwal.waktuJadwal)}")
            if (isAdmin) Text("Kurir: ${jadwal.namaKurir ?: "-"}")
            Text("Status pesanan: ${labelStatus(jadwal.statusPesanan ?: "-")}", style = MaterialTheme.typography.bodySmall)

            if (foto != null) {
                Image(
                    bitmap = foto.asImageBitmap(),
                    contentDescription = "Foto bukti",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                )
            } else if (jadwal.fotoBukti != null) {
                // File tidak ada di perangkat ini -> tampilkan placeholder (FR-FILE-04)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                        .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("🖼️", style = MaterialTheme.typography.headlineMedium)
                        Text("Foto bukti tersimpan di HP kurir", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            if (isAdmin && jadwal.status == "dijadwalkan") {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onEdit) { Text("Edit") }
                    TextButton(onClick = onHapus) { Text("Hapus") }
                }
            }
            if (!isAdmin) {
                when (jadwal.status) {
                    "dijadwalkan" -> Button(enabled = !isLoading, onClick = onMulai, modifier = Modifier.fillMaxWidth()) {
                        Text("Mulai ${jadwal.jenis.replaceFirstChar { it.uppercase() }}")
                    }
                    "berjalan" -> OutlinedButton(enabled = !isLoading, onClick = onSelesai, modifier = Modifier.fillMaxWidth()) {
                        Text("Selesai + Foto Bukti")
                    }
                }
            }
        }
    }
}

@Composable
private fun JadwalBaruDialog(
    pilihanPesanan: List<Pesanan>,
    pilihanKurir: List<Pengguna>,
    pesananAwalId: Int?,
    onDismiss: () -> Unit,
    onSimpan: (Pesanan?, Int?, String) -> Unit
) {
    var pesanan by remember { mutableStateOf<Pesanan?>(null) }
    var kurir by remember { mutableStateOf<Pengguna?>(null) }
    var waktu by remember { mutableStateOf(waktuDefault()) }
    val waktuValid = FORMAT_WAKTU_FORM.matches(waktu.trim())

    // Pilih otomatis pesanan yang dibuka dari detail pesanan
    LaunchedEffect(pilihanPesanan) {
        if (pesanan == null && pesananAwalId != null) {
            pesanan = pilihanPesanan.find { it.id == pesananAwalId }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Buat Jadwal Kurir") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                PilihanDropdown(
                    label = "Pesanan *",
                    opsi = pilihanPesanan,
                    terpilih = pesanan,
                    teks = {
                        val jenis = if (it.status == "siap_antar") "Antar" else "Jemput"
                        "#${it.id} ${it.namaPelanggan ?: ""} ($jenis)"
                    },
                    onPilih = { pesanan = it }
                )
                PilihanDropdown(
                    label = "Kurir *",
                    opsi = pilihanKurir,
                    terpilih = kurir,
                    teks = { it.nama },
                    onPilih = { kurir = it }
                )
                OutlinedTextField(
                    value = waktu,
                    onValueChange = { waktu = it },
                    label = { Text("Waktu (yyyy-MM-dd HH:mm) *") },
                    singleLine = true,
                    isError = !waktuValid,
                    supportingText = { if (!waktuValid) Text("Contoh format: 2026-12-23 14:00") }
                )
                Text(
                    "Jenis otomatis: pesanan Menunggu Jemput → jemput, Siap Diantar → antar.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = pesanan != null && kurir != null && waktuValid,
                onClick = { onSimpan(pesanan, kurir?.id, waktu) }
            ) { Text("Simpan") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}

@Composable
private fun JadwalUbahDialog(
    jadwal: Jadwal,
    pilihanKurir: List<Pengguna>,
    onDismiss: () -> Unit,
    onSimpan: (Int?, String) -> Unit
) {
    var kurirId by remember { mutableStateOf<Int?>(jadwal.kurirId) }
    var waktu by remember { mutableStateOf(waktuUntukForm(jadwal.waktuJadwal)) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Ubah Jadwal #${jadwal.id}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                PilihanDropdown(
                    label = "Kurir",
                    opsi = pilihanKurir,
                    terpilih = pilihanKurir.find { it.id == kurirId },
                    teks = { it.nama },
                    onPilih = { kurirId = it.id }
                )
                OutlinedTextField(
                    value = waktu,
                    onValueChange = { waktu = it },
                    label = { Text("Waktu (yyyy-MM-dd HH:mm) *") },
                    singleLine = true,
                    isError = !FORMAT_WAKTU_FORM.matches(waktu.trim()),
                    supportingText = { if (!FORMAT_WAKTU_FORM.matches(waktu.trim())) Text("Contoh format: 2026-12-23 14:00") }
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = kurirId != null && FORMAT_WAKTU_FORM.matches(waktu.trim()),
                onClick = { onSimpan(kurirId, waktu) }
            ) { Text("Simpan") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}
