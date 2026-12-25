package com.example.laundrykilat.ui.screen.pengguna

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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.laundrykilat.ui.component.HeaderHalaman
import com.example.laundrykilat.ui.component.KartuKilat
import com.example.laundrykilat.ui.component.KosongState
import com.example.laundrykilat.ui.component.LocalPesan
import androidx.compose.foundation.layout.width
import com.example.laundrykilat.data.model.Pengguna
import com.example.laundrykilat.ui.component.IkonBulat
import com.example.laundrykilat.ui.component.LabelPil
import com.example.laundrykilat.ui.theme.AquaMuda
import com.example.laundrykilat.ui.theme.BiruMuda
import com.example.laundrykilat.ui.theme.TeksGelap
import com.example.laundrykilat.ui.theme.UnguMuda
import com.example.laundrykilat.ui.component.FilterChipRow
import com.example.laundrykilat.ui.component.PilihanDropdown
import com.example.laundrykilat.viewmodel.PenggunaViewModel

private val SEMUA_ROLE = listOf("admin", "kurir", "pelanggan")

private fun labelRole(role: String) = role.replaceFirstChar { it.uppercase() }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PenggunaScreen(
    viewModel: PenggunaViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val pesanUi = LocalPesan.current

    var formTerbuka by remember { mutableStateOf(false) }
    var penggunaDiedit by remember { mutableStateOf<Pengguna?>(null) }
    var penggunaDihapus by remember { mutableStateOf<Pengguna?>(null) }

    LaunchedEffect(state.pesan) {
        state.pesan?.let {
            pesanUi.tampil(it)
            viewModel.pesanDitampilkan()
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        topBar = {
            HeaderHalaman(judul = "Kelola Pengguna", subjudul = "Akun admin, kurir, dan pelanggan", emoji = "👥", onBack = onBack)
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(onClick = {
                penggunaDiedit = null
                formTerbuka = true
            }) { Text("+ Tambah Akun") }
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
                label = { Text("Cari nama / email") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            FilterChipRow(opsi = SEMUA_ROLE, terpilih = state.filterRole, onPilih = viewModel::ubahFilter, label = ::labelRole)
            Spacer(Modifier.height(8.dp))

            when {
                state.isLoading && state.daftar.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
                state.daftar.isEmpty() -> KosongState("👥", "Tidak ada pengguna", "Coba ubah kata kunci atau filter role.")
                else -> LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 88.dp)
                ) {
                    items(state.daftar, key = { it.id }) { pengguna ->
                        KartuKilat(Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    val (emoji, warna) = when (pengguna.role) {
                                        "admin" -> "🛡️" to UnguMuda
                                        "kurir" -> "🛵" to AquaMuda
                                        else -> "👤" to BiruMuda
                                    }
                                    IkonBulat(emoji, warna)
                                    Spacer(Modifier.width(12.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(pengguna.nama, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        Text(pengguna.email, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(pengguna.noHp ?: "tanpa no. HP", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    LabelPil(labelRole(pengguna.role), warna, TeksGelap)
                                }
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                    TextButton(onClick = {
                                        penggunaDiedit = pengguna
                                        formTerbuka = true
                                    }) { Text("Edit") }
                                    TextButton(onClick = { penggunaDihapus = pengguna }) { Text("Hapus") }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (formTerbuka) {
        PenggunaFormDialog(
            awal = penggunaDiedit,
            isLoading = state.isLoading,
            onDismiss = { formTerbuka = false },
            onSimpan = { nama, email, password, noHp, role ->
                viewModel.simpan(penggunaDiedit?.id, nama, email, password, noHp, role) { formTerbuka = false }
            }
        )
    }

    penggunaDihapus?.let { pengguna ->
        AlertDialog(
            onDismissRequest = { penggunaDihapus = null },
            title = { Text("Hapus akun?") },
            text = { Text("Akun ${pengguna.nama} (${labelRole(pengguna.role)}) akan dihapus.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.hapus(pengguna.id)
                    penggunaDihapus = null
                }) { Text("Hapus") }
            },
            dismissButton = { TextButton(onClick = { penggunaDihapus = null }) { Text("Batal") } }
        )
    }
}

@Composable
private fun PenggunaFormDialog(
    awal: Pengguna?,
    isLoading: Boolean,
    onDismiss: () -> Unit,
    onSimpan: (String, String, String, String, String) -> Unit
) {
    var nama by remember { mutableStateOf(awal?.nama ?: "") }
    var email by remember { mutableStateOf(awal?.email ?: "") }
    var password by remember { mutableStateOf("") }
    var noHp by remember { mutableStateOf(awal?.noHp ?: "") }
    var role by remember { mutableStateOf(awal?.role ?: "kurir") }

    val emailValid = android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()
    // Akun baru wajib password >= 6; saat edit boleh kosong (tidak diganti)
    val passwordValid = if (awal == null) password.length >= 6 else password.isEmpty() || password.length >= 6
    val bisaSimpan = nama.isNotBlank() && emailValid && passwordValid

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (awal == null) "Tambah Akun" else "Edit Akun") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = nama, onValueChange = { nama = it }, label = { Text("Nama *") }, singleLine = true)
                OutlinedTextField(
                    value = email, onValueChange = { email = it }, label = { Text("Email *") }, singleLine = true,
                    isError = email.isNotEmpty() && !emailValid,
                    supportingText = { if (email.isNotEmpty() && !emailValid) Text("Format email tidak valid") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text(if (awal == null) "Password *" else "Password baru (kosongkan jika tetap)") },
                    isError = password.isNotEmpty() && !passwordValid,
                    supportingText = { if (password.isNotEmpty() && !passwordValid) Text("Password minimal 6 karakter") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation()
                )
                OutlinedTextField(
                    value = noHp, onValueChange = { noHp = it }, label = { Text("No. HP (opsional)") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
                )
                PilihanDropdown(
                    label = "Role",
                    opsi = SEMUA_ROLE,
                    terpilih = role,
                    teks = ::labelRole,
                    onPilih = { role = it }
                )
            }
        },
        confirmButton = {
            TextButton(enabled = !isLoading && bisaSimpan, onClick = { onSimpan(nama, email, password, noHp, role) }) {
                Text(if (isLoading) "Menyimpan..." else "Simpan")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}
