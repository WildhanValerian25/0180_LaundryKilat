package com.example.laundrykilat.ui.screen.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

// Menu berbeda untuk setiap role (role-based UI)
private fun menuUntuk(role: String): List<String> = when (role) {
    "admin" -> listOf("Kelola Layanan Express", "Kelola Pesanan", "Jadwal Antar-Jemput", "Kelola Pengguna & Kurir")
    "kurir" -> listOf("Tugas Antar-Jemput Saya")
    else -> listOf("Pesan Laundry", "Pesanan Saya", "Alamat Saya")
}

private fun judulRole(role: String): String = when (role) {
    "admin" -> "Dashboard Admin"
    "kurir" -> "Dashboard Kurir"
    else -> "Dashboard Pelanggan"
}

@Composable
fun DashboardScreen(
    nama: String,
    role: String,
    onMenuClick: (String) -> Unit,
    onLogout: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(judulRole(role), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text("Halo, $nama", style = MaterialTheme.typography.bodyLarge)
        Spacer(Modifier.height(8.dp))

        menuUntuk(role).forEach { menu ->
            Card(
                onClick = { onMenuClick(menu) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(menu, modifier = Modifier.padding(20.dp), style = MaterialTheme.typography.titleMedium)
            }
        }

        Spacer(Modifier.height(8.dp))
        OutlinedButton(onClick = onLogout, modifier = Modifier.fillMaxWidth()) {
            Text("Logout")
        }
    }
}
