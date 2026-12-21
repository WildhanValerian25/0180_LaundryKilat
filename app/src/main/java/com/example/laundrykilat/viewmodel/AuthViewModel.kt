package com.example.laundrykilat.viewmodel

import android.content.Context
import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.laundrykilat.data.local.TokenManager
import com.example.laundrykilat.data.remote.RetrofitClient
import com.example.laundrykilat.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val registerSuccess: String? = null,
    val loggedInRole: String? = null
)

class AuthViewModel(private val repository: AuthRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Email dan password wajib diisi") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.login(email.trim(), password)
                .onSuccess { user ->
                    _uiState.update { it.copy(isLoading = false, loggedInRole = user.role) }
                }
                .onFailure { e ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = e.message) }
                }
        }
    }

    fun register(nama: String, email: String, password: String, noHp: String) {
        val error = when {
            nama.isBlank() || email.isBlank() || password.isBlank() -> "Nama, email, dan password wajib diisi"
            !Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() -> "Format email tidak valid"
            password.length < 6 -> "Password minimal 6 karakter"
            else -> null
        }
        if (error != null) {
            _uiState.update { it.copy(errorMessage = error) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.register(nama.trim(), email.trim(), password, noHp.ifBlank { null })
                .onSuccess { pesan ->
                    _uiState.update { it.copy(isLoading = false, registerSuccess = pesan) }
                }
                .onFailure { e ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = e.message) }
                }
        }
    }

    fun logout(onDone: () -> Unit) {
        viewModelScope.launch {
            repository.logout()
            _uiState.value = AuthUiState()
            onDone()
        }
    }

    // Dipanggil setelah navigasi/pesan ditampilkan supaya tidak terpicu dua kali
    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, registerSuccess = null, loggedInRole = null) }
    }
}

class AuthViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val tokenManager = TokenManager(context.applicationContext)
        val repository = AuthRepository(RetrofitClient.apiService, tokenManager)
        return AuthViewModel(repository) as T
    }
}
