package com.example.laundrykilat.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.laundrykilat.data.model.Alamat
import com.example.laundrykilat.data.model.AlamatRequest
import com.example.laundrykilat.data.remote.RetrofitClient
import com.example.laundrykilat.data.repository.AlamatRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AlamatUiState(
    val daftar: List<Alamat> = emptyList(),
    val search: String = "",
    val isLoading: Boolean = false,
    val pesan: String? = null
)

class AlamatViewModel(private val repository: AlamatRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(AlamatUiState())
    val uiState: StateFlow<AlamatUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    init {
        muat()
    }

    fun muat() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            repository.getAll(_uiState.value.search)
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

    fun simpan(id: Int?, label: String, alamatLengkap: String, catatan: String, onBerhasil: () -> Unit) {
        if (label.isBlank() || alamatLengkap.isBlank()) {
            _uiState.update { it.copy(pesan = "Label dan alamat lengkap wajib diisi") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val request = AlamatRequest(label.trim(), alamatLengkap.trim(), catatan.ifBlank { null })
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

class AlamatViewModelFactory : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return AlamatViewModel(AlamatRepository(RetrofitClient.apiService)) as T
    }
}
