package com.example.laundrykilat.viewmodel

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.laundrykilat.data.local.FotoBuktiStorage
import com.example.laundrykilat.data.model.Jadwal
import com.example.laundrykilat.data.model.JadwalRequest
import com.example.laundrykilat.data.model.JadwalUbahRequest
import com.example.laundrykilat.data.model.Pengguna
import com.example.laundrykilat.data.model.Pesanan
import com.example.laundrykilat.data.remote.RetrofitClient
import com.example.laundrykilat.data.repository.JadwalRepository
import com.example.laundrykilat.data.repository.PenggunaRepository
import com.example.laundrykilat.data.repository.PesananRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class JadwalUiState(
    val daftar: List<Jadwal> = emptyList(),
    val search: String = "",
    val filterStatus: String? = null,
    val filterJenis: String? = null,
    val filterTanggal: String? = null, // format yyyy-MM-dd
    val isLoading: Boolean = false,
    val pesan: String? = null,
    val pilihanPesanan: List<Pesanan> = emptyList(),
    val pilihanKurir: List<Pengguna> = emptyList()
)

private val FORMAT_WAKTU = Regex("""\d{4}-\d{2}-\d{2} \d{2}:\d{2}""")

// Admin: kelola jadwal antar-jemput. Kurir: lihat tugas & ubah status + foto bukti.
class JadwalViewModel(
    private val repository: JadwalRepository,
    private val pesananRepository: PesananRepository,
    private val penggunaRepository: PenggunaRepository,
    private val fotoStorage: FotoBuktiStorage
) : ViewModel() {

    private val _uiState = MutableStateFlow(JadwalUiState())
    val uiState: StateFlow<JadwalUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    fun muat() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val s = _uiState.value
            repository.getAll(s.search, s.filterStatus, s.filterJenis, s.filterTanggal)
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

    fun ubahFilterJenis(jenis: String?) {
        _uiState.update { it.copy(filterJenis = jenis) }
        muat()
    }

    fun ubahFilterTanggal(tanggal: String?) {
        _uiState.update { it.copy(filterTanggal = tanggal) }
        muat()
    }

    // Admin: pesanan yang butuh kurir (menunggu jemput / siap antar) dan daftar kurir
    fun muatPilihan() {
        viewModelScope.launch {
            val jemput = pesananRepository.getAll("", "menunggu_jemput").getOrDefault(emptyList())
            val antar = pesananRepository.getAll("", "siap_antar").getOrDefault(emptyList())
            val kurir = penggunaRepository.getAll("", "kurir").getOrDefault(emptyList())
            _uiState.update { it.copy(pilihanPesanan = jemput + antar, pilihanKurir = kurir) }
        }
    }

    fun buat(pesanan: Pesanan?, kurirId: Int?, waktu: String, onBerhasil: () -> Unit) {
        val error = when {
            pesanan == null -> "Pilih pesanan"
            kurirId == null -> "Pilih kurir"
            !FORMAT_WAKTU.matches(waktu.trim()) -> "Format waktu: 2026-12-23 14:00"
            else -> null
        }
        if (error != null) {
            _uiState.update { it.copy(pesan = error) }
            return
        }
        // Jenis jadwal mengikuti status pesanan
        val jenis = if (pesanan!!.status == "siap_antar") "antar" else "jemput"
        jalankan(onBerhasil = { onBerhasil(); muat(); muatPilihan() }) {
            repository.buat(JadwalRequest(pesanan.id, kurirId!!, jenis, waktu.trim()))
        }
    }

    fun ubah(id: Int, kurirId: Int?, waktu: String, onBerhasil: () -> Unit) {
        if (kurirId == null || !FORMAT_WAKTU.matches(waktu.trim())) {
            _uiState.update { it.copy(pesan = "Pilih kurir dan isi waktu dengan format 2026-12-23 14:00") }
            return
        }
        jalankan(onBerhasil = { onBerhasil(); muat() }) {
            repository.ubah(id, JadwalUbahRequest(kurirId, waktu.trim()))
        }
    }

    fun hapus(id: Int) = jalankan(onBerhasil = { muat(); muatPilihan() }) { repository.hapus(id) }

    // Kurir: dijadwalkan -> berjalan
    fun mulai(id: Int) = jalankan(onBerhasil = { muat() }) { repository.ubahStatus(id, "berjalan") }

    // Kurir: berjalan -> selesai, foto bukti disimpan dulu ke penyimpanan lokal
    fun selesaikanDenganKamera(jadwal: Jadwal, bitmap: Bitmap) =
        selesaikan(jadwal) { fotoStorage.simpanBitmap(jadwal.id, bitmap) }

    fun selesaikanDenganGaleri(jadwal: Jadwal, uri: Uri) =
        selesaikan(jadwal) { fotoStorage.simpanDariUri(jadwal.id, uri) }

    private fun selesaikan(jadwal: Jadwal, simpanFoto: () -> String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val namaFile = try {
                withContext(Dispatchers.IO) { simpanFoto() }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, pesan = "Gagal menyimpan foto: ${e.message}") }
                return@launch
            }
            repository.ubahStatus(jadwal.id, "selesai", namaFile)
                .onSuccess { pesan ->
                    _uiState.update { it.copy(isLoading = false, pesan = pesan) }
                    muat()
                }
                .onFailure { e ->
                    fotoStorage.hapus(namaFile) // batalkan file kalau server menolak
                    _uiState.update { it.copy(isLoading = false, pesan = e.message) }
                }
        }
    }

    // Baca foto bukti dari penyimpanan lokal (null jika tidak ada di perangkat ini)
    fun bacaFoto(nama: String?): Bitmap? = fotoStorage.baca(nama)

    fun pesanDitampilkan() {
        _uiState.update { it.copy(pesan = null) }
    }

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

class JadwalViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val api = RetrofitClient.apiService
        return JadwalViewModel(
            JadwalRepository(api),
            PesananRepository(api),
            PenggunaRepository(api),
            FotoBuktiStorage(context.applicationContext)
        ) as T
    }
}
