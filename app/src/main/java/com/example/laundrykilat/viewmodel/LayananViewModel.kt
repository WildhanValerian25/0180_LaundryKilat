package com.example.laundrykilat.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.laundrykilat.data.model.Layanan
import com.example.laundrykilat.data.model.LayananRequest
import com.example.laundrykilat.data.remote.RetrofitClient
import com.example.laundrykilat.data.repository.LayananRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LayananUiState(
    val daftar: List<Layanan> = emptyList(),
    val search: String = "",
    val isLoading: Boolean = false,
    val pesan: String? = null
)

class LayananViewModel(private val repository: LayananRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(LayananUiState())
    val uiState: StateFlow<LayananUiState> = _uiState.asStateFlow()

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

    // Search dengan jeda 400 ms supaya tidak request di setiap ketikan
    fun ubahSearch(teks: String) {
        _uiState.update { it.copy(search = teks) }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(400)
            muat()
        }
    }

    fun simpan(id: Int?, nama: String, durasi: String, harga: String, deskripsi: String, onBerhasil: () -> Unit) {
        val durasiJam = durasi.toIntOrNull()
        val hargaKg = harga.toDoubleOrNull()
        val error = when {
            nama.isBlank() -> "Nama layanan wajib diisi"
            durasiJam == null || durasiJam <= 0 -> "Durasi harus angka bulat lebih dari 0"
            hargaKg == null || hargaKg <= 0 -> "Harga per kg harus lebih dari 0"
            else -> null
        }
        if (error != null) {
            _uiState.update { it.copy(pesan = error) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val request = LayananRequest(nama.trim(), durasiJam!!, hargaKg!!, deskripsi.ifBlank { null })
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

class LayananViewModelFactory : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return LayananViewModel(LayananRepository(RetrofitClient.apiService)) as T
    }
}
