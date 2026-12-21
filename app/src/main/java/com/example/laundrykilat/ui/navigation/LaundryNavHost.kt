package com.example.laundrykilat.ui.navigation

import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.laundrykilat.data.local.TokenManager
import com.example.laundrykilat.ui.screen.auth.LoginScreen
import com.example.laundrykilat.ui.screen.auth.RegisterScreen
import com.example.laundrykilat.ui.screen.dashboard.DashboardScreen
import com.example.laundrykilat.viewmodel.AuthViewModel
import com.example.laundrykilat.viewmodel.AuthViewModelFactory
import kotlinx.coroutines.flow.first

enum class Halaman {
    Splash,
    Login,
    Register,
    Dashboard
}

@Composable
fun LaundryNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    val context = LocalContext.current
    val tokenManager = remember { TokenManager(context.applicationContext) }
    val authViewModel: AuthViewModel = viewModel(factory = AuthViewModelFactory(context))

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
            val session by tokenManager.session.collectAsState(initial = null)
            DashboardScreen(
                nama = session?.nama ?: "",
                role = session?.role ?: "",
                onMenuClick = { menu ->
                    Toast.makeText(context, "$menu segera hadir", Toast.LENGTH_SHORT).show()
                },
                onLogout = {
                    authViewModel.logout {
                        navController.navigate(Halaman.Login.name) {
                            popUpTo(Halaman.Dashboard.name) { inclusive = true }
                        }
                    }
                }
            )
        }
    }
}
