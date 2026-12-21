package com.example.laundrykilat.ui.navigation

import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.laundrykilat.data.local.TokenManager
import com.example.laundrykilat.ui.screen.alamat.AlamatScreen
import com.example.laundrykilat.ui.screen.auth.LoginScreen
import com.example.laundrykilat.ui.screen.auth.RegisterScreen
import com.example.laundrykilat.ui.screen.dashboard.DashboardScreen
import com.example.laundrykilat.ui.screen.layanan.LayananScreen
import com.example.laundrykilat.viewmodel.AlamatViewModel
import com.example.laundrykilat.viewmodel.AlamatViewModelFactory
import com.example.laundrykilat.viewmodel.AuthViewModel
import com.example.laundrykilat.viewmodel.AuthViewModelFactory
import com.example.laundrykilat.viewmodel.LayananViewModel
import com.example.laundrykilat.viewmodel.LayananViewModelFactory
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

enum class Halaman {
    Splash,
    Login,
    Register,
    Dashboard,
    Layanan,
    Alamat
}

private val halamanTanpaLogin = listOf(Halaman.Splash.name, Halaman.Login.name, Halaman.Register.name)

@Composable
fun LaundryNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    val context = LocalContext.current
    val tokenManager = remember { TokenManager(context.applicationContext) }
    val authViewModel: AuthViewModel = viewModel(factory = AuthViewModelFactory(context))
    val session by tokenManager.session.collectAsState(initial = null)
    var logoutManual by remember { mutableStateOf(false) }

    // Jika sesi terhapus (refresh token kedaluwarsa), kembali ke halaman Login
    LaunchedEffect(Unit) {
        tokenManager.session.map { it != null }.distinctUntilChanged().collect { masihLogin ->
            val rute = navController.currentDestination?.route
            if (!masihLogin && rute != null && rute !in halamanTanpaLogin) {
                if (!logoutManual) {
                    Toast.makeText(context, "Sesi berakhir, silakan login ulang", Toast.LENGTH_SHORT).show()
                }
                navController.navigate(Halaman.Login.name) {
                    popUpTo(navController.graph.id) { inclusive = true }
                    launchSingleTop = true
                }
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = Halaman.Splash.name,
        modifier = modifier
    ) {
        // Cek sesi: kalau masih login langsung ke dashboard, kalau belum ke Login
        composable(Halaman.Splash.name) {
            LaunchedEffect(Unit) {
                val tujuan = if (tokenManager.session.first() != null) Halaman.Dashboard else Halaman.Login
                navController.navigate(tujuan.name) {
                    popUpTo(Halaman.Splash.name) { inclusive = true }
                }
            }
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }

        composable(Halaman.Login.name) {
            LoginScreen(
                viewModel = authViewModel,
                onLoginSuccess = {
                    logoutManual = false
                    navController.navigate(Halaman.Dashboard.name) {
                        popUpTo(Halaman.Login.name) { inclusive = true }
                    }
                },
                onRegisterClick = { navController.navigate(Halaman.Register.name) }
            )
        }

        composable(Halaman.Register.name) {
            RegisterScreen(
                viewModel = authViewModel,
                onRegisterSuccess = { navController.popBackStack() },
                onBackToLogin = { navController.popBackStack() }
            )
        }

        composable(Halaman.Dashboard.name) {
            DashboardScreen(
                nama = session?.nama ?: "",
                role = session?.role ?: "",
                onMenuClick = { menu ->
                    when (menu) {
                        "Kelola Layanan Express" -> navController.navigate(Halaman.Layanan.name)
                        "Alamat Saya" -> navController.navigate(Halaman.Alamat.name)
                        else -> Toast.makeText(context, "$menu segera hadir", Toast.LENGTH_SHORT).show()
                    }
                },
                onLogout = {
                    logoutManual = true
                    authViewModel.logout {
                        navController.navigate(Halaman.Login.name) {
                            popUpTo(navController.graph.id) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                }
            )
        }

        composable(Halaman.Layanan.name) {
            val layananViewModel: LayananViewModel = viewModel(factory = LayananViewModelFactory())
            LayananScreen(
                viewModel = layananViewModel,
                isAdmin = session?.role == "admin",
                onBack = { navController.popBackStack() }
            )
        }

        composable(Halaman.Alamat.name) {
            val alamatViewModel: AlamatViewModel = viewModel(factory = AlamatViewModelFactory())
            AlamatScreen(
                viewModel = alamatViewModel,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
