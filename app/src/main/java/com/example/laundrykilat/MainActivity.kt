package com.example.laundrykilat

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import com.example.laundrykilat.data.remote.RetrofitClient
import com.example.laundrykilat.ui.component.LocalPesan
import com.example.laundrykilat.ui.component.PesanUi
import com.example.laundrykilat.ui.navigation.LaundryNavHost
import com.example.laundrykilat.ui.theme.LaundryKilatTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        RetrofitClient.init(this) // siapkan token untuk interceptor & refresh otomatis
        enableEdgeToEdge()
        setContent {
            LaundryKilatTheme {
                val snackbarHost = remember { SnackbarHostState() }
                val scope = rememberCoroutineScope()
                val pesanUi = remember { PesanUi(snackbarHost, scope) }

                CompositionLocalProvider(LocalPesan provides pesanUi) {
                    Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        snackbarHost = { SnackbarHost(snackbarHost) }
                    ) { innerPadding ->
                        LaundryNavHost(modifier = Modifier.padding(innerPadding))
                    }
                }
            }
        }
    }
}
