package com.example.laundrykilat.ui.screen.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.laundrykilat.ui.component.LabelPil
import com.example.laundrykilat.ui.theme.AquaMuda
import com.example.laundrykilat.ui.theme.BiruMuda
import com.example.laundrykilat.ui.theme.BiruTua
import com.example.laundrykilat.ui.theme.KuningMuda
import com.example.laundrykilat.ui.theme.TeksGelap
import com.example.laundrykilat.viewmodel.AuthViewModel

@Composable
fun LoginScreen(
    viewModel: AuthViewModel,
    onLoginSuccess: (role: String) -> Unit,
    onRegisterClick: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var lihatPassword by rememberSaveable { mutableStateOf(false) }

    // Pindah ke dashboard setelah login berhasil
    LaunchedEffect(state.loggedInRole) {
        state.loggedInRole?.let { role ->
            onLoginSuccess(role)
            viewModel.clearMessages()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        HeaderAuth("Laundry Kilat", "Cucian bersih secepat kilat, dijemput & diantar")

        // Kartu form "mengambang" di atas header
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
            modifier = Modifier
                .padding(horizontal = 20.dp)
                .offset(y = (-48).dp)
                .fillMaxWidth()
        ) {
            Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text("Masuk", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = TeksGelap)
                Text("Selamat datang kembali! Silakan masuk ke akunmu.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

                KolomInput(
                    value = email, onValueChange = { email = it }, label = "Email", emoji = "✉️",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                )
                KolomInput(
                    value = password, onValueChange = { password = it }, label = "Password", emoji = "🔒",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    visualTransformation = if (lihatPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        TextButton(onClick = { lihatPassword = !lihatPassword }) {
                            Text(if (lihatPassword) "Sembunyi" else "Lihat")
                        }
                    }
                )

                state.errorMessage?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }

                Button(
                    onClick = { viewModel.login(email, password) },
                    enabled = !state.isLoading,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    if (state.isLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp, color = Color.White)
                    } else {
                        Text("Masuk", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        // Keunggulan layanan
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .offset(y = (-28).dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
        ) {
            LabelPil("⚡ Mulai 3 Jam", KuningMuda, TeksGelap)
            LabelPil("🛵 Antar-Jemput", BiruMuda, BiruTua)
            LabelPil("🧺 Wangi", AquaMuda, TeksGelap)
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Belum punya akun?", color = MaterialTheme.colorScheme.onSurfaceVariant)
            TextButton(onClick = {
                viewModel.clearMessages()
                onRegisterClick()
            }) {
                Text("Daftar sekarang", fontWeight = FontWeight.Bold)
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}
