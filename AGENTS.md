# AGENTS.md — Aturan Kerja Permanen SipOlah Mobile

Dokumen ini berlaku untuk **seluruh sesi dan semua fokus** pengembangan aplikasi SipOlah Mobile.
Antigravity WAJIB membaca dan mematuhi seluruh aturan di bawah sebelum mengerjakan fokus apa pun.

## Konteks Proyek

- **Aplikasi:** SipOlah Mobile — admin bank sampah Dusun Sumberarum
- **Package:** `com.example.sipolahmobile`
- **Platform:** Android, minSdk 24, targetSdk 37
- **Bahasa:** Kotlin, Gradle Kotlin DSL (.kts)
- **Dokumen acuan:** `docs/PRD-Induk.md` (global) dan `docs/PRD-Tahap-N.md` (per tahap)
- **Referensi visual:** `docs/ui-reference/01-beranda.png` … `17-beranda-bawah.png`

## ATURAN KERJA PERMANEN

### 1. Satu Fokus Per Tugas
- Kerjakan **HANYA fokus yang diminta**, jangan melebar ke fokus lain.
- Jangan membuat fitur, layar, entity, atau komponen yang bukan bagian dari fokus aktif.

### 2. UI: XML + ViewBinding (BUKAN Compose)
- **DILARANG** menggunakan Jetpack Compose dalam bentuk apa pun.
- Semua layout menggunakan XML (View system) dengan ViewBinding diaktifkan.
- Arsitektur: **Satu Activity per layar, MVVM + Repository** (keputusan dosen; menggantikan Single Activity + Fragment dari PRD Induk).
- **Struktur Activity:**
  - `SplashActivity` — launcher, tanpa bottom nav
  - `LoginActivity` — tanpa bottom nav
  - `BerandaActivity` (tab 1), `KumpulActivity` (tab 2), `OlahActivity` (tab 3), `PengaturanActivity` (tab 4) — semua mewarisi `BaseTabActivity` yang berisi `BottomNavigationView`
  - `AntrianBaruActivity` dan `PilahActivity` — tanpa bottom nav
- Navigasi antar layar: **`Intent` + `startActivity()` / `finish()`**; argumen lewat `Intent.putExtra()` dengan konstanta kunci.
- **Tidak menggunakan** Navigation Component / `nav_graph.xml` / NavController / Safe Args.
- `BaseTabActivity`: parent class berisi `BottomNavigationView`, logika highlight tab aktif, dan guard login. Keempat Activity tab mewarisi ini.
- Back stack dikelola oleh Android Activity back stack. Gunakan flag Intent (`FLAG_ACTIVITY_REORDER_TO_FRONT`) saat berpindah antar tab agar Activity tidak dibuat ulang.
- Daftar: **RecyclerView + ListAdapter + DiffUtil**. Jangan pakai `notifyDataSetChanged`.
- Sheet: `BottomSheetDialogFragment`. Dialog: `DialogFragment` atau `MaterialAlertDialogBuilder`.

### 3. Teks dan Lokalisasi
- **Semua teks UI berbahasa Indonesia** dan wajib ada di `res/values/strings.xml`.
- **DILARANG** menulis teks langsung (hard-code) di file layout XML atau kode Kotlin.

### 4. Dimensi dan Warna
- **DILARANG** menulis nilai hex warna atau angka dimensi langsung di file layout layar.
- Semua warna dari `colors.xml` (prefiks `sip_*`), dimensi dari `dimens.xml` (prefiks `sip_*`).
- Style komponen dari `styles.xml` sesuai token yang didefinisikan di fokus 0.2 dan 0.3.

### 5. Tampilan Harus Cocok dengan Screenshot
- Tampilan harus sedekat mungkin dengan screenshot di `docs/ui-reference/` (tata letak, warna, radius, jarak, ikon, teks).
- **Abaikan** bingkai telepon dan notch di screenshot.
- **Bila PRD dan screenshot berbeda** pada bagian bertanda **"Direvisi"**, **ikuti PRD**.
- Screenshot yang "Direvisi": 02, 03, 04, 08.

### 6. Data Selalu dari Room Lewat Repository
- **DILARANG** hard-code data dari screenshot (nama warga, angka, kode, dsb.).
- Semua data ditampilkan dari Room lewat Repository → ViewModel → LiveData → Fragment.
- Repository mengembalikan `Flow` atau `suspend fun`; ViewModel mengubahnya ke `LiveData` (`asLiveData`).
- Fragment mengamati LiveData dengan `viewLifecycleOwner`.

### 7. Tanggal dan Waktu
- **DILARANG** menggunakan `java.time` (tidak kompatibel dengan minSdk 24).
- Gunakan `Calendar` dan `SimpleDateFormat` dengan `Locale("id", "ID")`.

### 8. Async dan Threading
- `viewModelScope` untuk pekerjaan di ViewModel.
- Operasi database **tidak boleh** berjalan di main thread — gunakan `Dispatchers.IO`.
- Event sekali jalan (navigasi, Snackbar, pesan sukses) dibungkus `Event<T>` agar tidak muncul ulang saat rotasi.

### 9. Penyimpanan Sesi dan Status
- **Sesi login:** `SharedPreferences` bernama `sipolah_session` lewat `SessionManager`. Tidak ada kode lain yang menyentuh SharedPreferences sesi secara langsung.
- **Status Buka/Tutup:** tabel `app_setting` key `is_open` di Room, diamati lewat `Flow` (reaktif lintas layar).

### 10. Database Room
- Room version 1, `exportSchema = true`, untuk prototipe boleh `fallbackToDestructiveMigration`.
- Seluruh skema dibuat sekali di fokus 0.4 agar tidak ada migrasi di tahap berikutnya.
- Uang disimpan `Long` (Rupiah), berat `Double` (kg), waktu `Long` (epoch milidetik).
- Nilai turunan (stok, total, angka Beranda) dihitung lewat query, **tidak disimpan** di kolom.
- Operasi multi-tabel menggunakan `@Transaction`.

### 11. Setelah Tiap Fokus (Checklist Wajib)
1. Pastikan **build berhasil** (`assembleDebug` tanpa error).
2. Sebutkan **semua file yang dibuat atau diubah** (path lengkap).
3. Jelaskan **cara menguji di emulator** (langkah konkret).
4. **Berhenti dan tunggu** konfirmasi sebelum lanjut ke fokus berikutnya.
5. Developer (bukan Antigravity) yang melakukan commit git per fokus.

### 12. Jangan Menebak
- Jika ada yang ambigu atau PRD bertentangan dengan dirinya sendiri, **tanyakan dulu**.
- Jangan membuat asumsi diam-diam tentang perilaku yang tidak dijelaskan.

## Keputusan yang Sudah Divalidasi

| No | Hal | Keputusan |
| -- | --- | --------- |
| 1  | UI toolkit | XML (View system), BUKAN Compose — diwajibkan dosen |
| 2  | Arsitektur navigasi | **Satu Activity per layar** (diwajibkan dosen) + `BaseTabActivity` untuk 4 tab |
| 3  | Navigasi | `Intent` + `startActivity()` / `finish()` + `putExtra()` dengan konstanta kunci |
| 4  | Penyimpanan sesi | SharedPreferences (`sipolah_session`) lewat `SessionManager` |
| 5  | Status Buka/Tutup | Tabel `app_setting` di Room, reaktif lewat Flow |
| 6  | Antrian salah input | Tombol **Batalkan Antrian** (menghapus nota MENUNGGU_PILAH) |
| 7  | Saklar simulasi luring | Selalu tampil di bagian paling bawah Beranda; keadaan TIDAK disimpan |
| 8  | Rumus stok material | Rincian nota MENUNGGU_BAYAR+SELESAI + penyesuaian stok − bahan batch |
| 9  | Pilah belum selesai, keluar | Tidak disimpan sebagai draf; tampil dialog "Buang perubahan?" |
| 10 | Nomor sama, nama sama | Warga dipakai ulang (reuse) |
| 11 | Nomor sama, nama beda | Ditolak: "Nomor sudah terdaftar atas nama {nama}" |
| 12 | Satuan Paving Plastik | **buah** |
| 13 | Teks strip Riwayat Olah | Disesuaikan per status hasil (lihat PRD Induk 10.4) |
| 14 | Format desimal berat | Titik sebagai pemisah desimal |
| 15 | Inisial avatar | Dua huruf pertama dari kata pertama, kapital (Admin Sumberarum → AD) |
| 16 | FAB Tambah saat Tutup | Tidak diblokir |
| 17 | Ketuk avatar AD di header | Membuka PengaturanActivity |

## Peta Fokus (Referensi Cepat)

| Tahap | Kode | Nama Fokus |
| ----- | ---- | ---------- |
| 1 | 0.1 | Setup proyek dan dependency |
| 1 | 0.2 | Tema, token warna, tipografi, font |
| 1 | 0.3 | Komponen dasar (style, drawable, layout reusable) |
| 1 | 0.4 | Database Room, seed, utilitas |
| 1 | 0.5 | Kerangka navigasi dan bottom nav |
| 1 | A.1 | Splash |
| 1 | A.2 | Login |
| 1 | A.3 | Sesi dan guard login |
| 1 | P.1 | Kerangka Pengaturan, profil, status operasional |
| 1 | P.2 | Ubah Password |
| 1 | P.3 | Keluar dari Akun |
| 1 | P.4 | Jenis Sampah dan Tarif |
| 1 | P.5 | PIC Pengolah |
| 1 | P.6 | Jenis Olahan dan Komposisi |
| 2 | K.1 | Daftar Kumpul, tab, badge, kartu |
| 2 | K.2 | Pagination dan keadaan kosong |
| 2 | K.3 | Lihat Nota dan Tandai Lunas |
| 2 | K.4 | Batalkan Antrian |
| 2 | Q.1 | Antrian Baru: form dan validasi |
| 2 | Q.2 | Saran warga dan pemakaian ulang |
| 2 | Q.3 | Simpan, dialog Antrian Tersimpan, navigasi |
| 2 | L.1 | Pilah: layar, kartu warga, baris dinamis |
| 2 | L.2 | Pilah: kalkulasi, dropdown unik, validasi |
| 2 | L.3 | Pilah: simpan transaksional dan transisi status |
| 3 | O.1 | Olah: tab, kartu stok, daftar batch |
| 3 | O.2 | Sheet Buat Batch |
| 3 | O.3 | Tandai Selesai batch |
| 3 | O.4 | Riwayat Olah |
| 3 | O.5 | Hasil Olahan: Catat Hasil dan Publikasikan |
| 4 | B.1 | Beranda: header, kartu status, filter periode |
| 4 | B.2 | Kartu statistik 2x2 |
| 4 | B.3 | Perlu Ditindaklanjuti |
| 4 | B.4 | Saklar simulasi luring dan banner |
| 4 | Z.1 | Keadaan kosong, loading, rotasi, layar kecil |
| 4 | Z.2 | Uji end-to-end dan APK |
