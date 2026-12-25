package com.example.laundrykilat.ui.screen.pesanan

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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.laundrykilat.ui.component.HeaderHalaman
import com.example.laundrykilat.ui.component.KartuKilat
import com.example.laundrykilat.ui.component.KosongState
import com.example.laundrykilat.ui.component.LocalPesan
import com.example.laundrykilat.data.model.Pesanan
import com.example.laundrykilat.ui.component.FilterChipRow
import com.example.laundrykilat.ui.component.StatusChip
import com.example.laundrykilat.ui.util.SEMUA_STATUS_PESANAN
import com.example.laundrykilat.ui.util.formatRupiah
import com.example.laundrykilat.ui.util.formatWaktu
import com.example.laundrykilat.viewmodel.PesananViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PesananListScreen(
    viewModel: PesananViewModel,
    isAdmin: Boolean,
    bukaFormAwal: Boolean,
    onDetail: (Int) -> Unit,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val pesanUi = LocalPesan.current
    var formTerbuka by rememberSaveable { mutableStateOf(bukaFormAwal) }

    // Muat ulang setiap kali halaman tampil (misalnya setelah kembali dari detail)
    LaunchedEffect(Unit) {
        viewModel.muat()
        if (!isAdmin) viewModel.muatPilihan()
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
            HeaderHalaman(judul = if (isAdmin) "Kelola Pesanan" else "Pesanan Saya", subjudul = if (isAdmin) "Pantau semua cucian pelanggan" else "Lacak status cucianmu", emoji = "🧺", onBack = onBack)
        },
        floatingActionButton = {
            if (!isAdmin) {
                ExtendedFloatingActionButton(onClick = { formTerbuka = true }) { Text("+ Pesan Laundry") }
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
                label = { Text(if (isAdmin) "Cari no. pesanan / pelanggan / layanan" else "Cari no. pesanan / layanan / alamat") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            FilterChipRow(opsi = SEMUA_STATUS_PESANAN, terpilih = state.filterStatus, onPilih = viewModel::ubahFilter)
            Spacer(Modifier.height(8.dp))

            when {
                state.isLoading && state.daftar.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
                state.daftar.isEmpty() -> KosongState("🧺", "Belum ada pesanan", if (isAdmin) "Pesanan pelanggan akan muncul di sini." else "Tekan + Pesan Laundry untuk mulai mencuci secepat kilat.")
                else -> LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 88.dp)
                ) {
                    items(state.daftar, key = { it.id }) { pesanan ->
                        PesananItem(pesanan, isAdmin) { onDetail(pesanan.id) }
                    }
                }
            }
        }
    }

    if (formTerbuka) {
        PesananFormDialog(
            awal = null,
            pilihanLayanan = state.pilihanLayanan,
            pilihanAlamat = state.pilihanAlamat,
            isLoading = state.isLoading,
            onDismiss = { formTerbuka = false },
            onSimpan = { layananId, alamatId, catatan ->
                viewModel.simpan(null, layananId, alamatId, catatan) { formTerbuka = false }
            }
        )
    }
}

@Composable
private fun PesananItem(pesanan: Pesanan, isAdmin: Boolean, onClick: () -> Unit) {
    KartuKilat(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Pesanan #${pesanan.id}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                StatusChip(pesanan.status)
            }
            if (isAdmin) Text("Pelanggan: ${pesanan.namaPelanggan ?: "-"}")
            Text("${pesanan.namaLayanan ?: "-"}  •  ${pesanan.labelAlamat ?: "-"}")
            Text(
                pesanan.totalHarga?.let { "Total: ${formatRupiah(it)}" } ?: "Total: menunggu penimbangan",
                style = MaterialTheme.typography.bodySmall
            )
            Text("Dibuat: ${formatWaktu(pesanan.createdAt)}", style = MaterialTheme.typography.bodySmall)
        }
    }
}
