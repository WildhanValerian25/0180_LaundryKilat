package com.example.laundrykilat.ui.screen.profil

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.laundrykilat.ui.component.HeaderHalaman
import com.example.laundrykilat.ui.component.KartuKilat
import com.example.laundrykilat.ui.component.KosongState
import com.example.laundrykilat.ui.component.LocalPesan
import com.example.laundrykilat.ui.component.IkonBulat
import com.example.laundrykilat.ui.component.LabelPil
import com.example.laundrykilat.ui.theme.BiruMuda
import com.example.laundrykilat.ui.theme.BiruTua
import com.example.laundrykilat.viewmodel.ProfilViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfilScreen(
    viewModel: ProfilViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val pesanUi = LocalPesan.current
    val profil = state.profil

    // Isi form diisi ulang setiap kali data profil dari server berubah
    var nama by remember(profil) { mutableStateOf(profil?.nama ?: "") }
    var noHp by remember(profil) { mutableStateOf(profil?.noHp ?: "") }
    var passwordLama by remember(profil) { mutableStateOf("") }
    var passwordBaru by remember(profil) { mutableStateOf("") }
    var konfirmasi by remember(profil) { mutableStateOf("") }

    LaunchedEffect(state.pesan) {
        state.pesan?.let {
            pesanUi.tampil(it)
            viewModel.pesanDitampilkan()
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        topBar = {
            HeaderHalaman(judul = "Profil Saya", subjudul = "Data diri dan keamanan akun", emoji = "👤", onBack = onBack)
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Kartu identitas
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    IkonBulat("👤", BiruMuda, 72.dp)
                    Text(profil?.nama ?: "-", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text(profil?.email ?: "-", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    LabelPil((profil?.role ?: "-").replaceFirstChar { it.uppercase() }, BiruMuda, BiruTua)
                }
            }

            Text("Data Diri", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            OutlinedTextField(
                value = nama, onValueChange = { nama = it }, label = { Text("Nama") },
                singleLine = true, modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = noHp, onValueChange = { noHp = it }, label = { Text("No. HP") },
                singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier.fillMaxWidth()
            )

            Text("Ganti Password (opsional)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            OutlinedTextField(
                value = passwordLama, onValueChange = { passwordLama = it }, label = { Text("Password lama") },
                singleLine = true, visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = passwordBaru, onValueChange = { passwordBaru = it }, label = { Text("Password baru (min. 6 karakter)") },
                isError = passwordBaru.isNotEmpty() && passwordBaru.length < 6,
                supportingText = { if (passwordBaru.isNotEmpty() && passwordBaru.length < 6) Text("Password minimal 6 karakter") },
                singleLine = true, visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = konfirmasi, onValueChange = { konfirmasi = it }, label = { Text("Ulangi password baru") },
                isError = konfirmasi.isNotEmpty() && konfirmasi != passwordBaru,
                supportingText = { if (konfirmasi.isNotEmpty() && konfirmasi != passwordBaru) Text("Konfirmasi password tidak sama") },
                singleLine = true, visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(4.dp))
            Button(
                onClick = { viewModel.simpan(nama, noHp, passwordLama, passwordBaru, konfirmasi) },
                enabled = !state.isLoading && nama.isNotBlank() &&
                    (passwordBaru.isEmpty() || (passwordBaru.length >= 6 && konfirmasi == passwordBaru && passwordLama.isNotBlank())),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Text(if (state.isLoading) "Menyimpan..." else "Simpan Perubahan", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
