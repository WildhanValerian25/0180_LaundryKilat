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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.laundrykilat.ui.component.LocalPesan
import com.example.laundrykilat.ui.theme.TeksGelap
import com.example.laundrykilat.viewmodel.AuthViewModel

@Composable
fun RegisterScreen(
    viewModel: AuthViewModel,
    onRegisterSuccess: () -> Unit,
    onBackToLogin: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val pesanUi = LocalPesan.current
    var nama by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var noHp by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }

    // Setelah registrasi berhasil: tampilkan pesan lalu kembali ke Login
    LaunchedEffect(state.registerSuccess) {
        state.registerSuccess?.let { pesan ->
            pesanUi.tampil("$pesan, silakan login")
            viewModel.clearMessages()
            onRegisterSuccess()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        HeaderAuth("Buat Akun", "Daftar sekali, cuci kapan saja")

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
                Text("Daftar Pelanggan", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = TeksGelap)
                Text("Akun baru otomatis terdaftar sebagai pelanggan.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

                // Pesan validasi tampil di bawah field terkait (FR-AUTH-02)
                val emailValid = android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()
                val errorEmail = when {
                    email.isNotEmpty() && !emailValid -> "Format email tidak valid"
                    state.errorMessage?.contains("email", ignoreCase = true) == true -> state.errorMessage
                    else -> null
                }
                val errorPassword = if (password.isNotEmpty() && password.length < 6) "Password minimal 6 karakter" else null

                KolomInput(value = nama, onValueChange = { nama = it }, label = "Nama lengkap *", emoji = "👤")
                KolomInput(
                    value = email, onValueChange = { email = it }, label = "Email *", emoji = "✉️",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    pesanError = errorEmail
                )
                KolomInput(
                    value = noHp, onValueChange = { noHp = it }, label = "No. HP (opsional)", emoji = "📱",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
                )
                KolomInput(
                    value = password, onValueChange = { password = it }, label = "Password (min. 6 karakter) *", emoji = "🔒",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    visualTransformation = PasswordVisualTransformation(),
                    pesanError = errorPassword
                )

                state.errorMessage?.takeIf { errorEmail != it }?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }

                Button(
                    onClick = { viewModel.register(nama, email, password, noHp) },
                    enabled = !state.isLoading && nama.isNotBlank() && emailValid && password.length >= 6,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    if (state.isLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp, color = Color.White)
                    } else {
                        Text("Daftar", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .offset(y = (-32).dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Sudah punya akun?", color = MaterialTheme.colorScheme.onSurfaceVariant)
            TextButton(onClick = {
                viewModel.clearMessages()
                onBackToLogin()
            }) {
                Text("Masuk", fontWeight = FontWeight.Bold)
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}
