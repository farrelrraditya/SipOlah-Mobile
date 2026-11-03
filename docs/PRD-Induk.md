# PRD Induk SipOlah Mobile v3

Aplikasi Android admin bank sampah Dusun Sumberarum · Kotlin + XML (View system) · Versi 3.0 · 3 November 2026 · Menggantikan v2 (Compose)

## 1. Ringkasan

SipOlah adalah aplikasi satu peran (admin / petugas bank sampah) untuk mencatat antrian dan setoran warga, memilah dan menghitung nilai sampah, menandai pembayaran, mengelola batch pengolahan, mencatat dan mempublikasikan hasil olahan, serta mengatur data master. Data disimpan lokal (offline-first) di perangkat.

Dokumen ini adalah **PRD Induk**: konteks global, stack, struktur proyek, database, design system, navigasi, dan peta pengembangan per fokus. Spesifikasi rinci tiap modul dikirim terpisah per tahap (bagian 2 dan 3). Sumber: prompt Figma Make, 17 screenshot prototipe Vercel, dan keputusan pemilik proyek.

### 1.1 Perubahan dari v2

| Area | v2 | v3 (dokumen ini) |
| --- | --- | --- |
| UI toolkit | Jetpack Compose | **XML (View system)** karena diwajibkan dosen |
| Cara kirim ke Antigravity | Satu PRD besar | **Bertahap:** PRD Induk + satu dokumen per tahap, tiap tahap dipecah menjadi fokus kecil bersiap prompt |
| Urutan pengembangan | Setup lalu modul | Fondasi, Autentikasi, Pengaturan lebih dulu (Tahap 1), lalu alur nota, Olah, Beranda |
| Layar dengan screenshot | 15 | 17 (tambah Login dan bagian bawah Beranda) |
| Antrian | Tidak bisa dibatalkan | Ada tombol **Batalkan Antrian** |
| Saklar simulasi luring | Hanya build debug | Selalu tampil di **bagian paling bawah Beranda** |
| Penyimpanan sesi dan status Buka/Tutup | DataStore | SharedPreferences untuk sesi; tabel app\_setting di Room untuk Buka/Tutup (reaktif) |

### 1.2 Siklus status nota

| Status | Arti | Dibuat oleh | Aksi di kartu | Berikutnya |
| --- | --- | --- | --- | --- |
| MENUNGGU\_PILAH | Warga masuk antrian; sampah belum dipilah, belum ada rincian dan total | Simpan Antrian | **Lanjut Pilah**, **Batalkan** | MENUNGGU\_BAYAR, atau dihapus bila dibatalkan |
| MENUNGGU\_BAYAR | Sudah dipilah, total biaya terhitung, belum dibayar | Tandai Selesai Pilah | Lihat Nota, Tandai Lunas | SELESAI |
| SELESAI | Sudah dibayar | Tandai Lunas | Lihat Nota | (akhir) |

### 1.3 Cakupan

**Di luar cakupan:** landing page publik warga, grafik, halaman manajemen warga, riwayat tarif, audit log, manajemen akun admin, backend server, sinkronisasi cloud, dan mode gelap.

**Layar:** Splash, Login, Beranda, Kumpul (empat tab), Antrian Baru, Pilah, Olah (tiga tab), Pengaturan beserta sheet dan dialognya.

## 2. Dokumen dan Cara Kerja Bertahap

| Dokumen | Isi | Kapan dikirim |
| --- | --- | --- |
| PRD Induk (ini) | Konteks global | Sekali di awal, dan dirujuk setiap tahap |
| PRD Tahap 1 | Fondasi, Autentikasi, Pengaturan (14 fokus) | Sekarang |
| PRD Tahap 2 | Kumpul, Antrian Baru, Pilah (10 fokus) | Setelah Tahap 1 lulus |
| PRD Tahap 3 | Olah (5 fokus) | Setelah Tahap 2 lulus |
| PRD Tahap 4 | Beranda dan Finalisasi (6 fokus) | Setelah Tahap 3 lulus |

**Aturan kerja.** Satu fokus per prompt, berurutan; build, uji di emulator, cocokkan dengan screenshot, lalu commit git sebelum lanjut. Perilaku mengikuti PRD, tampilan mengikuti screenshot, kecuali bagian bertanda **Direvisi**.

### 2.1 Folder referensi UI (disarankan disertakan)

Screenshot dilampirkan agar Antigravity meniru tata letak, jarak, dan nuansa visual yang sulit diuraikan dengan kata. Taruh di dalam proyek agar bisa dirujuk lewat path.

```
SipOlahMobile/
├── docs/
│   ├── PRD-Induk.md
│   ├── PRD-Tahap-1.md  (Tahap 2, 3, 4 menyusul)
│   ├── DESIGN_TOKENS.md        (salin tabel warna, tipografi, bentuk dari PRD Tahap 1 fokus 0.2)
│   └── ui-reference/
│       ├── 01-beranda.png ... 17-beranda-bawah.png
│       └── figma-make-source/   (kode hasil Figma Make; sangat disarankan)
├── app/
└── ...
```

| Nama file | Isi | Catatan |
| --- | --- | --- |
| 01-beranda.png | Beranda, filter Hari |  |
| 02-kumpul-menunggu-pilah.png | Kumpul, tab Menunggu Pilah | **Direvisi:** tanpa kg dan Rp, tombol Lanjut Pilah dan Batalkan |
| 03-tambah-setoran-kosong.png | Tambah Setoran, kondisi awal | **Direvisi:** dipecah menjadi Antrian Baru dan Pilah |
| 04-tambah-setoran-terisi.png | Tambah Setoran, dua baris | Acuan baris sampah di layar Pilah |
| 05-kumpul-menunggu-bayar.png | Kumpul, tab Menunggu Bayar |  |
| 06-kumpul-selesai.png | Kumpul, tab Selesai |  |
| 07-olah-sedang-diolah.png | Olah, tab Sedang Diolah |  |
| 08-olah-riwayat.png | Olah, tab Riwayat Olah | Teks strip **direvisi** per status hasil |
| 09-olah-hasil.png | Olah, tab Hasil Olahan |  |
| 10-olah-catat-hasil-sheet.png | Sheet Catat Hasil |  |
| 11-pengaturan.png | Pengaturan |  |
| 12-sheet-jenis-sampah.png | Sheet Jenis Sampah dan Tarif |  |
| 13-sheet-jenis-olahan.png | Sheet Jenis Olahan dan Komposisi |  |
| 14-dialog-pic.png | Dialog PIC Pengolah |  |
| 15-dialog-password.png | Dialog Ubah Password |  |
| 16-login.png | Layar Login |  |
| 17-beranda-bawah.png | Beranda bagian bawah: kartu Perlu Ditindaklanjuti dan saklar Simulasi mode luring |  |

**Tips.** (1) Ekspor kode Figma Make ke figma-make-source agar warna, ukuran font, dan padding pasti; nilai bertanda perkiraan bisa diganti dari sana. (2) Lampirkan hanya screenshot milik fokus yang dikerjakan. (3) Bingkai telepon dan notch di screenshot tidak dibuat. (4) Nama dan angka di screenshot adalah data uji, jangan di-hard-code.

## 3. Peta Pengembangan per Modul dan Fokus

Total **35 fokus** dalam 9 modul dan 4 tahap. Satu fokus dirancang cukup kecil untuk satu prompt (S sekitar 1 jam, M sekitar 1 sampai 3 jam, L sekitar 3 sampai 6 jam).

| Tahap | Modul | Jumlah fokus | Fokus |
| --- | --- | --- | --- |
| 1 | 0. Fondasi | 5 | 0.1 Setup proyek (S); 0.2 Tema, token, font (M); 0.3 Komponen dasar (L); 0.4 Database, seed, utilitas (L); 0.5 Kerangka navigasi (M) |
| 1 | 1. Autentikasi | 3 | A.1 Splash (S); A.2 Login (M); A.3 Sesi dan guard (S) |
| 1 | 2. Pengaturan | 6 | P.1 Kerangka, profil, status operasional (M); P.2 Ubah Password (S); P.3 Keluar (S); P.4 Jenis Sampah dan Tarif (M); P.5 PIC Pengolah (S); P.6 Jenis Olahan dan Komposisi (L) |
| 2 | 3. Kumpul | 4 | K.1 Daftar, tab, badge, kartu (M); K.2 Pagination dan keadaan kosong (S); K.3 Lihat Nota dan Tandai Lunas (M); K.4 Batalkan Antrian (S) |
| 2 | 4. Antrian Baru | 3 | Q.1 Form dan validasi (M); Q.2 Saran warga dan pemakaian ulang (S); Q.3 Simpan, dialog Antrian Tersimpan, navigasi (M) |
| 2 | 5. Pilah | 3 | L.1 Layar, kartu warga, baris dinamis (M); L.2 Kalkulasi, dropdown unik, validasi (M); L.3 Simpan transaksional dan transisi status (M) |
| 3 | 6. Olah | 5 | O.1 Tab, kartu stok, daftar batch (M); O.2 Sheet Buat Batch (L); O.3 Tandai Selesai (S); O.4 Riwayat Olah (S); O.5 Hasil Olahan: Catat Hasil dan Publikasikan (M) |
| 4 | 7. Beranda | 4 | B.1 Header, kartu status, filter periode (M); B.2 Kartu statistik 2x2 (M); B.3 Perlu Ditindaklanjuti (S); B.4 Saklar simulasi luring dan banner (S) |
| 4 | 8. Finalisasi | 2 | Z.1 Keadaan kosong, loading, rotasi, layar kecil (M); Z.2 Uji end-to-end dan APK (M) |

**Mengapa urutannya begini.** Fondasi dan Autentikasi diperlukan semua layar. Pengaturan lebih dulu karena menjadi sumber data master (tarif untuk Pilah, jenis olahan dan PIC untuk Olah). Kumpul lebih dulu dari Antrian dan Pilah agar daftar bisa diuji dengan data seed sebelum pembuat datanya ada. Beranda terakhir karena membaca data semua modul.

## 4. Stack Teknis

| Aspek | Keputusan |
| --- | --- |
| Bahasa dan build | Kotlin, Gradle Kotlin DSL (.kts), version catalog libs.versions.toml; minSdk 24, targetSdk 37; package com.example.sipolahmobile |
| UI | XML (View system), Material Components dengan tema Material 3, ViewBinding |
| Arsitektur | Single Activity + Fragment, MVVM, Repository |
| Navigasi | Navigation Component (nav\_graph.xml) + BottomNavigationView; argumen lewat Bundle (tanpa plugin Safe Args) |
| Daftar | RecyclerView + ListAdapter + DiffUtil |
| Sheet dan dialog | BottomSheetDialogFragment; DialogFragment atau MaterialAlertDialogBuilder dengan layout kustom |
| Tab | TabLayout dengan indikator pill (atau ChipGroup) |
| Database | Room (SQLite) dengan KSP |
| Sesi login | SharedPreferences lewat SessionManager |
| Status Buka/Tutup | Tabel app\_setting di Room (Flow, reaktif lintas layar) |
| Async | Kotlin Coroutines + Flow; ke UI lewat LiveData (asLiveData) |
| Font | Inter (res/font) |
| Tanggal | Calendar dan SimpleDateFormat (tanpa java.time karena minSdk 24) |
| Tes | JUnit, kotlinx-coroutines-test, room-testing |

**Dependency baru** (di atas appcompat, constraintlayout, material, core-ktx, activity-ktx yang sudah ada): fragment-ktx, navigation-fragment-ktx, navigation-ui-ktx, lifecycle-viewmodel-ktx, lifecycle-livedata-ktx, lifecycle-runtime-ktx, recyclerview, room-runtime, room-ktx, room-compiler (KSP), kotlinx-coroutines-android. Aktifkan viewBinding dan plugin KSP. Versi: stabil terbaru, dicek saat fokus 0.1.

## 5. Struktur Proyek

```
com.example.sipolahmobile/
├── SipOlahApp.kt                       (Application; membuat AppContainer, menjalankan seeder)
├── MainActivity.kt                     (NavHost + bottom nav + guard login)
├── di/AppContainer.kt                  (database, repository, SessionManager, seedReady)
├── data/
│   ├── local/
│   │   ├── SipOlahDatabase.kt, Converters.kt, DatabaseSeeder.kt
│   │   ├── entity/  dao/  relation/
│   │   └── prefs/SessionManager.kt
│   └── repository/                     (AuthRepository, SettingRepository, MasterRepository,
│                                        DepositRepository, ProcessingRepository, DashboardRepository)
├── domain/model/                       (enum status, model UI)
├── ui/
│   ├── common/                         (Event, adapter dasar, extension inset, TextWatcher)
│   └── feature/
│       ├── splash/  login/  beranda/  kumpul/  antrian/  pilah/  olah/  pengaturan/
└── util/                               (PasswordHasher, WhatsappValidator, RupiahFormat,
                                         WeightFormat, DateFormatId, CodeGenerator, Initials)

res/
├── layout/       activity_, fragment_, item_, dialog_, sheet_, view_
├── drawable/     bg_*, ic_*
├── font/         inter_*
├── menu/         menu_bottom_nav.xml
├── navigation/   nav_graph.xml
└── values/       colors.xml, dimens.xml, strings.xml, themes.xml, styles.xml
```

Setiap fitur berisi XxxFragment, XxxViewModel, dan (bila ada daftar) XxxAdapter, di dalam foldernya sendiri.

## 6. Arsitektur dan Konvensi

**Alur data.** Fragment mengamati LiveData dari ViewModel (viewLifecycleOwner) dan meneruskan aksi pengguna ke ViewModel. ViewModel memanggil Repository. Repository memanggil DAO Room dan mengembalikan Flow atau suspend fun. Aturan bisnis (validasi, perhitungan nilai, transisi status) hanya ada di ViewModel dan Repository, tidak di Fragment.

**Konvensi ringkas** (rincian di PRD Tahap 1 bagian 3): semua teks di strings.xml dan berbahasa Indonesia; tanpa angka atau hex langsung di layout; penamaan layout dan id berawalan tipe; event sekali jalan memakai pembungkus Event\<T>; RecyclerView memakai ListAdapter; operasi database di thread IO; satu commit git per fokus.

**Keadaan reaktif lintas layar.** Daftar nota, stok, status Buka/Tutup, dan angka Beranda berasal dari Flow Room sehingga perubahan di satu layar otomatis tampil di layar lain tanpa muat ulang.

## 7. Desain Database (Room)

### 7.1 Prinsip dan enum

**Prinsip.** (1) Data transaksi menyimpan snapshot tarif, jadi mengubah tarif tidak mengubah nota lama. (2) Nilai turunan (stok, angka Beranda, total) dihitung lewat query, tidak disimpan. (3) Perubahan yang menyentuh lebih dari satu tabel memakai @Transaction. (4) Uang disimpan Long (Rupiah), berat Double (kg), waktu Long (epoch milidetik). (5) Seluruh skema dibuat sekali di fokus 0.4 agar tidak ada migrasi di tahap berikutnya.

| Enum | Nilai |
| --- | --- |
| DepositStatus | MENUNGGU\_PILAH, MENUNGGU\_BAYAR, SELESAI |
| BatchStatus | DIOLAH, SELESAI |
| ResultState | BELUM\_DICATAT, DICATAT, DIPUBLIKASIKAN |

### 7.2 Tabel

| Tabel | Kolom | Catatan |
| --- | --- | --- |
| admin\_user | id PK, username UNIQUE, password\_hash, password\_salt, display\_name, role\_label, email | Satu baris seed. Hash SHA-256 + salt acak 16 byte (cukup untuk prototipe) |
| app\_setting | key PK, value | Pasangan kunci-nilai; kunci is\_open bernilai true atau false (status Buka/Tutup) |
| resident | id PK, name, whatsapp UNIQUE, created\_at | whatsapp ternormalisasi 62xxxxxxxxxx, tampil 08xxxxxxxxxx |
| waste\_type | id PK, name UNIQUE (tanpa membedakan huruf besar kecil), unit, tariff\_per\_unit, is\_active, created\_at | Tidak ada hapus |
| deposit | id PK, code UNIQUE, resident\_id FK, status, queued\_at, sorted\_at NULL, paid\_at NULL, total\_cost default 0 | Tanggal di kartu = queued\_at |
| deposit\_item | id PK, deposit\_id FK (cascade), waste\_type\_id FK, weight\_kg, tariff\_snapshot, line\_value | UNIQUE(deposit\_id, waste\_type\_id); line\_value = berat x tariff\_snapshot dibulatkan ke Rupiah |
| stock\_adjustment | id PK, waste\_type\_id FK, delta\_kg, note, created\_at | Stok awal / koreksi; seed memakainya |
| processing\_type | id PK, name UNIQUE, unit, value\_per\_unit, description | value\_per\_unit = Tarif nilai |
| processing\_composition | processing\_type\_id FK, waste\_type\_id FK, PK gabungan | Bahan baku yang diizinkan |
| pic | id PK, name, whatsapp UNIQUE | Penanggung jawab pengolahan |
| batch | id PK, code UNIQUE, processing\_type\_id FK, pic\_id FK, status, started\_at, finished\_at NULL, result\_state, result\_weight\_kg NULL, result\_value NULL, result\_recorded\_at NULL, published\_at NULL | result\_state awal BELUM\_DICATAT; result\_value adalah total Rupiah, bukan per satuan |
| batch\_material | id PK, batch\_id FK (cascade), waste\_type\_id FK, weight\_kg | Bahan yang dipakai per batch |

**Relasi.** resident 1..N deposit; deposit 1..N deposit\_item; waste\_type 1..N deposit\_item, stock\_adjustment, batch\_material; processing\_type N..N waste\_type lewat processing\_composition; processing\_type 1..N batch; pic 1..N batch; batch 1..N batch\_material.

### 7.3 Query turunan

**Stok Material Siap Olah** = bobot rincian nota yang sudah dipilah + penyesuaian stok - bahan yang dipakai batch. Nota Menunggu Pilah tidak punya rincian sehingga tidak ikut.

```
SELECT w.id, w.name,
  COALESCE((SELECT SUM(i.weight_kg) FROM deposit_item i
            JOIN deposit d ON d.id = i.deposit_id
            WHERE i.waste_type_id = w.id
              AND d.status IN ('MENUNGGU_BAYAR','SELESAI')), 0)
+ COALESCE((SELECT SUM(a.delta_kg) FROM stock_adjustment a
            WHERE a.waste_type_id = w.id), 0)
- COALESCE((SELECT SUM(m.weight_kg) FROM batch_material m
            WHERE m.waste_type_id = w.id), 0) AS stock_kg
FROM waste_type w WHERE w.is_active = 1 ORDER BY w.id
```

**Daftar nota Kumpul:** filter status (atau semua), ORDER BY queued\_at DESC, id DESC, LIMIT :limit (awal 10, bertambah 10). Jumlah per status untuk badge tab dikembalikan sebagai Flow.

**Beranda** (rentang: awal hari ini, awal minggu berjalan yang dimulai Senin, atau awal bulan berjalan):

- Sampah terkumpul = SUM(weight\_kg) rincian pada nota dengan sorted\_at dalam rentang.
- Nilai sampah = SUM(total\_cost) nota dengan sorted\_at dalam rentang.
- Hasil olahan = SUM(result\_weight\_kg) batch dengan result\_recorded\_at dalam rentang.
- Batch diolah = COUNT batch berstatus DIOLAH (snapshot, tidak mengikuti filter).
- Setoran menunggu pilah = COUNT nota MENUNGGU\_PILAH; Setoran menunggu bayar = COUNT nota MENUNGGU\_BAYAR; Batch siap dicatat = COUNT batch SELESAI dengan result\_state BELUM\_DICATAT. Badge = jumlah ketiganya.

### 7.4 Aturan integritas dan transaksi

1. **Simpan Antrian** (satu transaksi): cari warga berdasarkan nomor ternormalisasi, buat baru bila belum ada; buat kode nota; insert deposit status MENUNGGU\_PILAH, total\_cost 0, queued\_at sekarang.
2. **Batalkan Antrian:** hanya untuk nota MENUNGGU\_PILAH; menghapus baris deposit tersebut (belum ada rincian). Data warga tidak ikut terhapus.
3. **Tandai Selesai Pilah** (satu transaksi): pastikan nota masih MENUNGGU\_PILAH; minimal satu baris valid; insert deposit\_item dengan tariff\_snapshot dan line\_value; total\_cost = jumlah line\_value; set MENUNGGU\_BAYAR dan sorted\_at.
4. **Tandai Lunas:** hanya dari MENUNGGU\_BAYAR; set SELESAI dan paid\_at.
5. **Buat Batch** (satu transaksi): hitung ulang stok di dalam transaksi, tolak bila ada bahan melebihi stok; insert batch (DIOLAH) dan batch\_material.
6. **Tandai Selesai batch:** hanya dari DIOLAH; set SELESAI dan finished\_at.
7. **Catat Hasil:** hanya batch SELESAI dengan BELUM\_DICATAT; berat dan nilai lebih dari 0; set DICATAT dan result\_recorded\_at. **Publikasikan:** hanya dari DICATAT; set DIPUBLIKASIKAN dan published\_at.
8. **Kode:** nota SPL-{angka} dengan angka = MAX angka + 1 (seed berakhir di 24016, nota baru pertama SPL-24017); batch BTH-{3 digit} (setelah BTH-008 menjadi BTH-009).
9. **Normalisasi WhatsApp:** buang spasi, tanda hubung, dan tanda kurung; awalan +62, 62, atau 0 disamakan menjadi 62. Pola valid setelah awalan 0: 8\[1-9\] diikuti 7 sampai 10 digit.
10. **Pemakaian ulang warga:** nomor yang sama dengan nama yang sama (tanpa membedakan huruf besar kecil) memakai ulang warga; nomor yang sama dengan nama berbeda ditolak dengan pesan Nomor sudah terdaftar atas nama {nama}.
11. Edit tarif jenis sampah hanya memengaruhi transaksi berikutnya.
12. Room version 1, exportSchema aktif; untuk prototipe boleh fallbackToDestructiveMigration.

### 7.5 Penyimpanan di luar tabel transaksi

- **Sesi login:** SharedPreferences sipolah\_session (is\_logged\_in, username) lewat SessionManager.
- **Status Buka/Tutup:** app\_setting key is\_open, default true; diamati lewat Flow oleh Pengaturan dan Beranda.

### 7.6 Data seed (cocok dengan screenshot)

Seeder berjalan sekali (seedIfEmpty) saat aplikasi pertama dibuka; Splash menunggu seeding selesai. Semua angka di screenshot dihasilkan dari data ini, bukan di-hard-code.

**Admin.** username admin, password admin123 (disimpan sebagai hash), display\_name Admin Sumberarum, role\_label Petugas Bank Sampah, email admin@sumberarum.desa.id. **Pengaturan:** is\_open = true.

**Warga.** Umar 081234567801, Sari 081234567802, Budi 081234567803, Sri Wahyuni 081234567804, Darto 081234567805.

**Jenis sampah.** Botol Plastik Rp3.200/kg, Kertas Rp2.400/kg, Organik Rp1.000/kg, Logam Rp6.800/kg.

| Kode | Warga | Tanggal | Status | Rincian | Total |
| --- | --- | --- | --- | --- | --- |
| SPL-24012 | Darto | 16 Mei 2025 | SELESAI | Botol Plastik 7 kg | Rp22.400 |
| SPL-24013 | Sri Wahyuni | 18 Mei 2025 | MENUNGGU\_BAYAR | Kertas 8 kg | Rp19.200 |
| SPL-24014 | Budi | 19 Mei 2025 | SELESAI | Organik 12 kg | Rp12.000 |
| SPL-24015 | Sari | 20 Mei 2025 | MENUNGGU\_BAYAR | Botol Plastik 4 kg + Logam 2 kg | Rp26.400 |
| SPL-24016 | Umar | 21 Mei 2025 | MENUNGGU\_PILAH | (belum ada) | Rp0 |

Hasilnya: badge tab Menunggu Pilah 1, Menunggu Bayar 2, Selesai 2, sama dengan screenshot awal.

**Jenis olahan.** Kompos (kg, tarif nilai Rp5.000, bahan Organik, deskripsi Pupuk kompos dari sampah organik). Paving Plastik (**buah**, tarif nilai Rp4.500, bahan Botol Plastik, deskripsi Paving block dari plastik daur ulang).

**PIC.** Pak Hadi 081234567811, Ibu Rina 081234567812.

| Kode | Olahan | PIC | Bahan | Status | Hasil |
| --- | --- | --- | --- | --- | --- |
| BTH-006 | Kompos | Pak Hadi | Organik 32 kg | SELESAI, DIPUBLIKASIKAN | 22 kg, Rp110.000 |
| BTH-007 | Paving Plastik | Ibu Rina | Botol Plastik 18 kg | SELESAI, BELUM\_DICATAT | - |
| BTH-008 | Kompos | Pak Hadi | Organik 25 kg | DIOLAH | - |

**Penyesuaian stok (Stok awal):** Botol Plastik +49.5, Kertas +20, Organik +112.5, Logam +14. Hasilnya stok Botol Plastik 42.5 kg (7+4+49.5-18), Kertas 28 kg (8+20), Organik 67.5 kg (12+112.5-32-25), Logam 16 kg (2+14), sama dengan kartu Material Siap Olah di screenshot.

Nota seed bertanggal 2025, jadi pada instalasi baru filter Hari di Beranda menampilkan 0 kg dan Rp0 sampai ada transaksi hari ini; tampilan nol harus rapi.

## 8. Design System

Sumber kebenaran token (warna, dimensi, tipografi, bentuk) dan implementasi XML-nya ada di **PRD Tahap 1, fokus 0.2 dan 0.3**. Bagian ini memuat prinsip dan spesifikasi komponen yang dipakai lintas tahap.

### 8.1 Prinsip visual

- Nuansa hijau lembut: latar gradient putih kehijauan (atas #F4FAF6, bawah #5F9C78), kartu putih bersudut membulat, satu aksen hijau tua (#1F6B3F) untuk semua aksi utama.
- Header halaman: caption kecil di atas judul besar; avatar AD di kanan (ketuk membuka Pengaturan).
- Status ditunjukkan lewat chip berwarna. Tombol utama hijau tua penuh; tombol sekunder berlatar hijau muda; aksi destruktif berwarna merah lembut.
- Edge-to-edge, hanya tema terang. Bingkai telepon dan notch di screenshot tidak dibuat.

### 8.2 Chip status

| Status | Latar | Teks |
| --- | --- | --- |
| Menunggu Pilah | #E3F1E8 | #1F6B3F |
| Menunggu Bayar | #FBEFC9 | #7A5200 |
| Selesai | #E3F1E8 | #1F6B3F |
| Sedang Diolah | #EEF5F0 | #5B6B61 (Bold) |
| Dicatat | #FBEFC9 | #7A5200 |
| Dipublikasikan | #E4F0C8 | #3E5A12 |

### 8.3 Komponen layar yang dipakai lintas modul

- **PageHeader:** caption di atas judul, avatar AD 40dp di kanan; varian dengan tombol kembali (Antrian Baru, Pilah) tanpa avatar.
- **Kartu Status Operasional** (Beranda): gradient hijau radius 16dp; label kapital STATUS OPERASIONAL kiri atas, chip Buka kanan atas, judul Bank sampah buka, subtitle Siap menerima setoran warga, tautan Atur bergaris bawah di kanan bawah (membuka Pengaturan). Keadaan Tutup: latar abu hijau tua #4A5A50, chip Tutup, judul Bank sampah tutup, subtitle Setoran warga belum diterima.
- **Chip filter periode:** Hari, Minggu, Bulan; aktif hijau tua teks putih, tidak aktif putih.
- **Kartu statistik 2x2:** kotak ikon tint di kiri atas, label 11sp, nilai 20sp Bold. Ikon: Sampah terkumpul (tas belanja, tint hijau muda), Nilai sampah (rumah, hijau muda), Hasil olahan (daur ulang, amber), Batch diolah (roda gigi, biru abu).
- **Kartu Perlu Ditindaklanjuti:** judul di kiri, badge bulat berisi jumlah total di kanan; tiga baris berpenanda titik (amber, merah, hijau) + teks + angka Bold + chevron.
- **Baris Simulasi mode luring** (screenshot 17): di bawah kartu Perlu Ditindaklanjuti, tanpa kartu latar; kiri teks Simulasi mode luring (Bold 12sp) dan subtitle Tampilkan peringatan koneksi (10sp, sip\_text\_secondary); kanan MaterialSwitch (default mati). Bila menyala, banner Data mungkin belum terbaru muncul di bawah header. Keadaan tidak disimpan.
- **Tab** (Kumpul, Olah): TabLayout yang bisa di-scroll; tab aktif berupa pill #E3F1E8 dengan teks hijau Bold; badge hitungan kecil pada tab Kumpul.
- **Kartu nota dan kartu batch:** ID 11sp + chip di baris atas, nama 16sp SemiBold, strip #EEF5F0 radius 12dp berisi data, tombol di baris bawah.
- **Total Biaya:** kartu hijau tua; label Total Biaya, baris N jenis sampah, nilai Rupiah 22sp Bold di kanan.
- **Tombol garis putus** (+ Tambah Baris): stroke putus-putus hijau 2dp, radius 12dp.
- **FAB extended:** teks Tambah (Kumpul) dan Buat Batch (Olah) dengan ikon plus, hijau tua, kanan bawah di atas bottom nav.
- **Bottom nav:** Beranda, Kumpul, Olah, Pengaturan; item aktif dengan pill #E3F1E8.

### 8.4 Perilaku visual umum

- Pesan sukses lewat Snackbar hijau tua di atas bottom nav; pesan salah inline di bawah field.
- Daftar kosong memakai keadaan kosong (ikon, judul, satu kalimat).
- Format Rupiah Rp18.576; berat memakai titik desimal seperti screenshot (42.5 kg, 28 kg); input berat menerima titik dan koma; tanggal 21 Mei 2025 (nama bulan Indonesia).
- Inisial avatar: dua huruf pertama dari kata pertama, kapital (Admin Sumberarum menjadi AD, Umar menjadi UM).

## 9. Navigasi

| Tujuan (nav graph) | Layar | Bottom nav | Screenshot |
| --- | --- | --- | --- |
| splashFragment | Splash | Tidak | - |
| loginFragment | Login | Tidak | 16 |
| berandaFragment | Beranda | Ya | 01, 17 |
| kumpulFragment | Kumpul (4 tab) | Ya | 02, 05, 06 |
| antrianBaruFragment | Antrian Baru | Tidak | 03 (direvisi) |
| pilahFragment (argumen depositId) | Pilah | Tidak | 03, 04 (direvisi) |
| olahFragment | Pengolahan (3 tab) | Ya | 07, 08, 09, 10 |
| pengaturanFragment | Pengaturan | Ya | 11 sampai 15 |

**Aturan.**

- Splash dan Login dibuang dari back stack setelah berpindah (popUpTo inclusive). Aksi global ke login dengan popUpTo nav\_graph inclusive dipakai oleh Keluar.
- Empat tab berbagi satu NavHost dengan saveState dan restoreState; Back di tab awal menutup aplikasi.
- Dari Antrian Baru: Simpan Antrian membuka dialog pilihan. Kembali ke Kumpul kembali ke tab Menunggu Pilah; Lanjut Pilah membuka pilahFragment dengan Antrian Baru dibuang dari back stack.
- Dari Pilah: Tandai Selesai Pilah kembali ke Kumpul tab Menunggu Bayar.
- Back dengan isian belum disimpan di Antrian Baru atau Pilah menampilkan dialog Buang perubahan? (Batal / Buang).
- Ketuk avatar AD di header tab membuka Pengaturan. Status Tutup tidak memblokir fitur apa pun.
- Argumen antar layar lewat Bundle dengan konstanta kunci (tanpa Safe Args).

## 10. Ringkasan Fungsional Modul Tahap 2 sampai 4

Bagian ini menjaga konteks keputusan agar konsisten sebelum dokumen rinci tiap tahap dikirim. Layout XML, id view, dan prompt per fokus ada di dokumen tahap masing-masing.

### 10.1 Kumpul Sampah (Tahap 2, screenshot 02, 05, 06)

- Header: caption Kelola setoran warga, judul Kumpul Sampah, avatar AD. Tab yang bisa di-scroll: Menunggu Pilah (badge), Menunggu Bayar (badge), Selesai (badge), Semua. Tab awal Menunggu Pilah, atau tab yang diminta navigasi.
- Daftar kartu nota (terbaru di atas), pagination 10 per halaman dengan tombol Muat lebih banyak, FAB extended Tambah yang membuka Antrian Baru (tidak diblokir saat status Tutup).

| Status | Strip | Tombol |
| --- | --- | --- |
| MENUNGGU\_PILAH (**direvisi**) | Tanggal di kiri; Belum dipilah di kanan; tanpa kg dan Rp | **Batalkan** (destruktif, tonal) + **Lanjut Pilah** (utama) |
| MENUNGGU\_BAYAR | Tanggal, total berat, total biaya (Bold) | Lihat Nota (tonal) + Tandai Lunas (utama) |
| SELESAI | Tanggal, total berat, total biaya | Lihat Nota (tonal) |

- **Lihat Nota:** dialog dengan baris Warga, Tanggal, Status; tabel Jenis Sampah, Berat, Nilai; Total Biaya; tombol Tutup. Bila SELESAI, tambah baris Dilunasi.
- **Tandai Lunas:** dialog yang menampilkan Total Biaya sebagai informasi (tanpa input) dengan tombol Batal dan Tandai Lunas; konfirmasi memindahkan nota ke Selesai.
- **Batalkan Antrian:** dialog konfirmasi Batalkan antrian? dengan teks Antrian SPL-24016 atas nama Umar akan dihapus. dan tombol Kembali serta Batalkan Antrian (destruktif); sesudahnya nota terhapus, badge berkurang, Snackbar Antrian dibatalkan.

### 10.2 Antrian Baru (Tahap 2, direvisi dari screenshot 03)

- Header dengan tombol kembali: caption Setoran baru, judul Tambah Setoran. Seksi 1. Data warga: field Nama warga (saran warga terdaftar saat mengetik) dan Nomor WhatsApp; kartu info Berat dan jenis sampah diisi pada tahap pilah, setelah sampah ditimbang.; tombol utama **Simpan Antrian**.
- Validasi: Nama warga wajib diisi; Nomor WhatsApp wajib diisi; Format nomor WhatsApp tidak valid; nomor sama atas nama lain ditolak (Nomor sudah terdaftar atas nama {nama}, dengan tautan Gunakan data ini); nomor sama dengan nama sama memakai ulang warga.
- Setelah tersimpan: dialog Antrian Tersimpan dengan dua tombol **Kembali ke Kumpul** (tab Menunggu Pilah) dan **Lanjut Pilah** (membuka Pilah).

### 10.3 Pilah (Tahap 2, screenshot 03 dan 04)

- Header dengan tombol kembali: caption kode nota, judul Pilah Sampah. Kartu warga (avatar inisial, nama, nomor; tanpa tautan Ganti).
- Baris sampah dinamis: jenis sampah (dropdown, satu jenis hanya sekali), Berat (kg), Nilai otomatis (read-only, berat x tarif), tautan merah Hapus baris bila lebih dari satu baris; tombol garis putus + Tambah Baris; kartu Total Biaya; tombol utama **Tandai Selesai Pilah** (nonaktif sampai semua baris berat lebih dari 0).
- Simpan: nota menjadi MENUNGGU\_BAYAR dengan rincian dan total; buka Kumpul tab Menunggu Bayar. Isian tidak disimpan sebagai draf; keluar menampilkan Buang perubahan?.

### 10.4 Olah (Tahap 3, screenshot 07 sampai 10)

- Tiga tab: Sedang Diolah, Riwayat Olah, Hasil Olahan. Sedang Diolah: kartu Stok Tersedia (Material Siap Olah, stok per jenis dari query 7.3), kartu batch, tombol Tandai Selesai (dengan konfirmasi), FAB Buat Batch.
- **Sheet Buat Batch:** Jenis Olahan, PIC Pengolah (wajib; PIC wajib dipilih), input berat tiap bahan sesuai komposisi dengan info stok; Bahan baku melebihi stok bila melebihi; minimal satu bahan berbobot.
- **Riwayat Olah** (strip **direvisi** per status hasil): BELUM\_DICATAT = Selesai diproses dan siap dicatat hasilnya; DICATAT = Hasil sudah dicatat, siap dipublikasikan; DIPUBLIKASIKAN = Hasil sudah dipublikasikan.
- **Hasil Olahan:** Catat Hasil (sheet: Berat hasil dan Nilai jual, keduanya kosong, nilai jual adalah total Rupiah), lalu Publikasikan (dengan konfirmasi).

### 10.5 Beranda (Tahap 4, screenshot 01 dan 17)

- Header Selamat Datang, Admin; kartu Status Operasional (Buka/Tutup dari Pengaturan); filter Hari / Minggu / Bulan; kartu statistik 2x2 (Sampah terkumpul, Nilai sampah, Hasil olahan, Batch diolah); kartu Perlu Ditindaklanjuti (ketuk baris membuka tab terkait); baris saklar **Simulasi mode luring** di bagian paling bawah (menampilkan banner Data mungkin belum terbaru bila menyala).

## 11. Template Prompt untuk Antigravity (XML)

Gunakan untuk setiap fokus; ganti bagian dalam kurung siku. Dokumen tahap sudah menyediakan prompt siap tempel untuk tiap fokus, jadi template ini dipakai bila perlu prompt tambahan atau perbaikan.

```
Konteks: Proyek Android SipOlah Mobile (Kotlin, Gradle KTS, package
com.example.sipolahmobile, minSdk 24, targetSdk 37). UI memakai XML + ViewBinding
(BUKAN Compose), Single Activity + Fragment, MVVM + Repository, Room,
Navigation Component. Semua teks UI berbahasa Indonesia di strings.xml.

Dokumen acuan: docs/PRD-Induk.md dan docs/PRD-Tahap-[N].md.
Referensi visual: [file di docs/ui-reference/ untuk fokus ini].

Tugas: kerjakan HANYA fokus [kode: nama]. Jangan membuat fitur dari fokus lain.

Aturan:
- Tampilan harus sama dengan screenshot (tata letak, warna, radius, jarak, ikon,
  teks). Abaikan bingkai telepon dan notch.
- Perilaku mengikuti PRD. Bila PRD dan screenshot berbeda pada bagian bertanda
  Direvisi, ikuti PRD.
- Gunakan style, warna, dan dimensi dari colors.xml, dimens.xml, styles.xml;
  jangan menulis hex atau angka langsung di layout.
- Data selalu dari Room lewat repository; jangan hard-code angka dari screenshot.
- Sebutkan file yang dibuat atau diubah. Pastikan proyek bisa di-build dan
  jelaskan cara mengujinya di emulator.
```

**Cara kerja yang disarankan.** Minta rencana singkat (daftar file) dahulu, setujui, lalu jalankan. Setelah selesai, bandingkan hasil emulator dengan screenshot. Bila ada error, tempel pesan error ke prompt berikutnya; jangan lanjut ke fokus baru sebelum fokus sekarang lulus.

## 12. Keputusan yang Sudah Divalidasi dan Hal Terbuka

| No | Hal | Keputusan |
| --- | --- | --- |
| 1 | Screenshot Login dan Beranda bawah | Sudah ada (16 dan 17) dan dipakai |
| 2 | Tampilan status Tutup | Kartu abu hijau tua, chip Tutup (disetujui) |
| 3 | FAB Tambah saat Tutup | Tidak diblokir |
| 4 | Ketuk avatar AD | Membuka Pengaturan (disetujui) |
| 5 | Satuan Paving Plastik | **buah** |
| 6 | Saklar simulasi luring | Selalu tampil di bagian paling bawah Beranda, label Simulasi mode luring |
| 7 | Pilihan satuan | kg, buah, liter |
| 8 | Pilah belum selesai lalu keluar | Tidak disimpan sebagai draf |
| 9 | Nomor sama, nama sama | Warga dipakai ulang |
| 10 | Antrian salah input | Tombol **Batalkan Antrian** (menghapus nota) |
| 11 | Teks strip Riwayat Olah | Disesuaikan dengan status hasil |
| 12 | Format desimal berat | Titik, sesuai screenshot |
| 13 | UI toolkit | XML (diwajibkan dosen) |

**Hal terbuka yang masih perlu kamu cek:**

1. **Struktur layar.** PRD memakai Single Activity + Fragment. Jika dosen mewajibkan satu Activity per layar, kabari agar dokumen tahap disesuaikan (Fragment menjadi Activity, dialog tetap sama).
2. **LiveData atau Flow di UI.** PRD memakai LiveData di Fragment dan Flow di Repository. Sesuaikan bila materi kuliah memakai pola lain.
3. **Logo.** Ekspor SVG logo dari kode Figma Make agar ikon di Splash dan Login identik.
4. **Teks login.** Label field memakai Nama pengguna dan Kata sandi, pesan error memakai Username atau password salah (sama seperti prototipe). Ubah bila ingin seragam.
5. **Screenshot tambahan yang membantu** (taruh di ui-reference, penomoran lanjut dari 18): Splash, Lihat Nota, Tandai Lunas, Buat Batch, tab Semua, keadaan Tutup di Beranda, banner luring menyala, dialog Batalkan Antrian, mode edit tarif, dan dialog Keluar.
