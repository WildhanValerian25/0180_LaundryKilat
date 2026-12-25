package com.example.laundrykilat.ui.screen.alamat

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
import androidx.compose.ui.unit.dp
import com.example.laundrykilat.ui.component.HeaderHalaman
import com.example.laundrykilat.ui.component.KartuKilat
import com.example.laundrykilat.ui.component.KosongState
import com.example.laundrykilat.ui.component.LocalPesan
import androidx.compose.foundation.layout.width
import com.example.laundrykilat.data.model.Alamat
import com.example.laundrykilat.ui.component.IkonBulat
import com.example.laundrykilat.ui.theme.HijauMuda
import com.example.laundrykilat.viewmodel.AlamatViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlamatScreen(
    viewModel: AlamatViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val pesanUi = LocalPesan.current

    var formTerbuka by remember { mutableStateOf(false) }
    var alamatDiedit by remember { mutableStateOf<Alamat?>(null) }
    var alamatDihapus by remember { mutableStateOf<Alamat?>(null) }

    LaunchedEffect(state.pesan) {
        state.pesan?.let {
            pesanUi.tampil(it)
            viewModel.pesanDitampilkan()
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        topBar = {
            HeaderHalaman(judul = "Alamat Saya", subjudul = "Lokasi penjemputan cucian", emoji = "📍", onBack = onBack)
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(onClick = {
                alamatDiedit = null
                formTerbuka = true
            }) { Text("+ Tambah Alamat") }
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
                label = { Text("Cari alamat") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))

            when {
                state.isLoading && state.daftar.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
                state.daftar.isEmpty() -> KosongState("📍", "Belum ada alamat", "Tambahkan alamat supaya kurir tahu ke mana harus menjemput cucianmu.")
                else -> LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 88.dp)
                ) {
                    items(state.daftar, key = { it.id }) { alamat ->
                        AlamatItem(
                            alamat = alamat,
                            onEdit = {
                                alamatDiedit = alamat
                                formTerbuka = true
                            },
                            onHapus = { alamatDihapus = alamat }
                        )
                    }
                }
            }
        }
    }

    if (formTerbuka) {
        AlamatFormDialog(
            awal = alamatDiedit,
            isLoading = state.isLoading,
            onDismiss = { formTerbuka = false },
            onSimpan = { label, alamatLengkap, catatan ->
                viewModel.simpan(alamatDiedit?.id, label, alamatLengkap, catatan) { formTerbuka = false }
            }
        )
    }

    alamatDihapus?.let { alamat ->
        AlertDialog(
            onDismissRequest = { alamatDihapus = null },
            title = { Text("Hapus alamat?") },
            text = { Text("Alamat \"${alamat.label}\" akan dihapus.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.hapus(alamat.id)
                    alamatDihapus = null
                }) { Text("Hapus") }
            },
            dismissButton = { TextButton(onClick = { alamatDihapus = null }) { Text("Batal") } }
        )
    }
}

@Composable
private fun AlamatItem(
    alamat: Alamat,
    onEdit: () -> Unit,
    onHapus: () -> Unit
) {
    KartuKilat(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IkonBulat("📍", HijauMuda)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(alamat.label, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(alamat.alamatLengkap, style = MaterialTheme.typography.bodyMedium)
                }
            }
            if (!alamat.catatan.isNullOrBlank()) {
                Text("Catatan: ${alamat.catatan}", style = MaterialTheme.typography.bodySmall)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onEdit) { Text("Edit") }
                TextButton(onClick = onHapus) { Text("Hapus") }
            }
        }
    }
}

@Composable
private fun AlamatFormDialog(
    awal: Alamat?,
    isLoading: Boolean,
    onDismiss: () -> Unit,
    onSimpan: (String, String, String) -> Unit
) {
    var label by rememberSaveable { mutableStateOf(awal?.label ?: "") }
    var alamatLengkap by rememberSaveable { mutableStateOf(awal?.alamatLengkap ?: "") }
    var catatan by rememberSaveable { mutableStateOf(awal?.catatan ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (awal == null) "Tambah Alamat" else "Edit Alamat") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = label, onValueChange = { label = it }, label = { Text("Label (Rumah, Kos, Kantor) *") }, singleLine = true)
                OutlinedTextField(value = alamatLengkap, onValueChange = { alamatLengkap = it }, label = { Text("Alamat lengkap *") }, minLines = 2)
                OutlinedTextField(value = catatan, onValueChange = { catatan = it }, label = { Text("Catatan untuk kurir (opsional)") })
            }
        },
        confirmButton = {
            TextButton(
                enabled = !isLoading && label.isNotBlank() && alamatLengkap.isNotBlank(), // FR-ALM-06
                onClick = { onSimpan(label, alamatLengkap, catatan) }
            ) {
                Text(if (isLoading) "Menyimpan..." else "Simpan")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}
