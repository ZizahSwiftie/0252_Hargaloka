# Hargaloka
Aplikasi pembanding harga pangan berbasis laporan pengguna.
Dibuat oleh Nur Azizah Ulinnuha (NIM 20240140252)
Mata kuliah Pengembangan Aplikasi Mobile 2026.

## Teknologi
Jetpack Compose, Navigation Compose, MVVM, Retrofit, DataStore, Coil,
Node.js + Express, MySQL.

## Status Fitur
| Fitur | Status |
|---|---|
| SRS | Selesai |
| Autentikasi (register, login, refresh token) | Selesai |
| Kategori (CRUDS) | Selesai |
| Produk (CRUDS) | Selesai |
| Toko (CRUDS) | Selesai |
| Laporan harga + foto bukti | Selesai |
| Watchlist (CRUDS) | Selesai |
| Perbandingan harga | Selesai |

## Progres Mingguan
### 📅 Minggu 1 (24 Nov 2026)
- Membuat repository dan struktur folder
- Menyelesaikan dokumen SRS (docs/)

### 📅 Minggu 2 (2 – 3 Desember 2026)

* **Setup Backend & Skema Database** (`b994820`, `a338fdb`, `ead0afa`, `35f466f`): Penambahan root `.gitignore` untuk backend dan Android, pembuatan skema MySQL untuk 7 tabel inti, inisialisasi server Express dengan koneksi MySQL pool dan template `.env`, serta pembersihan file `.gitkeep`.
* **API Autentikasi Backend** (`f24f5b0`, `491f84e`): Implementasi endpoint `register` dan `login` berbasis JWT, serta penambahan rotasi *refresh token*, `logout`, dan *auth middleware*.
* **Inisialisasi Proyek Android** (`03d0aeb`): Inisialisasi proyek Android menggunakan Jetpack Compose.

### 📅 Minggu 3 (24 – 25 Desember 2026)

* **Konfigurasi & Layer Autentikasi Android** (`ed9f88c`, `2067f0c`, `d70e2f3`, `11a9255`): Konfigurasi dependensi, versi SDK, izin jaringan, pembuatan model autentikasi, Retrofit API client, DataStore token manager, `AuthViewModel` (login, register, cek sesi), serta antarmuka Login, Register, dan Home dengan Compose Navigation.
* **Integrasi API Watchlist, Produk & Toko** (`cd70f11`, `2bd500b`, `194f7d6`): Penambahan endpoint dan DTO untuk *watchlist*, tambah produk, dan tambah toko, beserta pengelolaan state pada ViewModel.
* **Branding, Tema & Aset Visual** (`6aa38bb`, `59c5566`, `81b821f`, `bfbd9eb`, `902239d`): Penerapan palet warna hijau Material3 khas Hargaloka, penambahan aset logo drawable, serta integrasi dan perataan tata letak logo pada `LoginScreen` dan `RegisterScreen`.
* **Fitur Utama, Detail Produk & Watchlist** (`ba59b10`, `bbe5ec0`, `c710eaa`, `93bdeef`, `cef3897`, `6917aaa`): Penambahan header logo, filter `FlowRow`, dialog tambah produk/toko, *toggle* watchlist dan laporan harga di `ProductDetailScreen`, implementasi `WatchlistScreen` (pencarian, status harga target, konfirmasi hapus), serta *bottom navigation bar* yang menghubungkan `ProfileScreen`.
* **Integrasi Foto Bukti Lokal** (`f2c21b8`): Integrasi pemilihan foto galeri lokal ke dalam `ReportPriceDialog`.

### 📅 Minggu 4 (27 Desember 2026)

* **Sinkronisasi Konfigurasi & Gradle SDK 36** (`144a512`, `ca853b5`, `d9176a1`): Pembaruan `AndroidManifest.xml` (izin & `FileProvider`), penyesuaian dependensi `build.gradle.kts`, serta penyesuaian versi library di `libs.versions.toml` (`core-ktx`, `lifecycle`, `activity-compose`) agar kompatibel dengan SDK 36 dan AGP 8.13.2.
* **Refaktorisasi API, Tema & Penyimpanan Foto** (`0995c4f`, `c29b776`, `5c8f12e`, `fb9fcf5`, `dfd0e1d`, `6ef1386`, `3fad926`): Pembaruan endpoint `ApiService`, penyesuaian `AuthViewModel` dan `ProductViewModel` dengan repository baru, pembaruan palet warna dan tema Material3, perbaikan logika penyimpanan file di `PhotoStore.kt`/`ReportPhotoStore.kt`, serta pembaruan `MainActivity`.
* **Pembaruan Layar Utama & Logo Login** (`f57d229`, `92099ed`, `698041a`, `b97f120`, `298de33`, `0e9f134`): Penggantian judul teks pada `LoginScreen` dengan logo gambar `hargalokalogo`, serta pembaruan tata letak dan state pada `HomeScreen`, `ProductDetailScreen`, `ProfileScreen`, `RegisterScreen`, dan `WatchlistScreen`.
* **Arsitektur Inti, Navigasi & Modul Lengkap** (`7873df6`, `6ef953d`, `2335da2`, `5663ed0`, `9efd5f5`, `be11178`, `5f7b8c5`): Penambahan `AppConfig`, `AppNavigation`, `BaseViewModel`, `AuthViewModel` baru, layer data (`AppContainer`, `HargalokaRepository`, `NetworkModule`, `TokenStore`, `PhotoStore`), `ViewModelFactory` beserta seluruh ViewModel fitur, serta layar `CategoryScreen`, `StoreScreen`, `ReportListScreen`, `ReportFormScreen`, dan komponen UI *reusable*.
