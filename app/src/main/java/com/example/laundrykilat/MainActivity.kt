package com.example.laundrykilat

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.example.laundrykilat.ui.navigation.LaundryNavHost
import com.example.laundrykilat.ui.theme.LaundryKilatTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LaundryKilatTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    LaundryNavHost(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}
