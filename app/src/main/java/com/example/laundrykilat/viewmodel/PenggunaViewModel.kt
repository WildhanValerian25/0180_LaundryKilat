package com.example.laundrykilat.viewmodel

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.laundrykilat.data.model.Pengguna
import com.example.laundrykilat.data.model.PenggunaRequest
import com.example.laundrykilat.data.remote.RetrofitClient
import com.example.laundrykilat.data.repository.PenggunaRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PenggunaUiState(
    val daftar: List<Pengguna> = emptyList(),
    val search: String = "",
    val filterRole: String? = null,
    val isLoading: Boolean = false,
    val pesan: String? = null
)

class PenggunaViewModel(private val repository: PenggunaRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(PenggunaUiState())
    val uiState: StateFlow<PenggunaUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    init {
        muat()
    }

    fun muat() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val s = _uiState.value
            repository.getAll(s.search, s.filterRole)
                .onSuccess { data -> _uiState.update { it.copy(isLoading = false, daftar = data) } }
                .onFailure { e -> _uiState.update { it.copy(isLoading = false, pesan = e.message) } }
        }
    }

    fun ubahSearch(teks: String) {
        _uiState.update { it.copy(search = teks) }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(400)
            muat()
        }
    }

    fun ubahFilter(role: String?) {
        _uiState.update { it.copy(filterRole = role) }
        muat()
    }

    fun simpan(id: Int?, nama: String, email: String, password: String, noHp: String, role: String, onBerhasil: () -> Unit) {
        val error = when {
            nama.isBlank() || email.isBlank() -> "Nama dan email wajib diisi"
            !Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() -> "Format email tidak valid"
            id == null && password.isBlank() -> "Password wajib diisi untuk akun baru"
            password.isNotBlank() && password.length < 6 -> "Password minimal 6 karakter"
            else -> null
        }
        if (error != null) {
            _uiState.update { it.copy(pesan = error) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val request = PenggunaRequest(nama.trim(), email.trim(), password.ifBlank { null }, noHp.ifBlank { null }, role)
            repository.simpan(id, request)
                .onSuccess { pesan ->
                    _uiState.update { it.copy(isLoading = false, pesan = pesan) }
                    onBerhasil()
                    muat()
                }
                .onFailure { e -> _uiState.update { it.copy(isLoading = false, pesan = e.message) } }
        }
    }

    fun hapus(id: Int) {
        viewModelScope.launch {
            repository.hapus(id)
                .onSuccess { pesan ->
                    _uiState.update { it.copy(pesan = pesan) }
                    muat()
                }
                .onFailure { e -> _uiState.update { it.copy(pesan = e.message) } }
        }
    }

    fun pesanDitampilkan() {
        _uiState.update { it.copy(pesan = null) }
    }
}

class PenggunaViewModelFactory : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return PenggunaViewModel(PenggunaRepository(RetrofitClient.apiService)) as T
    }
}
