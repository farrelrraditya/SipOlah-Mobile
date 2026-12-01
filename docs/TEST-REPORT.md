# Laporan Pengujian SipOlah Mobile

Tanggal verifikasi terakhir: **1 Desember 2026**

## 1. Ringkasan Build, Lint & Tes Otomatis

| Pemeriksaan | Perintah | Status | Detail |
| --- | --- | --- | --- |
| Build APK Debug | `.\gradlew.bat assembleDebug` | **PASS** | Output: `app/build/outputs/apk/debug/app-debug.apk` (10.249.603 byte) |
| Android Lint | `.\gradlew.bat lintDebug` | **PASS** | **0 errors**, 283 warnings |
| Unit Test JVM | `.\gradlew.bat testDebugUnitTest` | **PASS** | **38/38 test cases lulus** (9 kelas, 0 gagal, 0 dilewati) |
| Kompilasi Instrumented Test | `.\gradlew.bat compileDebugAndroidTestKotlin` | **PASS** | Seluruh 5 kelas `androidTest` terkompilasi tanpa error |
| Eksekusi Instrumented Test | `.\gradlew.bat connectedDebugAndroidTest` | **BELUM DIJALANKAN** | Tidak ada perangkat/emulator ADB yang terhubung saat sesi verifikasi akhir |

## 2. Rincian Unit Test JVM (`app/src/test`)

| Kelas Pengujian | Jumlah Test | Gagal | Dilewati | Status |
| --- | :---: | :---: | :---: | --- |
| `ExampleUnitTest` | 1 | 0 | 0 | PASS |
| `BerandaViewModelTest` | 5 | 0 | 0 | PASS |
| `BuatBatchViewModelTest` | 5 | 0 | 0 | PASS |
| `CatatHasilViewModelTest` | 8 | 0 | 0 | PASS |
| `AntrianFormValidatorTest` | 4 | 0 | 0 | PASS |
| `PeriodRangeTest` | 3 | 0 | 0 | PASS |
| `PilahCalculationTest` | 3 | 0 | 0 | PASS |
| `StockMathTest` | 5 | 0 | 0 | PASS |
| `WhatsappValidatorTest` | 4 | 0 | 0 | PASS |
| **Total** | **38** | **0** | **0** | **PASS** |

## 3. Daftar Instrumented Test (`app/src/androidTest`)

Seluruh berkas di bawah ini telah diverifikasi **terkompilasi sukses** (`compileDebugAndroidTestKotlin`), namun eksekusinya di perangkat/emulator (`connectedDebugAndroidTest`) perlu dijalankan saat perangkat atau emulator terhubung via ADB:

1. `ExampleInstrumentedTest`
2. `DashboardRepositoryTest` — verifikasi query Room untuk statistik Beranda (`collectedKg`, `valueRp`, `resultKg`, `activeBatches`) berdasarkan rentang periode
3. `DashboardRepositoryPendingTest` — verifikasi query Room untuk kartu Perlu Ditindaklanjuti (`sort`, `pay`, `record`, `total`)
4. `ProcessingRepositoryMarkFinishedTest` — verifikasi transisi status batch `DIOLAH` → `SELESAI`
5. `ProcessingRepositorySaveResultPublishTest` — verifikasi pencatatan hasil olahan dan publikasi hasil batch

## 4. Penyesuaian Arsitektur & Perbaikan Lintas Aplikasi (Z.1)

- **Arsitektur Navigasi:** Menggunakan satu Activity per layar + `BaseTabActivity` dengan `Intent` (`FLAG_ACTIVITY_REORDER_TO_FRONT`) menggantikan Single-Activity + Navigation Component dari PRD Induk (keputusan proyek di `AGENTS.md`).
- **Kompatibilitas minSdk 24 (`styles.xml`):** Mengganti `android:paddingHorizontal` dan `android:paddingVertical` pada style tombol kecil dengan `paddingStart`/`paddingEnd`/`paddingTop`/`paddingBottom` sehingga bebas error Lint `NewApi`.
- **Ketahanan Rotasi (`KumpulActivity`, `OlahActivity`):** `handleIntentExtras(intent)` pada `onCreate` hanya dijalankan ketika `savedInstanceState == null` agar tab pilihan terakhir pengguna tidak tertimpa saat orientasi layar berubah.
- **Dukungan Layar Kecil (`dialog_change_password.xml`, `dialog_pic.xml`):** Membungkus konten dialog dengan `NestedScrollView` agar form tetap dapat digulir saat keyboard muncul atau pada mode landscape.

## 5. Skenario Uji End-to-End Manual (Emulator / Perangkat)

Jalankan langkah berikut setelah menginstal `app/build/outputs/apk/debug/app-debug.apk`:

1. **Autentikasi & Sesi:** Buka aplikasi → login menggunakan `admin` / `admin123` → pastikan masuk ke **Beranda**. Tutup paksa aplikasi dan buka lagi → pastikan langsung masuk **Beranda** tanpa login ulang.
2. **Alur Kumpul → Antrian Baru → Pilah → Bayar:**
   - Buka tab **Kumpul** → tekan **Tambah** → isi data warga baru dan buat antrian → verifikasi dialog *Antrian Tersimpan*.
   - Lanjutkan ke layar **Pilah** → tambah baris jenis sampah, isi berat → verifikasi total biaya terhitung otomatis → simpan → verifikasi status berpindah ke **Menunggu Bayar**.
   - Pada tab **Menunggu Bayar**, buka **Lihat Nota** dan jalankan **Tandai Lunas** → verifikasi berpindah ke **Selesai**.
3. **Alur Olah:**
   - Buka tab **Olah** → cek kartu stok material → tekan **Buat Batch** → pilih jenis olahan, PIC, dan berat bahan → verifikasi batch masuk daftar aktif.
   - Tandai batch **Selesai** → buka tab **Hasil** → **Catat Hasil** → **Publikasikan** → verifikasi status terpublikasi dan tampil di **Riwayat**.
4. **Beranda & Navigasi Tindak Lanjut:**
   - Buka tab **Beranda** → ubah filter periode (**Hari**, **Minggu**, **Bulan**) → pastikan angka statistik ikut berubah.
   - Ketuk baris pada kartu **Perlu Ditindaklanjuti** → pastikan berpindah ke tab **Kumpul**/**Olah** yang sesuai.
   - Aktifkan saklar **Simulasi mode luring** di bagian paling bawah → pastikan banner kuning *Data mungkin belum terbaru* muncul di bawah header; tutup paksa lalu buka lagi → pastikan saklar kembali nonaktif.
5. **Pengaturan:** Buka **Pengaturan** → ubah status **Buka/Tutup** → kembali ke **Beranda** dan pastikan kartu status ikut berubah reaktif.
