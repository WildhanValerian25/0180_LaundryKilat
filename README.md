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
  local/        -> TokenManager (DataStore), FotoBuktiStorage (file lokal)
  repository/   -> penghubung ViewModel dengan API
viewmodel/      -> state layar (StateFlow) dan validasi
ui/
  screen/       -> halaman Compose per fitur
  component/    -> komponen yang dipakai bersama & Snackbar
  navigation/   -> NavHost dan daftar halaman
```

## Simpan dan Baca File Lokal
Foto bukti antar-jemput disimpan sebagai file di penyimpanan internal aplikasi, dikelola oleh `data/local/FotoBuktiStorage`.

1. **Pilih foto**: saat menyelesaikan tugas, kurir memilih foto dari **Kamera** atau **Galeri**.
2. **Simpan**: `FotoBuktiStorage` menyalin foto ke penyimpanan internal dengan nama `files/bukti/bukti_[idJadwal]_[timestamp].jpg`.
3. **Kirim nama file**: hanya nama file yang dikirim ke API (field `foto_bukti`) bersama perubahan status jadwal menjadi `selesai`. Jika API menolak, file yang baru disimpan dihapus lagi.
4. **Baca kembali**: halaman jadwal membaca file berdasarkan nama tersebut dan menampilkan fotonya.
5. **Placeholder**: jika file tidak ada di perangkat (misalnya jadwal dibuka dari HP lain), yang tampil adalah placeholder "Foto bukti tersimpan di HP kurir".

## Status Fitur
| Fitur | Status |
|---|---|
| Register & Login (JWT) | ✅ Selesai |
| Penyimpanan sesi (DataStore) | ✅ Selesai |
| Dashboard per role | ✅ Selesai |
| Refresh token otomatis | ✅ Selesai |
| CRUDS Layanan Express | ✅ Selesai |
| CRUDS Alamat | ✅ Selesai |
| CRUDS Pesanan | ✅ Selesai |
| CRUDS Jadwal Antar-Jemput | ✅ Selesai |
| CRUDS Pengguna/Kurir | ✅ Selesai |
| Log Status Pesanan | ✅ Selesai |
| Foto Bukti (file lokal) | ✅ Selesai |
| Profil Saya (ubah nama, no HP, password) | ✅ Selesai |
| Validasi form & Snackbar | ✅ Selesai |

## Progress Mingguan (Weekly Progress)
### Minggu 1 (21 – 27 Desember 2026)
**21 Desember 2026**
- **Setup project** (`b44b532`, `23f280e`, `686f879`): inisialisasi project Compose, dependency Navigation/Retrofit/DataStore, izin internet dan cleartext untuk API lokal.
- **Dokumentasi** (`9db8fbb`): README dan checklist fitur.
- **Koneksi API** (`6a86d6e`, `9a39a0f`): model request/response autentikasi, ApiService dan RetrofitClient.
- **Navigasi & Dashboard** (`112a778`, `82aec40`): navigasi Splash, Login, Register, Dashboard; menu dashboard berbeda untuk admin, kurir, dan pelanggan.
- **Autentikasi** (`befc75c`, `b9be3ab`, `eb3074f`, `51025e5`, `e3c1ca1`): halaman Register dan Login, AuthViewModel dengan validasi form, AuthRepository, TokenManager untuk menyimpan sesi di DataStore.

**22 Desember 2026**
- **Refresh token otomatis** (`b93797e`, `00e8822`, `b6c0c42`, `0a0e117`): simpan access token baru, interceptor header Bearer, TokenAuthenticator yang meminta token baru saat respons 401, RetrofitClient memakai interceptor dan authenticator.
- **Dasar CRUDS** (`7efea91`, `978691a`, `fc8ed1a`): model layanan dan alamat, endpoint CRUDS di ApiService, helper `safeApiCall` dan pesan error.
- **CRUDS Layanan Express** (`48e918b`, `83a94ea`, `2a4b9fc`): repository, ViewModel dengan pencarian dan validasi, halaman tambah/lihat/cari/ubah/hapus layanan untuk admin.
- **CRUDS Alamat** (`efe4c5d`, `d357895`, `90f5f6b`): repository, ViewModel, halaman alamat pelanggan.
- **Navigasi fitur baru** (`6d2b5e4`): navigasi ke halaman layanan dan alamat, otomatis kembali ke Login saat sesi berakhir.
- **Dokumentasi** (`4190962`): memperbarui README dengan progres 2.
- **Desain UI** (`f083de2`, `a191f2d`, `30b4c6e`, `af45c71`, `6f329de`, `2fd9867`): tema warna Laundry Kilat, komponen header gradasi/ikon bulat/label, desain ulang halaman Login, Register, dan dashboard dengan grid menu.
- **Perbaikan akses API** (`97e37e5`): targetSdk 36 agar aplikasi dapat mengakses API lokal di Android 17.

**24 Desember 2026**
- **Model & API** (`42a553b`, `ff14b93`, `bb67539`, `2add997`, `9a1497e`): model pesanan dan log status, jadwal, pengguna, dan profil, beserta endpoint-nya di ApiService.
- **Repository** (`7108860`, `2bd8394`, `6d2a2e2`, `b758436`): repository pesanan, jadwal (filter jenis dan tanggal), pengguna, dan profil yang memperbarui nama di sesi.
- **Foto bukti file lokal** (`244f511`): simpan dan baca foto bukti di penyimpanan internal lewat FotoBuktiStorage.
- **Helper & komponen UI** (`ca3bebc`, `4873c14`): format waktu dan label status, komponen dropdown dan filter chip.
- **Snackbar** (`1df63bb`): pesan berhasil dan gagal dari semua halaman.
- **CRUDS Pesanan & timeline** (`676f5f5`, `f8bbd18`, `539a532`): ViewModel, halaman daftar dan form pesanan, detail pesanan dengan timeline status dan tugaskan kurir.
- **CRUDS Jadwal & tugas kurir** (`8312e28`, `12122ae`): ViewModel jadwal dan foto bukti, halaman jadwal untuk admin dan tugas untuk kurir.
- **CRUDS Pengguna** (`913903e`, `771b75c`): ViewModel dan halaman kelola pengguna dan kurir untuk admin.
- **Profil** (`86a5a83`): halaman Profil Saya untuk mengubah nama, nomor HP, dan password.
- **Validasi form** (`48ffbc2`, `5408ed2`): validasi form dan Snackbar di halaman layanan dan alamat, pesan validasi di bawah field registrasi.
- **Dashboard & navigasi** (`b61a74e`, `e3ab9b8`): menu layanan dan profil di dashboard, navigasi ke semua menu dan tugaskan kurir.

**25 Desember 2026**
- **Perbaikan tampilan** (`4f25565`, `917c8f3`, `e42e1f8`, `90273ee`, `ea2a87d`, `0e5aa72`, `22393c2`, `6f2242d`): header gradasi, kartu, label status berwarna, ikon, dan tampilan daftar kosong.
