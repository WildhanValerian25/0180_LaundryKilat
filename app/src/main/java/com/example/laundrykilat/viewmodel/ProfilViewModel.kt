package com.example.laundrykilat.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.laundrykilat.data.local.TokenManager
import com.example.laundrykilat.data.model.Profil
import com.example.laundrykilat.data.model.ProfilRequest
import com.example.laundrykilat.data.remote.RetrofitClient
import com.example.laundrykilat.data.repository.ProfilRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProfilUiState(
    val profil: Profil? = null,
    val isLoading: Boolean = false,
    val pesan: String? = null,
    val tersimpan: Boolean = false
)

class ProfilViewModel(private val repository: ProfilRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfilUiState())
    val uiState: StateFlow<ProfilUiState> = _uiState.asStateFlow()

    init {
        muat()
    }

    fun muat() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            repository.getProfil()
                .onSuccess { data -> _uiState.update { it.copy(isLoading = false, profil = data) } }
                .onFailure { e -> _uiState.update { it.copy(isLoading = false, pesan = e.message) } }
        }
    }

    fun simpan(nama: String, noHp: String, passwordLama: String, passwordBaru: String, konfirmasi: String) {
        val error = when {
            nama.isBlank() -> "Nama wajib diisi"
            passwordBaru.isNotBlank() && passwordBaru.length < 6 -> "Password baru minimal 6 karakter"
            passwordBaru.isNotBlank() && passwordBaru != konfirmasi -> "Konfirmasi password tidak sama"
            passwordBaru.isNotBlank() && passwordLama.isBlank() -> "Isi password lama untuk mengganti password"
            else -> null
        }
        if (error != null) {
            _uiState.update { it.copy(pesan = error) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val request = ProfilRequest(
                nama = nama.trim(),
                noHp = noHp.ifBlank { null },
                passwordLama = passwordLama.ifBlank { null },
                passwordBaru = passwordBaru.ifBlank { null }
            )
            repository.simpan(request)
                .onSuccess { pesan ->
                    _uiState.update { it.copy(isLoading = false, pesan = pesan, tersimpan = true) }
                    muat()
                }
                .onFailure { e -> _uiState.update { it.copy(isLoading = false, pesan = e.message) } }
        }
    }

    fun pesanDitampilkan() {
        _uiState.update { it.copy(pesan = null, tersimpan = false) }
    }
}

class ProfilViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val repository = ProfilRepository(RetrofitClient.apiService, TokenManager(context.applicationContext))
        return ProfilViewModel(repository) as T
    }
}
