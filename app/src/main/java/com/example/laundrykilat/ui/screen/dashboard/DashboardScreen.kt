package com.example.laundrykilat.ui.screen.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.laundrykilat.ui.component.HeaderGradasi
import com.example.laundrykilat.ui.component.IkonBulat
import com.example.laundrykilat.ui.component.LabelPil
import com.example.laundrykilat.ui.theme.AquaMuda
import com.example.laundrykilat.ui.theme.BiruMuda
import com.example.laundrykilat.ui.theme.HijauMuda
import com.example.laundrykilat.ui.theme.KuningMuda
import com.example.laundrykilat.ui.theme.KuningPetir
import com.example.laundrykilat.ui.theme.TeksGelap
import com.example.laundrykilat.ui.theme.UnguMuda

// Judul menu harus sama dengan yang dipakai di LaundryNavHost
private data class MenuDashboard(
    val judul: String,
    val deskripsi: String,
    val emoji: String,
    val warna: Color
)

// Menu berbeda untuk setiap role (role-based UI)
private fun menuUntuk(role: String): List<MenuDashboard> = when (role) {
    "admin" -> listOf(
        MenuDashboard("Kelola Pesanan", "Timbang, ubah status, pantau cucian", "🧺", BiruMuda),
        MenuDashboard("Jadwal Antar-Jemput", "Tugaskan kurir ke pelanggan", "🛵", AquaMuda),
        MenuDashboard("Kelola Layanan Express", "Paket 3, 6, dan 12 jam", "⚡", KuningMuda),
        MenuDashboard("Kelola Pengguna & Kurir", "Akun admin, kurir, pelanggan", "👥", UnguMuda),
        MenuDashboard("Profil Saya", "Ubah nama, no. HP, password", "👤", HijauMuda)
    )
    "kurir" -> listOf(
        MenuDashboard("Tugas Antar-Jemput Saya", "Mulai tugas & unggah foto bukti", "🛵", AquaMuda),
        MenuDashboard("Profil Saya", "Ubah nama, no. HP, password", "👤", HijauMuda)
    )
    else -> listOf(
        MenuDashboard("Pesan Laundry", "Pilih paket, kami jemput", "⚡", KuningMuda),
        MenuDashboard("Pesanan Saya", "Lacak status cucianmu", "🧺", BiruMuda),
        MenuDashboard("Layanan Express", "Lihat paket & harga", "🏷️", AquaMuda),
        MenuDashboard("Alamat Saya", "Alamat penjemputan", "📍", HijauMuda),
        MenuDashboard("Profil Saya", "Ubah nama, no. HP, password", "👤", UnguMuda)
    )
}

private fun labelRole(role: String): String = when (role) {
    "admin" -> "Admin"
    "kurir" -> "Kurir"
    else -> "Pelanggan"
}

private fun sapaan(role: String): String = when (role) {
    "admin" -> "Pantau operasional laundry hari ini."
    "kurir" -> "Siap antar-jemput cucian hari ini?"
    else -> "Mau cuci apa hari ini?"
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
            .verticalScroll(rememberScrollState())
    ) {
        // ---------- Header ----------
        HeaderGradasi {
            Column(Modifier.padding(start = 24.dp, end = 12.dp, top = 20.dp, bottom = 64.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    LabelPil(labelRole(role), Color.White.copy(alpha = 0.2f), Color.White)
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = onLogout) { Text("Keluar", color = Color.White) }
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    "Halo, ${nama.ifBlank { "Pengguna" }} 👋",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(sapaan(role), style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.85f))
            }
        }

        Column(
            modifier = Modifier
                .offset(y = (-40).dp)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // ---------- Banner promo ----------
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                    IkonBulat("⚡", KuningPetir, 52.dp)
                    Spacer(Modifier.padding(horizontal = 8.dp))
                    Column {
                        Text("Laundry Kilat", fontWeight = FontWeight.Bold, color = TeksGelap)
                        Text(
                            "Cuci selesai mulai 3 jam, dijemput & diantar kurir.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Text("Menu", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = TeksGelap)

            // ---------- Grid menu 2 kolom ----------
            menuUntuk(role).chunked(2).forEach { baris ->
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    baris.forEach { menu ->
                        KartuMenu(menu, Modifier.weight(1f)) { onMenuClick(menu.judul) }
                    }
                    if (baris.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun KartuMenu(menu: MenuDashboard, modifier: Modifier, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier.height(172.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IkonBulat(menu.emoji, menu.warna)
            Text(
                menu.judul,
                fontWeight = FontWeight.Bold,
                color = TeksGelap,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                menu.deskripsi,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
