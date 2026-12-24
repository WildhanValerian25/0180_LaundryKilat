package com.example.laundrykilat.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.laundrykilat.data.model.Alamat
import com.example.laundrykilat.data.model.Layanan
import com.example.laundrykilat.data.model.Pesanan
import com.example.laundrykilat.data.model.PesananRequest
import com.example.laundrykilat.data.remote.RetrofitClient
import com.example.laundrykilat.data.repository.AlamatRepository
import com.example.laundrykilat.data.repository.LayananRepository
import com.example.laundrykilat.data.repository.PesananRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PesananUiState(
    val daftar: List<Pesanan> = emptyList(),
    val search: String = "",
    val filterStatus: String? = null,
    val isLoading: Boolean = false,
    val pesan: String? = null,
    val detail: Pesanan? = null,
    val pilihanLayanan: List<Layanan> = emptyList(),
    val pilihanAlamat: List<Alamat> = emptyList(),
    val sudahDihapus: Boolean = false
)

// Dipakai pelanggan (Pesan Laundry, Pesanan Saya) dan admin (Kelola Pesanan)
class PesananViewModel(
    private val repository: PesananRepository,
    private val layananRepository: LayananRepository,
    private val alamatRepository: AlamatRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PesananUiState())
    val uiState: StateFlow<PesananUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    fun muat() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val s = _uiState.value
            repository.getAll(s.search, s.filterStatus)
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

    fun ubahFilter(status: String?) {
        _uiState.update { it.copy(filterStatus = status) }
        muat()
    }

    fun muatDetail(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            repository.getDetail(id)
                .onSuccess { data -> _uiState.update { it.copy(isLoading = false, detail = data) } }
                .onFailure { e -> _uiState.update { it.copy(isLoading = false, pesan = e.message) } }
        }
    }

    // Pilihan layanan & alamat untuk form pesanan pelanggan
    fun muatPilihan() {
        viewModelScope.launch {
            layananRepository.getAll("").onSuccess { data -> _uiState.update { it.copy(pilihanLayanan = data) } }
            alamatRepository.getAll("").onSuccess { data -> _uiState.update { it.copy(pilihanAlamat = data) } }
        }
    }

    fun simpan(id: Int?, layananId: Int?, alamatId: Int?, catatan: String, onBerhasil: () -> Unit) {
        if (layananId == null || alamatId == null) {
            _uiState.update { it.copy(pesan = "Pilih layanan dan alamat penjemputan") }
            return
        }
        jalankan(onBerhasil = {
            onBerhasil()
            if (id == null) muat() else muatDetail(id)
        }) {
            repository.simpan(id, PesananRequest(layananId, alamatId, catatan.ifBlank { null }))
        }
    }

    fun isiBerat(id: Int, berat: String, onBerhasil: () -> Unit) {
        val nilai = berat.replace(',', '.').toDoubleOrNull()
        if (nilai == null || nilai <= 0) {
            _uiState.update { it.copy(pesan = "Berat harus angka lebih dari 0") }
            return
        }
        jalankan(onBerhasil = { onBerhasil(); muatDetail(id) }) { repository.isiBerat(id, nilai) }
    }

    fun ubahStatus(id: Int, status: String) =
        jalankan(onBerhasil = { muatDetail(id) }) { repository.ubahStatus(id, status) }

    fun batal(id: Int) =
        jalankan(onBerhasil = { muatDetail(id) }) { repository.batal(id) }

    fun hapus(id: Int) =
        jalankan(onBerhasil = { _uiState.update { it.copy(sudahDihapus = true) } }) { repository.hapus(id) }

    fun pesanDitampilkan() {
        _uiState.update { it.copy(pesan = null) }
    }

    // Pola umum: tampilkan loading, panggil API, tampilkan pesan dari server
    private fun jalankan(onBerhasil: () -> Unit, aksi: suspend () -> Result<String>) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            aksi()
                .onSuccess { pesan ->
                    _uiState.update { it.copy(isLoading = false, pesan = pesan) }
                    onBerhasil()
                }
                .onFailure { e -> _uiState.update { it.copy(isLoading = false, pesan = e.message) } }
        }
    }
}

class PesananViewModelFactory : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val api = RetrofitClient.apiService
        return PesananViewModel(PesananRepository(api), LayananRepository(api), AlamatRepository(api)) as T
    }
}
