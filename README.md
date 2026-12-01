# SipOlah Mobile

Aplikasi Android **SipOlah Mobile** untuk admin/petugas **Bank Sampah Dusun Sumberarum** — mencatat antrian dan setoran warga, memilah serta menghitung nilai sampah, menandai pembayaran, mengelola batch pengolahan, mencatat dan mempublikasikan hasil olahan, serta memantau ringkasan operasional secara *offline-first* (Room).

## Teknologi & Arsitektur

- **Bahasa:** Kotlin (Gradle Kotlin DSL `.kts`)
- **Minimum / Target SDK:** `minSdk = 24`, `targetSdk = 37`, `compileSdk = 37`
- **UI Toolkit:** Android View System (XML) + ViewBinding (tanpa Jetpack Compose)
- **Arsitektur:** Satu Activity per layar + `BaseTabActivity` (untuk 4 tab utama), MVVM + Repository (`Flow` dari Room → `LiveData` di ViewModel)
- **Navigasi:** `Intent` + `FLAG_ACTIVITY_REORDER_TO_FRONT` + `putExtra()`
- **Database Lokal:** Room (`exportSchema = true`, skema diekspor ke `app/schemas/`)
- **Penyimpanan Sesi:** `SharedPreferences` (`sipolah_session`) melalui `SessionManager`
- **Status Operasional (Buka/Tutup):** Tabel `app_setting` di Room, diamati reaktif via `Flow`

## Daftar Layar & Modul

| Layar | Activity | Keterangan |
| --- | --- | --- |
| Splash | `SplashActivity` | Layar pembuka & pemeriksaan sesi login |
| Login | `LoginActivity` | Autentikasi petugas bank sampah |
| Beranda | `BerandaActivity` | Ringkasan operasional, filter periode (Hari/Minggu/Bulan), statistik 2×2, Perlu Ditindaklanjuti, dan saklar simulasi mode luring |
| Kumpul | `KumpulActivity` | Daftar setoran per status (Menunggu Pilah, Menunggu Bayar, Selesai, Semua), pagination, detail nota, tandai lunas, batalkan antrian |
| Antrian Baru | `AntrianBaruActivity` | Form antrian setoran warga & saran warga terdaftar |
| Pilah | `PilahActivity` | Pemilahan sampah per nota dengan baris dinamis dan kalkulasi otomatis |
| Olah | `OlahActivity` | Stok material siap olah, pembuatan batch, daftar batch aktif, riwayat olah, pencatatan & publikasi hasil |
| Pengaturan | `PengaturanActivity` | Profil admin, status Buka/Tutup, ubah password, kelola jenis sampah & tarif, kelola PIC pengolah, jenis olahan, keluar akun |

## Kredensial Demo (Seed Awal)

- **Nama pengguna:** `admin`
- **Kata sandi:** `admin123`

## Cara Build & Menjalankan Tes

Pastikan `JAVA_HOME` mengarah ke JDK 11+ (misalnya JBR bawaan Android Studio):

```powershell
# Build APK Debug
.\gradlew.bat assembleDebug --console=plain

# Jalankan Unit Test JVM
.\gradlew.bat testDebugUnitTest --console=plain

# Jalankan Android Lint
.\gradlew.bat lintDebug --console=plain

# Jalankan Instrumented Test (memerlukan emulator atau perangkat Android terhubung via ADB)
.\gradlew.bat connectedDebugAndroidTest --console=plain
```

## Lokasi Keluaran APK

- **APK Debug:** `app/build/outputs/apk/debug/app-debug.apk`

## Dokumentasi Terkait

- [Laporan Pengujian (TEST-REPORT.md)](docs/TEST-REPORT.md)
- [Aturan Kerja Proyek (AGENTS.md)](AGENTS.md)
- [PRD Induk](docs/PRD-Induk.md)
