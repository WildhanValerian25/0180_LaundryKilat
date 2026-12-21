# Laundry Kilat
Aplikasi mobile layanan laundry express (3/6/12 jam) dengan penjadwalan antar-jemput kurir.

**Nama:** Wildhan Valerian
**NIM:** (20240140180)
**Repository API:** 0180_API_LaundryKilat
**Teknologi:** Kotlin Jetpack Compose (MVVM), Navigation Compose, Retrofit + OkHttp, DataStore

## Role
- **Admin**: kelola layanan, pengguna/kurir, pesanan, dan jadwal antar-jemput
- **Kurir**: lihat tugas, update status antar-jemput, simpan foto bukti
- **Pelanggan**: pesan laundry, kelola alamat, pantau status cucian

## Cara Menjalankan
1. Jalankan API (repo `0180_API_LaundryKilat`) di `http://localhost:3000`
2. Buka project ini di Android Studio, jalankan di emulator (API diakses lewat `http://10.0.2.2:3000/api/`)

## Arsitektur (MVVM)
```
data/
  model/        -> data class request & response
  remote/       -> ApiService (Retrofit), AuthInterceptor, TokenAuthenticator (refresh token)
  local/        -> TokenManager (DataStore)
  repository/   -> penghubung ViewModel dengan API
viewmodel/      -> state layar (StateFlow) dan validasi
ui/
  screen/       -> halaman Compose per fitur
  navigation/   -> NavHost dan daftar halaman
```

## Status Fitur
| Fitur | Status |
|---|---|
| Register & Login (JWT) | ✅ Selesai |
| Penyimpanan sesi (DataStore) | ✅ Selesai |
| Dashboard per role | ✅ Selesai |
| Refresh token otomatis | ✅ Selesai |
| CRUDS Layanan Express | ✅ Selesai |
| CRUDS Alamat | ✅ Selesai |
| CRUDS Pesanan | ⏳ Belum |
| CRUDS Jadwal Antar-Jemput | ⏳ Belum |
| CRUDS Pengguna/Kurir | ⏳ Belum |
| Log Status Pesanan | ⏳ Belum |
| Foto Bukti (file lokal) | ⏳ Belum |

## Progress Mingguan (Weekly Progress)
### Minggu 1 (21 – 23 Desember 2026)
**21 Desember 2026**
- **Setup project** (`b44b532`, `23f280e`, `686f879`, `9db8fbb`): inisialisasi project Compose, dependency Navigation/Retrofit/DataStore, izin internet dan cleartext untuk API lokal, README dan checklist fitur.
- **Koneksi API** (`6a86d6e`, `9a39a0f`): model request/response autentikasi, ApiService dan RetrofitClient.
- **Navigasi & Dashboard** (`112a778`, `82aec40`): navigasi Splash, Login, Register, Dashboard; menu dashboard berbeda untuk admin, kurir, dan pelanggan.
- **Autentikasi** (`befc75c`, `b9be3ab`, `eb3074f`, `51025e5`, `e3c1ca1`): halaman Register dan Login, AuthViewModel dengan validasi form, AuthRepository, TokenManager untuk menyimpan sesi di DataStore.

**22 Desember 2026**
- **Refresh token otomatis** (`b93797e`, `00e8822`, `b6c0c42`, `0a0e117`): simpan access token baru, interceptor header Bearer, TokenAuthenticator yang meminta token baru saat respons 401, RetrofitClient memakai interceptor dan authenticator.
- **Dasar CRUDS** (`7efea91`, `978691a`, `fc8ed1a`): model layanan dan alamat, endpoint CRUDS di ApiService, helper `safeApiCall` dan pesan error.
- **CRUDS Layanan Express** (`48e918b`, `83a94ea`, `2a4b9fc`): repository, ViewModel dengan pencarian dan validasi, halaman tambah/lihat/cari/ubah/hapus layanan untuk admin.
- **CRUDS Alamat** (`efe4c5d`, `d357895`, `90f5f6b`): repository, ViewModel, halaman alamat pelanggan.
- **Navigasi fitur baru** (`6d2b5e4`): navigasi ke halaman layanan dan alamat, otomatis kembali ke Login saat sesi berakhir.
