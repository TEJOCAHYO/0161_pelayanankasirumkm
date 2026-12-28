# Pelayanan Kasir UMKM

Aplikasi mobile Android berbasis **Kotlin & Jetpack Compose** untuk membantu operasional kasir dan pengelolaan keuangan UMKM/warung, terintegrasi dengan backend REST API (`0161_PelayananKasirAPI`).

## 1. Deskripsi Singkat

Proyek ini menyediakan alur pencatatan transaksi penjualan, pengelolaan menu dan kategori, pencatatan pengeluaran operasional beserta bukti nota, tutup kas harian, laporan keuangan dengan ekspor **CSV/PDF**, manajemen akun kasir, serta log aktivitas pengguna.

## 2. Teknologi Utama

- **Bahasa & UI:** Kotlin, Jetpack Compose, Material 3, Navigation Compose
- **Networking & Auth:** Retrofit, Gson, OkHttp Logging Interceptor, Bearer JWT (`AuthInterceptor`)
- **Penyimpanan Lokal:** AndroidX DataStore Preferences (`TokenManager`), `FileProvider`
- **Penjadwalan & Utilitas:** WorkManager (`ReminderWorker`), ekspor laporan CSV & PDF (`ExportHelper`)
- **Build & Target:** Gradle (`compileSdk = 37`, `minSdk = 27`, `targetSdk = 37`, Java 11)

## 3. Fitur Utama

- **Autentikasi & Sesi:** Login, registrasi pemilik, penyimpanan token JWT lokal, dan pembatasan akses berbasis peran (Pemilik & Kasir).
- **Beranda & Ringkasan:** Sapaan pengguna, status kas harian, serta ringkasan omset dan laporan keuangan harian.
- **Katalog Menu:** CRUD menu, unggah & kompresi foto menu lokal (`FotoMenuHelper`), filter pencarian, dan manajemen kategori menu.
- **Transaksi Kasir (POS):** Pemilihan menu, pengelolaan keranjang, checkout via bottom sheet, riwayat transaksi, dan tampilan struk.
- **Pengeluaran & Tutup Kas:** Pencatatan pengeluaran dengan kategori dan lampiran foto nota, serta rekap tutup kas harian.
- **Laporan & Pengaturan:** Laporan keuangan harian dengan ekspor CSV/PDF, kelola akun kasir, log aktivitas, dan halaman bantuan.

## 4. Progress Mingguan (Weekly Progress)

Berikut adalah linimasa pengembangan proyek **Pelayanan Kasir UMKM** berdasarkan riwayat git commit:

### 📅 Minggu 1 (23 November 2026)

- **Inisialisasi & Konfigurasi Proyek** (`d8712ab`, `3f07434`, `c192d62`, `6480329`, `881d4ab`, `c4067b5`, `29ed6c9`): Setup `.gitignore` root/modul/IDE, deklarasi komponen, izin internet, dan `FileProvider` pada `AndroidManifest.xml`, konfigurasi `build.gradle.kts` & `app/build.gradle.kts` (SDK 37, Compose, dependensi inti), konfigurasi sistem proyek Android Studio, serta log awal kompilasi Kotlin.
- **Model Data API (`ApiModels`)** (`3af53c7`, `b307a84`, `45ea02c`, `64db3ae`, `b48cfb8`, `85c954d`): Penambahan wrapper generik `ApiResponse` serta model autentikasi, pengguna kasir, kategori & katalog menu, transaksi penjualan/item/pembatalan, pengeluaran, tutup kas, laporan keuangan, dan log aktivitas.
- **Endpoint REST API (`ApiService`)** (`18b8a15`, `7cf6cd9`, `aaab299`, `88c2752`, `4edf853`, `5d2ce53`, `efb04bd`, `fb98c45`): Implementasi endpoint Retrofit untuk autentikasi/sesi token, manajemen pengguna & status kasir, CRUD kategori dan item menu (beserta filter pencarian), transaksi penjualan & pembatalan, CRUD kategori dan pencatatan pengeluaran, serta tutup kas, laporan, dan log aktivitas.

### 📅 Minggu 2 (30 November 2026)

- **Konfigurasi IDE & Provider ViewModel** (`a765daa`, `392e8a5`, `374f7c0`, `d8c7e90`, `06b37b4`): Konfigurasi `appInsightsSettings.xml` serta inisialisasi `AppViewModelProvider` beserta factory untuk `Auth`, `Beranda`, `Menu`, `Transaksi`, `Pengeluaran`, `TutupKas`, `Laporan`, `Pengaturan`, dan helper `kasirApplication`.
- **Interceptor & Repositori Autentikasi** (`0e03905`, `c853d17`, `2a9fff4`, `6e2b71b`, `9ed036a`, `95f279b`, `29f3483`): Pembuatan `AuthInterceptor` untuk daftar endpoint publik dan penyisipan header `Accept` serta `Bearer` token pada request privat, serta `AuthRepository` (`currentUserFlow`, login, register, simpan sesi ke `TokenManager`, dan logout).
- **Gradle Wrapper & Konfigurasi Build** (`49ee740`, `4709a44`, `c791f09`, `4dfa41a`, `e61adef`, `f46cd87`, `9680cea`, `800bb98`, `6c59fec`): Penambahan `gradle.properties`, `gradle-daemon-jvm.properties`, Gradle Wrapper 9.6.0 (`gradle-wrapper.jar`, `gradle-wrapper.properties`, `gradlew`, `gradlew.bat`), dan arsip log crash JVM `hs_err_pid3984.log`.

### 📅 Minggu 3 (7 Desember 2026)

- **Logika Autentikasi (`AuthViewModel`)** (`07a905f`, `3ebc691`, `bf58869`, `04c1482`, `67b7426`, `035be38`): Implementasi state sesi pengguna, aliran status autentikasi, login dengan validasi input, registrasi pemilik dengan validasi password, fungsi reset status, serta konfigurasi `backup_rules.xml`.
- **Layar Bantuan Pengguna** (`ec17c86`, `285cc82`, `72a9f63`, `d8859e9`): Pembuatan `BantuanScreen` dengan `Scaffold`, top bar, dan komponen kartu panduan transaksi, pengeluaran, tutup kas, serta hak akses.
- **Palet Warna & Tema Maritim** (`04bd7c5`, `23195df`, `cf7f742`, `d31f05c`): Penambahan palet warna utama tema maritim, warna status sukses/informasi/peringatan, serta resource `app/src/main/res/values/colors.xml`.

### 📅 Minggu 4 (14 Desember 2026)

- **Layar & ViewModel Beranda** (`cdec349`, `1247b0b`, `1b3ebc5`, `bb3fc5c`, `e58420e`, `ffbfc4b`, `65a7689`, `e1ab51e`, `86b3dc9`, `7bc774a`, `d9e1c89`): Pembuatan `BerandaScreen` (header sapaan, kartu ringkasan omset harian, banner status, menu utama & khusus kasir, kartu item menu) dan `BerandaViewModel` (`BerandaUiState`, properti `isPemilik`, sinkronisasi pengguna aktif, rekap kas harian, serta laporan keuangan harian).
- **Utilitas Format Rupiah & Konfigurasi Proyek** (`56b2fad`, `f7350b8`, `8840857`, `607cc87`): Pembuatan `CurrencyFormatter` (format rupiah tanpa desimal dan dengan spasi setelah prefiks), konfigurasi target bytecode compiler, serta aturan ekstraksi data backup Android.
- **Layar Daftar Menu & Konfigurasi Run** (`dc1b2d5`, `a653816`, `d7ead4e`, `6a183a3`, `9665316`, `eb25f7e`, `f58c442`, `7c20701`): Pembuatan `DaftarMenuScreen` lengkap dengan pencarian, filter kategori, dialog konfirmasi penonaktifan, kartu item menu, aksi ubah/hapus khusus pemilik, serta konfigurasi deployment/urutan perangkat Android Studio.

### 📅 Minggu 5 (21 Desember 2026)

- **Token Dimensi & Pengujian Dasar** (`1e5d59c`, `cd88a89`, `5a16781`): Penambahan token spasi, radius sudut, elevasi, ukuran komponen/touch target, dan tipografi pada `dimens`, serta unit test dan instrumented test bawaan proyek.
- **Ekspor Laporan CSV/PDF & Utilitas Tanggal** (`82a658a`, `cc40567`, `c96bbe8`, `9524372`, `943d3b7`, `c0fc76d`, `c5d6364`, `a1e1c29`, `6f70729`): Pembuatan `ExportHelper` untuk ekspor laporan ke CSV dan dokumen PDF A4 (ringkasan, menu terlaris, rincian harian, penyimpanan & berbagi lewat `FileProvider`), konfigurasi path `FileProvider`, serta `FormatTanggal` ISO & Indonesia dengan fallback aman.
- **Formulir Tambah/Ubah Menu (`FormMenuScreen`)** (`11a4aec`, `a5ece1f`, `a0679fb`, `2073e9d`, `732f364`, `c6e948e`, `8321d90`): Implementasi pemilih foto, kartu foto, input data menu dengan validasi angka, aksi simpan, sinkronisasi kategori, dan bottom sheet pilihan/tambah kategori baru.
- **Formulir Pengeluaran (`FormPengeluaranScreen`)** (`484c40c`, `7a63e2e`, `ddba0ee`, `f183a66`, `ab3cf99`, `ad4365f`): Implementasi formulir input pengeluaran, pilihan sumber dana, lampiran foto bukti nota, aksi simpan, sinkronisasi kategori, dan bottom sheet pilihan/tambah kategori pengeluaran baru.

### 📅 Minggu 6 (28 Desember 2026)

- **Pembaruan Pengguna & Sinkronisasi Cadangan (`backup_main`)** (`f6faebe`, `8afc8d9`, `f9904bd`, `c10ed6b`, `8482bb8`, `8150674`, `d9b245d`, `0c6287f`, `35be6f8`, `7c84258`, `48f5ff3`, `d443e27`): Penambahan `UpdateUserRequest` & endpoint `PUT users/{id}`, konfigurasi `settings.gradle.kts`, resource & ikon mipmap semua densitas, aturan keep R8, serta salinan cadangan file inti di `backup_main/`.
- **Komponen Foto Menu, Ringkasan Pengeluaran & `KasirApplication`** (`dae32de`, `5c1769d`, `ff1b52e`, `4af454b`, `14c720a`, `3e06c76`, `39c600c`, `def1e7f`, `b928208`, `0ade784`): Penambahan `FotoMenu`, `FotoMenuHelper` (resize & kompresi JPEG lokal), `FotoMenuThumbnail` dengan placeholder, `KartuRingkasanPengeluaran`, serta `KasirApplication` untuk inisialisasi `TokenManager`, Retrofit, dan repositori.
- **Layar Transaksi Kasir & Kategori Menu** (`43272b3`, `60545b7`, `4383dfd`, `a3056b7`, `cbe6533`, `365c95e`): Implementasi `KasirScreen` (pencarian menu, keranjang, checkout bottom sheet), `KategoriMenuRepository`, dan `KategoriMenuScreen` (pencarian, tambah, edit, hapus kategori).
- **Kategori Pengeluaran, Kelola Kasir, Laporan & Finalisasi Aplikasi** (`435d13f`, `7b583c9`, `f67c695`): Penambahan `KategoriPengeluaranRepository`, `KategoriPengeluaranScreen`, `KelolaKasirScreen`, `LaporanRepository`, `LaporanViewModel`, `LaporanScreen`, `KomponenUi`, seluruh file sumber Compose tersisa (navigasi, autentikasi, transaksi, pengeluaran, tutup kas, pengaturan), `gradle/libs.versions.toml`, `kirim_frontend.txt`, serta perapian akhir pada `ApiService.kt`.
