# PRD Tahap 1: Fondasi, Autentikasi, dan Pengaturan

SipOlah Mobile · Android XML + Kotlin · Dokumen modul tahap awal, mengacu ke PRD Induk v3 · 3 November 2026

## 1. Cara Memakai Dokumen Ini

Dokumen ini adalah tahap pertama dari rangkaian PRD bertahap. Isinya tiga modul: **Fondasi** (setup, tema, komponen, database, navigasi), **Autentikasi** (Splash, Login, sesi), dan **Pengaturan** (profil, status operasional, data master). Setelah tahap ini selesai, aplikasi sudah bisa login, menyimpan data master, dan siap menerima modul Kumpul, Pilah, Olah, dan Beranda di tahap berikutnya.

**Urutan pengiriman ke Antigravity.**

1. Kirim **PRD Induk v3** sekali di awal sebagai konteks (stack, struktur, database, design system, navigasi).
2. Kirim dokumen ini.
3. Kerjakan **satu fokus per prompt**, sesuai peta di bagian 2. Setiap fokus punya prompt siap tempel di akhir uraiannya.

**Aturan kerja.**

- Fokus dikerjakan berurutan sesuai kolom Prasyarat. Jangan melompat.
- Setelah tiap fokus: build berhasil, jalankan di emulator, cocokkan dengan screenshot, lalu commit git dengan pesan berisi kode fokus (contoh: P.2 ubah password).
- Perilaku mengikuti PRD; tampilan mengikuti screenshot di docs/ui-reference/.
- Satu fokus dirancang cukup kecil untuk satu prompt. Bila hasil Antigravity terlalu besar atau melenceng, kecilkan permintaannya, jangan tambah fokus.

**Ukuran fokus.** S sekitar 1 jam, M sekitar 1 sampai 3 jam, L sekitar 3 sampai 6 jam, termasuk review dan perbaikan.

**Keputusan yang sudah divalidasi dan berlaku di dokumen ini:** UI memakai **XML (View system)**, bukan Compose; satuan Paving Plastik adalah buah; status Tutup tidak memblokir fitur lain; ketuk avatar AD membuka Pengaturan; saklar simulasi luring ada di bagian paling bawah Beranda; nomor WhatsApp yang sama dengan nama yang sama memakai ulang warga; berat memakai titik sebagai pemisah desimal.

## 2. Peta Fokus Tahap 1

Total **14 fokus**: Fondasi 5, Autentikasi 3, Pengaturan 6.

| Kode | Fokus | Ukuran | Prasyarat | Lampiran UI |
| --- | --- | --- | --- | --- |
| 0.1 | Setup proyek dan dependency | S | - | - |
| 0.2 | Tema, token warna, tipografi, font | M | 0.1 | 01, 11, 16 |
| 0.3 | Komponen dasar (style, drawable, layout reusable) | L | 0.2 | 01, 11, 12, 14, 15 |
| 0.4 | Database Room, seed, utilitas | L | 0.1 | - |
| 0.5 | Kerangka navigasi dan bottom nav | M | 0.2, 0.3 | 01 |
| A.1 | Splash | S | 0.4, 0.5 | 16 |
| A.2 | Login (tampilan, validasi, verifikasi) | M | A.1 | 16 |
| A.3 | Sesi dan guard login | S | A.2 | - |
| P.1 | Kerangka layar Pengaturan, profil, status operasional | M | 0.4, 0.5, A.3 | 11 |
| P.2 | Ubah Password | S | P.1 | 15 |
| P.3 | Keluar dari Akun | S | P.1, A.3 | 11 |
| P.4 | Jenis Sampah dan Tarif | M | P.1 | 12 |
| P.5 | PIC Pengolah | S | P.1 | 14 |
| P.6 | Jenis Olahan dan Komposisi | L | P.4 | 13 |

Screenshot 16 adalah layar Login dan 17 adalah bagian bawah Beranda dengan saklar simulasi luring (dipakai di tahap Beranda). Daftar lengkap penamaan file ada di PRD Induk bagian 2.

## 3. Konvensi untuk Semua Fokus

| Hal | Aturan |
| --- | --- |
| Bahasa UI | Indonesia, semua teks di res/values/strings.xml, tidak ada teks hard-coded di layout atau Kotlin |
| View binding | Aktif (buildFeatures viewBinding = true); tidak memakai findViewById |
| Arsitektur | Single Activity + Fragment, MVVM + Repository. Fragment hanya menampilkan state dan meneruskan aksi; aturan bisnis ada di ViewModel dan Repository |
| Data ke UI | Repository mengembalikan Flow atau suspend fun; ViewModel menjadikannya LiveData (asLiveData) atau MutableLiveData; Fragment mengamati dengan viewLifecycleOwner |
| Event sekali jalan | Navigasi, Snackbar, dan pesan sukses memakai pembungkus Event\<T> agar tidak muncul ulang saat rotasi |
| Penamaan layout | activity\_, fragment\_, item\_ (baris RecyclerView), dialog\_, sheet\_ (bottom sheet), view\_ (potongan yang di-include) |
| Penamaan id | Awalan tipe + camelCase: tvTitle, etUsername, tilUsername, btnLogin, ivLogo, rvItems, cardProfile, swStatus |
| Daftar | RecyclerView + ListAdapter + DiffUtil; tidak memakai notifyDataSetChanged |
| Dimensi dan warna | Hanya dari dimens.xml, colors.xml, dan style; tidak ada angka atau hex langsung di layout layar |
| Uang dan berat | Rupiah disimpan Long, berat Double; format lewat util RupiahFormat dan WeightFormat |
| Tanggal | Tidak memakai java.time (minSdk 24); pakai Calendar dan SimpleDateFormat dengan Locale id-ID |
| Coroutine | viewModelScope untuk pekerjaan ViewModel; operasi database tidak di main thread |
| Git | Satu commit per fokus |

## 4. Modul 0: Fondasi

Tujuan modul: semua yang dipakai bersama oleh modul fitur tersedia lebih dulu, sehingga fitur berikutnya hanya merakit.

### 0.1 Setup proyek dan dependency (S)

**Tujuan.** Menyiapkan Gradle, dependency, dan kerangka folder tanpa mengubah tampilan.

**Keadaan awal.** Proyek default: MainActivity, activity\_main.xml, dependency appcompat, constraintlayout, material, core-ktx, activity-ktx; Gradle Kotlin DSL dengan libs.versions.toml; minSdk 24, targetSdk 37, package com.example.sipolahmobile.

**Tugas.**

1. Tambah ke libs.versions.toml dan build.gradle.kts (pakai versi stabil terbaru; Antigravity mengecek versinya): fragment-ktx, navigation-fragment-ktx, navigation-ui-ktx, lifecycle-viewmodel-ktx, lifecycle-livedata-ktx, lifecycle-runtime-ktx, recyclerview, room-runtime, room-ktx, room-compiler (lewat KSP), kotlinx-coroutines-android, dan untuk test: junit, room-testing, kotlinx-coroutines-test.
2. Aktifkan plugin KSP; aktifkan viewBinding; tetapkan room.schemaLocation untuk ekspor skema.
3. Ubah tema aplikasi induk ke turunan Material 3 (Theme.Material3.Light.NoActionBar) sebagai tempat berpijak untuk fokus 0.2.
4. Buat kerangka package kosong sesuai PRD Induk bagian 5 (data/local, data/repository, domain, ui/feature/\*, util, di) dan kerangka res (layout, drawable, font, navigation, menu, values).
5. Buat class SipOlahApp (Application) dan daftarkan di AndroidManifest; MainActivity sementara tetap menampilkan layar kosong.
6. Pastikan label aplikasi SipOlah dan ikon launcher default masih berfungsi (ikon kustom menyusul bila ada).

**Kriteria selesai.** Gradle sync dan build berhasil tanpa peringatan dependency; aplikasi berjalan di emulator API 24 dan API terbaru; struktur folder sesuai PRD Induk.

**Prompt Antigravity.**

```
Kerjakan HANYA fokus 0.1 (Setup proyek dan dependency) dari docs/PRD-Tahap-1.md.
Konteks stack: lihat docs/PRD-Induk.md bagian 4 dan 5. Proyek: Kotlin, Gradle KTS,
XML + ViewBinding, package com.example.sipolahmobile, minSdk 24, targetSdk 37.
Tambahkan dependency dan plugin yang tercantum di bagian 0.1, aktifkan viewBinding
dan KSP, buat SipOlahApp dan kerangka package/folder. Jangan membuat layar atau
fitur apa pun. Pastikan build sukses dan sebutkan semua file yang diubah.
```

### 0.2 Tema, token warna, tipografi, font (M)

**Referensi visual.** Screenshot 01, 11, 16. Nilai bertanda (perkiraan) harus dicek terhadap kode Figma Make di docs/ui-reference/figma-make-source/ bila ada.

**Tugas dan isi file.**

**colors.xml** (nama sip\_\*):

| Nama | Hex | Pemakaian |
| --- | --- | --- |
| sip\_bg\_top / sip\_bg\_bottom | #F4FAF6 / #5F9C78 | Gradient latar |
| sip\_primary | #1F6B3F | Tombol utama, avatar, kartu status, ikon aktif |
| sip\_primary\_light (perkiraan) | #2A7F4D | Ujung gradient kartu Status Operasional |
| sip\_text\_primary | #14301F | Judul, nilai |
| sip\_text\_secondary | #5B6B61 | Caption, subtitle |
| sip\_surface | #FFFFFF | Kartu, sheet, dialog |
| sip\_primary\_container | #E3F1E8 | Pill nav aktif, tab aktif, tombol tonal |
| sip\_strip\_bg (perkiraan) | #EEF5F0 | Strip info dalam kartu |
| sip\_input\_bg / sip\_input\_border (perkiraan) | #FAFDFB / #CFE0D5 | Field |
| sip\_readonly\_bg (perkiraan) | #EAEFEB | Field read-only |
| sip\_error / sip\_error\_container / sip\_error\_border | #D94B4B / #FDF1F1 / #F0C4C4 | Error dan tombol Keluar |
| sip\_warning / sip\_warning\_container / sip\_warning\_text | #E8A317 / #FBEFC9 / #7A5200 | Amber, chip Menunggu Bayar |
| sip\_info\_tint (perkiraan) | #E1EAF3 | Tint ikon Batch diolah |
| sip\_published\_bg / sip\_published\_text | #E4F0C8 / #3E5A12 | Chip Dipublikasikan |
| sip\_closed\_card | #4A5A50 | Kartu status saat Tutup |
| sip\_scrim | #66000000 | Latar gelap di belakang sheet dan dialog |

**dimens.xml:** sip\_space\_4/8/12/16/20/24 (dp), sip\_screen\_padding 16dp, sip\_card\_padding 16dp, sip\_radius\_card 16dp, sip\_radius\_field 12dp, sip\_radius\_dialog 24dp, sip\_radius\_sheet 28dp, sip\_field\_height 48dp, sip\_bottom\_nav\_height 64dp, sip\_avatar\_size 40dp.

**Font Inter.** Unduh Inter statis (Regular, Medium, SemiBold, Bold) ke res/font dengan nama inter\_regular, inter\_medium, inter\_semibold, inter\_bold, dan buat font family inter.xml. Terapkan sebagai fontFamily di tema.

**themes.xml (Theme.SipOlah, induk Material 3 Light NoActionBar):** colorPrimary = sip\_primary; colorOnPrimary putih; colorPrimaryContainer = sip\_primary\_container; colorOnPrimaryContainer = sip\_primary; colorSurface putih; colorOnSurface = sip\_text\_primary; colorOnSurfaceVariant = sip\_text\_secondary; colorError = sip\_error; colorOutline = sip\_input\_border; windowBackground = drawable bg\_gradient; statusBarColor dan navigationBarColor transparan; windowLightStatusBar = true; fontFamily = inter. Aplikasi hanya tema terang (tidak ada mode gelap).

**drawable/bg\_gradient.xml:** shape rectangle dengan gradient linear sudut 270 (atas ke bawah), startColor sip\_bg\_top, endColor sip\_bg\_bottom.

**TextAppearance.SipOlah.\*:**

| Style | Ukuran / berat | Dipakai untuk |
| --- | --- | --- |
| Caption | 12sp Regular, sip\_text\_secondary | Caption header |
| PageTitle | 24sp SemiBold | Judul halaman |
| SectionTitle | 16sp Medium | Judul seksi |
| Overline | 10sp SemiBold, huruf kapital, letterSpacing 0.1 | STATUS OPERASIONAL, PENGELOLAAN DATA, KHUSUS PETUGAS |
| CardTitle | 16sp SemiBold | Nama di kartu |
| StatusTitle | 17sp Bold putih | Judul kartu status |
| StatValue | 20sp Bold | Angka statistik |
| Body | 13sp Regular | Isi |
| Label | 11sp Regular, sip\_text\_secondary | ID, label kecil |
| FieldLabel | 12sp Medium | Label di atas field |
| Chip | 10sp SemiBold | Chip dan badge |
| Button | 13sp SemiBold | Tombol |
| Nav | 11sp (aktif Bold) | Label bottom nav |

**ShapeAppearance:** SipOlah.Card (rounded 16dp), SipOlah.Field (rounded 12dp), SipOlah.Sheet (rounded atas 28dp), SipOlah.Dialog (rounded 24dp), SipOlah.Pill (cornerSize 50 persen).

**Penanganan edge-to-edge.** Karena targetSdk 37, aplikasi otomatis tampil edge-to-edge. Sediakan fungsi bantu (extension) untuk menambahkan padding atas dari inset status bar ke root fragment dan padding bawah dari inset navigation bar, dipakai di fokus 0.5.

**Kriteria selesai.** Aplikasi memakai font Inter dan latar gradient di layar kosong; status bar transparan dengan ikon gelap; tidak ada nilai warna atau ukuran yang ditulis langsung di style selain di colors.xml dan dimens.xml.

**Prompt Antigravity.**

```
Kerjakan HANYA fokus 0.2 (Tema, token, tipografi, font) dari docs/PRD-Tahap-1.md.
Referensi visual: docs/ui-reference/01-beranda.png, 11-pengaturan.png,
16-login.png. Buat colors.xml, dimens.xml, themes.xml (Theme.SipOlah),
drawable bg_gradient, font family Inter, TextAppearance.SipOlah.*, dan
ShapeAppearance sesuai tabel di PRD. Terapkan tema di manifest. Jangan membuat
layar. Tampilkan aplikasi dengan layar kosong untuk membuktikan gradient dan font.
```

### 0.3 Komponen dasar (L)

**Referensi visual.** Screenshot 01, 11, 12, 14, 15. Spesifikasi komponen mengikuti PRD Induk bagian 8.

**Tugas.** Buat style, drawable, dan layout reusable berikut, lalu satu layar katalog khusus debug (ComponentCatalogFragment, tidak masuk navigasi rilis) yang menampilkan semuanya untuk dicocokkan dengan screenshot.

| Komponen | Implementasi XML |
| --- | --- |
| Tombol utama | Widget.SipOlah.Button.Primary (MaterialButton, latar sip\_primary, teks putih, tinggi 48dp, cornerRadius 12dp, textAppearance Button) |
| Tombol tonal | Widget.SipOlah.Button.Tonal (latar sip\_primary\_container, teks sip\_primary, stroke 1dp sip\_primary dengan alpha 30 persen) |
| Tombol destruktif | Widget.SipOlah.Button.Destructive (latar sip\_error\_container, stroke sip\_error\_border, teks dan ikon sip\_error) |
| Tombol teks / tautan | Widget.SipOlah.Button.Text (tanpa latar, teks sip\_primary atau sip\_error) |
| Tombol garis putus | View dengan background drawable bg\_dashed\_primary (shape rectangle, radius 12dp, stroke 2dp dashWidth 8dp dashGap 6dp warna sip\_primary), isi ikon plus dan teks, tinggi 44dp (MaterialButton tidak mendukung stroke putus-putus) |
| Kartu | Widget.SipOlah.Card (MaterialCardView, radius 16dp, elevation 2dp, latar putih, tanpa stroke) |
| Field | Widget.SipOlah.TextInputLayout (outlined, radius 12dp, boxBackground sip\_input\_bg, stroke sip\_input\_border, fokus stroke sip\_primary 2dp, error sip\_error; helper dan error 11sp) dan varian read-only (sip\_readonly\_bg) |
| Dropdown | Widget.SipOlah.Dropdown (TextInputLayout ExposedDropdownMenu + MaterialAutoCompleteTextView) |
| Switch | Widget.SipOlah.Switch (MaterialSwitch, track aktif sip\_primary) |
| Chip filter | Widget.SipOlah.Chip.Filter (aktif sip\_primary dan teks putih; nonaktif putih dengan stroke tipis) |
| Chip status | Drawable bg\_chip\_pilah, bg\_chip\_bayar, bg\_chip\_selesai, bg\_chip\_diolah, bg\_chip\_dicatat, bg\_chip\_publikasi (pill) dan TextAppearance Chip; warna mengikuti PRD Induk bagian 8 |
| Avatar | drawable bg\_avatar (rounded 12dp, sip\_primary) dan TextView inisial putih Bold; ukuran 40dp (header), 64dp (profil), 46dp (kartu warga) |
| Kartu status operasional | drawable bg\_status\_card (gradient diagonal sip\_primary ke sip\_primary\_light, radius 16dp) dan varian bg\_status\_card\_closed (sip\_closed\_card) |
| Strip info | drawable bg\_strip (radius 12dp, sip\_strip\_bg) |
| Kotak ikon tint | drawable bg\_icon\_tint (rounded 10dp) dengan varian warna hijau muda, amber, biru abu |
| Bottom sheet | ThemeOverlay.SipOlah.BottomSheet (radius atas 28dp, latar putih, drag handle terlihat, scrim sip\_scrim) |
| Dialog | ThemeOverlay.SipOlah.Dialog (radius 24dp, lebar maksimum 320dp, latar putih) |
| Snackbar | Widget.SipOlah.Snackbar (latar sip\_primary, teks putih, radius 12dp, margin) |
| Bottom nav | Widget.SipOlah.BottomNav (BottomNavigationView, latar putih, indikator aktif sip\_primary\_container berbentuk pill, ikon dan label aktif sip\_primary, tidak aktif sip\_text\_secondary, labelVisibilityMode labeled) |
| Header halaman | layout view\_page\_header.xml (caption di atas judul, avatar di kanan; varian tombol kembali di kiri tanpa avatar) |
| Keadaan kosong | layout view\_empty\_state.xml (ikon, judul, penjelasan) |
| Ikon | Vector asset Material Symbols Outlined: home, shopping\_bag, recycling, settings, person, search, arrow\_back, edit, close, chevron\_right, logout, add, visibility, visibility\_off, info |

**Aturan.** Warna keadaan nonaktif tombol = warna asli dengan alpha 50 persen. Ikon dan label bottom nav mengikuti screenshot 01. Semua komponen memakai token dari 0.2.

**Kriteria selesai.** Layar katalog menampilkan setiap komponen dan terlihat sama dengan padanannya di screenshot 01, 11, 12, 14, 15 (radius, warna, tinggi, font).

**Prompt Antigravity.**

```
Kerjakan HANYA fokus 0.3 (Komponen dasar) dari docs/PRD-Tahap-1.md.
Referensi visual: docs/ui-reference/01, 11, 12, 14, 15. Buat style, drawable, dan
layout reusable pada tabel 0.3, memakai token dari fokus 0.2. Buat
ComponentCatalogFragment (hanya debug) untuk memamerkan semuanya. Jangan membuat
fitur. Bandingkan hasil dengan screenshot dan laporkan perbedaan yang tersisa.
```

### 0.4 Database Room, seed, utilitas (L)

**Tujuan.** Seluruh skema database tersedia sekarang agar tidak ada migrasi di tahap berikutnya, tetapi akses (DAO dan repository) baru dibuat untuk yang dibutuhkan tahap 1.

**Tugas.**

1. **Entity dan enum** untuk seluruh tabel di PRD Induk bagian 7: admin\_user, app\_setting, resident, waste\_type, deposit, deposit\_item, stock\_adjustment, processing\_type, processing\_composition, pic, batch, batch\_material; TypeConverter untuk enum DepositStatus, BatchStatus, ResultState. Indeks UNIQUE sesuai PRD Induk.
2. **DAO dan repository untuk tahap 1:** AdminUserDao (ambil berdasarkan username, ambil profil, ubah hash dan salt), AppSettingDao (get dan observe key is\_open), WasteTypeDao, ProcessingTypeDao beserta composition, PicDao. Repository: AuthRepository, MasterRepository, SettingRepository. DAO transaksi (deposit, batch) menyusul di tahap modul masing-masing.
3. **SipOlahDatabase** versi 1, exportSchema aktif, singleton lewat AppContainer.
4. **DatabaseSeeder** (suspend fun seedIfEmpty): mengisi seluruh data seed PRD Induk bagian 7.6 (admin dan hash, 5 warga, 4 jenis sampah, 5 nota dan rinciannya, 2 jenis olahan dan komposisi, 2 PIC, 3 batch dan bahan, penyesuaian stok, is\_open = true). Dipanggil dari SipOlahApp.onCreate dalam coroutine; AppContainer menyediakan CompletableDeferred seedReady yang selesai setelah seeding.
5. **Util:** PasswordHasher (SHA-256 dengan salt acak 16 byte, hex), WhatsappValidator (normalisasi dan validasi; pola 8\[1-9\] diikuti 7 sampai 10 digit setelah awalan 0), RupiahFormat (Rp18.576), WeightFormat (7.4 kg, 28 kg), DateFormatId (21 Mei 2025), CodeGenerator (nota dan batch).
6. **Tes JVM:** PasswordHasher (hash sama untuk input sama dan salt sama; verifikasi benar dan salah), WhatsappValidator (08, +62, 62, spasi dan tanda hubung, angka terlalu pendek, huruf), RupiahFormat, WeightFormat. Tes DAO (instrumented) opsional untuk query jenis sampah.

**Kriteria selesai.** Instalasi baru membuat database dan seed tanpa crash; admin admin/admin123 terverifikasi lewat PasswordHasher; query stok di PRD Induk bagian 7.3 (bila sudah ditulis) menghasilkan 42.5 / 28 / 67.5 / 16; seluruh tes lulus.

**Prompt Antigravity.**

```
Kerjakan HANYA fokus 0.4 (Database Room, seed, utilitas) dari docs/PRD-Tahap-1.md.
Skema dan data seed: docs/PRD-Induk.md bagian 7. Buat semua entity dan enum,
DAO + repository hanya untuk admin_user, app_setting, waste_type,
processing_type/composition, pic. Buat SipOlahDatabase, DatabaseSeeder
(seedIfEmpty dipanggil di SipOlahApp), AppContainer dengan seedReady, util, dan
tes JVM. Jangan membuat layar. Jelaskan cara memverifikasi seed (mis. lewat Database
Inspector).
```

### 0.5 Kerangka navigasi dan bottom nav (M)

**Referensi visual.** Screenshot 01 (bottom nav).

**Tugas.**

1. **MainActivity** satu-satunya Activity; activity\_main.xml berisi CoordinatorLayout dengan FragmentContainerView (NavHostFragment, defaultNavHost true) dan BottomNavigationView di bawah (Widget.SipOlah.BottomNav). Snackbar dianchor ke bottom nav bila terlihat.
2. **menu/menu\_bottom\_nav.xml** dengan empat item (id sama dengan id tujuan di nav graph): Beranda (home), Kumpul (shopping\_bag), Olah (recycling), Pengaturan (settings), dengan judul sesuai screenshot.
3. **navigation/nav\_graph.xml** startDestination splashFragment. Tujuan: splashFragment, loginFragment, berandaFragment, kumpulFragment, olahFragment, pengaturanFragment. Tujuan Antrian Baru dan Pilah ditambahkan di tahap berikutnya. Aksi global ke loginFragment dengan popUpTo nav\_graph inclusive true (dipakai Keluar). Aksi dari splash ke login dan ke beranda dengan popUpTo splashFragment inclusive.
4. **Visibilitas bottom nav:** OnDestinationChangedListener menampilkan bottom nav hanya pada empat tujuan tab dan menyembunyikannya di Splash, Login (dan nanti Antrian Baru dan Pilah).
5. **Fragment placeholder** untuk Beranda, Kumpul, dan Olah (judul besar dan caption saja, memakai view\_page\_header). SplashFragment dan LoginFragment masih placeholder; diisi di fokus A.1 dan A.2.
6. **Inset:** terapkan helper dari 0.2: root tiap fragment mendapat padding atas dari status bar; bottom nav menangani inset bawah.
7. **Back:** Back di tab awal menutup aplikasi; NavigationUI.setupWithNavController dengan saveState dan restoreState antar tab.

**Kriteria selesai.** Aplikasi mulai dari placeholder Splash; sementara (hingga A.1 selesai) tersedia cara melompat manual ke tab untuk uji; bottom nav tampil hanya di empat tab; berpindah tab bekerja dan item aktif memakai pill hijau muda seperti screenshot 01.

**Prompt Antigravity.**

```
Kerjakan HANYA fokus 0.5 (Kerangka navigasi dan bottom nav) dari docs/PRD-Tahap-1.md.
Referensi visual: docs/ui-reference/01-beranda.png (bottom nav). Buat MainActivity +
activity_main.xml, nav_graph.xml, menu_bottom_nav.xml, fragment placeholder, listener
visibilitas bottom nav, aksi global ke login, dan penanganan inset. Layar Pengaturan
sementara placeholder juga. Pakai komponen dari fokus 0.3.
```

## 5. Modul 1: Autentikasi

Tujuan modul: hanya admin yang bisa masuk; sesi bertahan setelah aplikasi ditutup; keluar membersihkan sesi. Kredensial demo admin / admin123 diverifikasi terhadap hash di database. Modul ini terdiri dari **3 fokus**: Splash (A.1), Login (A.2), Sesi dan guard (A.3).

### A.1 Splash (S)

**Referensi visual.** Screenshot 16 untuk logo dan tagline. Splash sendiri belum punya screenshot; tata letak berikut adalah asumsi yang memakai lockup logo yang sama dengan Login.

**Tata letak (fragment\_splash.xml).** Root ConstraintLayout transparan (gradient berasal dari tema). Di tengah vertikal: ikon logo (ivLogo, 72dp, kotak bersudut 20dp, latar sip\_primary, glif putih), wordmark SipOlah di bawahnya (tvWordmark, 32sp; Sip Bold sip\_primary, Olah Regular sip\_text\_primary), tagline Sistem Informasi dan Pengelolaan Sampah (tvTagline, 11sp, sip\_text\_secondary), lalu CircularProgressIndicator indeterminate (progress, 28dp, sip\_primary) dengan jarak 24dp. Teks wordmark dibuat dengan SpannableString atau dua TextView dalam satu baris.

**Logo.** Ekspor glif logo (lembaran daun/tunas di dalam kotak hijau pada screenshot 16) sebagai SVG dari kode Figma Make, lalu impor lewat Vector Asset menjadi drawable ic\_logo (kotak hijau dan glif putih dalam satu vektor). Bila SVG belum ada, pakai placeholder kotak hijau dengan ikon recycling putih dan tandai TODO.

**Perilaku.**

- Tampil minimal 1,5 detik. Pada saat yang sama menunggu AppContainer.seedReady selesai; navigasi baru berjalan setelah **keduanya** terpenuhi (jeda 1,5 detik dan seed siap).
- Lalu baca SessionManager.isLoggedIn: false, navigasi ke loginFragment; true, navigasi ke berandaFragment. Splash dibuang dari back stack (popUpTo splashFragment inclusive).
- Pekerjaan ditempatkan di lifecycleScope fragment sehingga tidak berjalan bila fragment sudah hilang; rotasi saat Splash tidak boleh menggandakan navigasi.

**Kriteria selesai.** Instalasi baru: Splash lalu Login. Setelah login, tutup paksa, buka lagi: Splash lalu Beranda. Tombol Back dari Login atau Beranda tidak kembali ke Splash. Tidak ada kedipan layar putih (windowBackground gradient sudah aktif).

**Prompt Antigravity.**

```
Kerjakan HANYA fokus A.1 (Splash) dari docs/PRD-Tahap-1.md.
Referensi visual: docs/ui-reference/16-login.png (logo, wordmark, tagline).
Buat SplashFragment + fragment_splash.xml, ic_logo (vector), dan logika:
tunggu 1,5 detik DAN AppContainer.seedReady, lalu cek SessionManager.isLoggedIn
untuk memilih loginFragment atau berandaFragment (popUpTo splash inclusive).
SessionManager belum ada: buat versi minimal (SharedPreferences) sesuai fokus A.3
bagian SessionManager saja.
```

### A.2 Login (M)

**Referensi visual.** Screenshot 16.

**Tata letak (fragment\_login.xml).** Root NestedScrollView (fillViewport true) berisi ConstraintLayout; Activity memakai windowSoftInputMode adjustResize agar kartu tidak tertutup keyboard. Dari atas ke bawah:

1. **Blok merek**, margin 24dp: ivLogo (48dp, ic\_logo) di kiri; di kanannya wordmark SipOlah (28sp; Sip Bold sip\_primary, Olah Regular sip\_text\_primary) dan tagline Sistem Informasi dan Pengelolaan Sampah (tvTagline, 9sp, sip\_text\_secondary) di bawahnya.
2. **Slogan** (tvSlogan): Kelola sampah, tumbuhkan manfaat untuk desa. 15sp, sip\_text\_secondary, dua baris, jarak atas 24dp, margin horizontal 24dp.
3. **Kartu login** (MaterialCardView, margin horizontal 20dp, radius 28dp, padding dalam 20dp, elevation 4dp), jarak atas sekitar 28dp dari slogan. Isi berurutan:
   - Overline KHUSUS PETUGAS (tvOverline, TextAppearance Overline, 9sp, letter spacing lebar).
   - Judul Selamat datang (tvTitle, 26sp Regular, sip\_text\_primary).
   - Subtitle Masuk untuk melanjutkan pengelolaan. (tvSubtitle, 11sp, sip\_text\_secondary).
   - Label Nama pengguna (FieldLabel Bold 12sp) dan field tilUsername/etUsername, hint Masukkan nama pengguna.
   - Label Kata sandi dan field tilPassword/etPassword, hint Masukkan kata sandi, endIconMode password\_toggle (ikon mata seperti screenshot).
   - Teks error tvError (sip\_error, 11sp, awalnya gone) di atas tombol.
   - Tombol btnLogin Masuk (Widget.SipOlah.Button.Primary, lebar penuh, tinggi 48dp, bayangan lembut).
   - Teks demo tvDemo: Demo: admin / admin123 (10sp, tengah; teks admin dan admin123 berwarna sip\_warning\_text, sisanya sip\_text\_secondary).
4. **Footer** tvFooter: Bank Sampah Dusun Sumberarum (10sp, sip\_text\_secondary, tengah), terikat ke dasar layar dengan jarak 16dp dari bawah (di atas inset navigation bar).

Bottom nav disembunyikan (diatur di 0.5).

**Perilaku dan validasi.**

- Tombol Masuk nonaktif selama salah satu field kosong (username dipotong spasinya).
- Verifikasi: cari admin\_user berdasarkan username (tidak membedakan huruf besar kecil), hash password input dengan salt tersimpan, bandingkan memakai MessageDigest.isEqual. Password tidak dipotong spasinya.
- Salah: tampilkan tvError dengan teks **Username atau password salah**; tidak menyebut field mana yang salah; field password dikosongkan fokusnya tetap di password.
- Teks error hilang begitu pengguna mengetik lagi.
- Berhasil: SessionManager.setLoggedIn(true, username), sembunyikan keyboard, navigasi ke berandaFragment dengan popUpTo loginFragment inclusive.
- Selama verifikasi: tombol nonaktif dan teksnya diganti indikator kecil (maksimal sekitar 400 ms; verifikasi dijalankan di Dispatchers.IO).
- IME: etUsername memakai actionNext, etPassword memakai actionDone yang menjalankan login bila tombol aktif.
- Rotasi: teks field dipertahankan (id unik, saveEnabled) dan pesan error dipertahankan lewat ViewModel.
- Tombol Back di Login menutup aplikasi.

**Teks (strings.xml).**

| Kunci | Teks |
| --- | --- |
| login\_overline | KHUSUS PETUGAS |
| login\_title | Selamat datang |
| login\_subtitle | Masuk untuk melanjutkan pengelolaan. |
| login\_label\_username | Nama pengguna |
| login\_hint\_username | Masukkan nama pengguna |
| login\_label\_password | Kata sandi |
| login\_hint\_password | Masukkan kata sandi |
| login\_button | Masuk |
| login\_error\_invalid | Username atau password salah |
| login\_demo | Demo: admin / admin123 |
| login\_slogan | Kelola sampah, tumbuhkan manfaat untuk desa. |
| login\_footer | Bank Sampah Dusun Sumberarum |

**Catatan.** Label field memakai Nama pengguna dan Kata sandi (seperti screenshot), sedangkan pesan error memakai Username dan password (seperti prompt Figma Make asli). Biarkan apa adanya agar sama dengan prototipe.

**State.** LoginViewModel: errorMessage (LiveData String?), isLoading (LiveData Boolean), loginSuccess (Event). Fungsi login(username, password).

**Kriteria selesai.** Tampilan cocok dengan screenshot 16 pada layar 360x800dp (urutan, jarak, radius kartu, font, ikon mata); login benar dan salah berfungsi; keyboard tidak menutupi tombol Masuk; rotasi tidak menghapus isian.

**Prompt Antigravity.**

```
Kerjakan HANYA fokus A.2 (Login) dari docs/PRD-Tahap-1.md.
Referensi visual: docs/ui-reference/16-login.png. Tampilan harus sama dengan
screenshot (abaikan bingkai telepon). Buat fragment_login.xml, LoginFragment,
LoginViewModel, dan AuthRepository.login (verifikasi hash dari tabel admin_user
memakai PasswordHasher dari fokus 0.4). Pakai komponen/style dari fokus 0.3 dan
teks dari tabel strings di bagian A.2. Berhasil: SessionManager.setLoggedIn lalu
navigasi ke berandaFragment (popUpTo login inclusive). Jelaskan cara mengujinya.
```

### A.3 Sesi dan guard login (S)

**Tujuan.** Satu pintu untuk status login dan kebijakan keluar, agar modul lain tidak mengakses SharedPreferences langsung.

**Tugas.**

1. **SessionManager** (data/local/prefs): SharedPreferences bernama sipolah\_session; fungsi isLoggedIn(), setLoggedIn(username), loggedInUsername(), clear(). Instans dibuat di AppContainer.
2. **AuthRepository** menyediakan login(username, password), logout() (memanggil SessionManager.clear()), dan changePassword(old, new) (dipakai P.2).
3. **Guard di MainActivity:** pada onStart, jika SessionManager.isLoggedIn() false dan tujuan aktif adalah salah satu dari empat tab, arahkan ke loginFragment lewat aksi global (menangani kasus sesi hilang). Jika true dan tujuan aktif adalah loginFragment, arahkan ke berandaFragment.
4. **Aksi global** action\_global\_login dengan popUpTo nav\_graph inclusive (sudah dibuat di 0.5) dipanggil oleh Keluar di P.3.
5. Tes JVM untuk AuthRepository memakai fake DAO: login benar, login salah, changePassword (lama salah, lama benar).

**Kriteria selesai.** Status login bertahan setelah aplikasi dimatikan; clear() mengembalikan ke Login pada pembukaan berikutnya; tidak ada kode di luar SessionManager yang menyentuh SharedPreferences sesi.

**Prompt Antigravity.**

```
Kerjakan HANYA fokus A.3 (Sesi dan guard login) dari docs/PRD-Tahap-1.md.
Lengkapi SessionManager, AuthRepository (login/logout/changePassword), guard
di MainActivity, dan tes JVM dengan fake DAO. Jangan mengubah tampilan.
```

## 6. Modul 2: Pengaturan

Tujuan modul: profil admin, status operasional Buka/Tutup, dan pengelolaan data master (jenis sampah dan tarif, jenis olahan dan komposisi, PIC pengolah), ditambah ubah password dan keluar. Data master dari modul ini dipakai oleh Pilah (jenis sampah dan tarif) dan Olah (jenis olahan dan PIC) di tahap berikutnya. Modul ini terdiri dari **6 fokus**: kerangka (P.1), Ubah Password (P.2), Keluar (P.3), Jenis Sampah dan Tarif (P.4), PIC Pengolah (P.5), Jenis Olahan dan Komposisi (P.6).

**Aturan umum modul.**

- Menu yang berbentuk daftar dan formulir sederhana tidak membuka layar baru: Jenis Sampah dan Jenis Olahan memakai **bottom sheet** (BottomSheetDialogFragment), PIC, Ubah Password, dan Keluar memakai **dialog** di tengah layar (sesuai screenshot 12 sampai 15).
- Setiap sheet atau dialog memiliki ViewModel sendiri (by viewModels) yang membaca repository; daftar memakai RecyclerView + ListAdapter dan otomatis ikut berubah lewat Flow.
- Bottom sheet: dibuka dalam keadaan terentang (expanded, skipCollapsed), isi dapat di-scroll, ikut naik saat keyboard muncul (adjustResize); ikon X di judul menutup sheet.
- Dialog: lebar maksimum 320dp, radius 24dp, judul Bold 15sp dengan ikon X di kanan, divider tipis, isi, lalu tombol utama lebar penuh.
- Pesan berhasil memakai Snackbar di atas bottom nav; pesan salah memakai teks error di bawah field.

### P.1 Kerangka layar Pengaturan, profil, status operasional (M)

**Referensi visual.** Screenshot 11.

**Tata letak (fragment\_pengaturan.xml).** NestedScrollView berisi LinearLayout vertikal, padding horizontal 16dp, padding bawah cukup agar tidak tertutup bottom nav.

1. **Header** (include view\_page\_header): caption Akun & operasional, judul Pengaturan, avatar AD di kanan.
2. **cardProfile** (Widget.SipOlah.Card): avatar 64dp (bg\_avatar radius 16dp, tvAvatar Bold putih, inisial AD) di kiri; di kanannya tvName Admin Sumberarum (Bold 16sp), tvRole Petugas Bank Sampah (12sp, sip\_text\_secondary), tvEmail admin@sumberarum.desa.id (11sp, sip\_text\_secondary). Semua dari admin\_user.
3. **cardStatus:** kotak ikon tint hijau muda (ikon home) di kiri; tvStatusTitle Status Operasional (Bold 13sp) dan tvStatusSubtitle Bank sampah sedang buka (11sp); di kanan, tvStatusLabel (Buka atau Tutup, 10sp Bold) di atas swStatus (MaterialSwitch).
4. **tvSectionData:** PENGELOLAAN DATA (Overline).
5. **cardMenu** berisi empat baris item\_settings\_menu.xml dipisah divider tipis: kotak ikon tint (iconBox), tvMenuTitle (Bold 13sp), tvMenuSubtitle (11sp), ivChevron.
6. **btnLogout:** Widget.SipOlah.Button.Destructive, lebar penuh, ikon logout, teks Keluar dari Akun.
7. **tvVersion:** SipOlah versi 1.0 · Dusun Sumberarum (10sp, tengah, versi dari BuildConfig.VERSION\_NAME; aktifkan buildConfig di Gradle bila perlu).

**Baris menu.**

| Baris | Ikon | Judul | Subtitle |
| --- | --- | --- | --- |
| 1 | shopping\_bag | Jenis Sampah & Tarif | N jenis sampah aktif |
| 2 | recycling | Jenis Olahan & Komposisi | N produk olahan |
| 3 | person | PIC Pengolah | N petugas terdaftar |
| 4 | settings | Ubah Password | Perbarui keamanan akun |

N dihitung dari database lewat Flow (jumlah waste\_type aktif, processing\_type, pic) sehingga ikut berubah saat data ditambah.

**Perilaku.**

- Status operasional: swStatus mencerminkan app\_setting is\_open (Flow). Mengubahnya (hanya oleh sentuhan pengguna, bukan saat pembaruan dari data) memanggil SettingRepository.setOpen. Label berubah Buka/Tutup dan subtitle berubah Bank sampah sedang buka / Bank sampah sedang tutup. Nilai bertahan setelah aplikasi dimatikan.
- Ketuk tiap baris menu memanggil fungsi pembuka sheet atau dialog yang diisi di P.2 sampai P.6; pada fokus ini cukup menampilkan Snackbar Segera hadir sebagai penampung.
- Tombol Keluar dari Akun diisi di P.3 (sementara penampung).
- Util Initials.of(nama) menghasilkan **dua huruf pertama dari kata pertama**, huruf kapital (Admin Sumberarum menjadi AD, Umar menjadi UM). Dipakai juga untuk avatar di semua header.
- Ketuk avatar di header Pengaturan tidak melakukan apa-apa (sudah di sini).

**Kriteria selesai.** Tampilan cocok dengan screenshot 11; profil dan angka subtitle berasal dari database; switch tersimpan dan terbaca saat aplikasi dibuka ulang.

**Prompt Antigravity.**

```
Kerjakan HANYA fokus P.1 (Kerangka layar Pengaturan) dari docs/PRD-Tahap-1.md.
Referensi visual: docs/ui-reference/11-pengaturan.png. Buat fragment_pengaturan.xml,
item_settings_menu.xml, PengaturanFragment, PengaturanViewModel (profil, is_open,
hitungan menu dari repository), util Initials. Switch menyimpan ke
SettingRepository.setOpen. Klik menu dan Keluar sementara menampilkan Snackbar
Segera hadir. Pakai komponen dari fokus 0.3.
```

### P.2 Ubah Password (S)

**Referensi visual.** Screenshot 15 (dialog di tengah layar, latar belakang dikaburkan).

**Tata letak (dialog\_change\_password.xml).** Judul Ubah Password dengan ikon X; divider; tiga field berurutan dengan label di atas (Password lama, Password baru, Konfirmasi password), **tanpa ikon mata** (seperti screenshot), inputType textPassword; tombol utama Simpan Password lebar penuh.

**Validasi (berurutan, tampil di bawah field terkait).**

| Kondisi | Pesan |
| --- | --- |
| Password lama kosong | Password lama wajib diisi |
| Password lama tidak cocok dengan hash | Password lama salah |
| Password baru kurang dari 6 karakter | Password baru minimal 6 karakter |
| Password baru sama dengan lama | Password baru harus berbeda |
| Konfirmasi tidak sama dengan baru | Konfirmasi password tidak cocok |

**Perilaku.** Berhasil: buat salt baru, hash password baru, simpan ke admin\_user (AuthRepository.changePassword), tutup dialog, Snackbar Password berhasil diubah. Sesi tidak diakhiri. Verifikasi di thread IO. Tombol nonaktif selama menyimpan.

**Kriteria selesai.** Setelah mengubah password, login dengan password lama gagal dan dengan password baru berhasil; semua pesan validasi tampil sesuai tabel.

**Prompt Antigravity.**

```
Kerjakan HANYA fokus P.2 (Ubah Password) dari docs/PRD-Tahap-1.md.
Referensi visual: docs/ui-reference/15-dialog-password.png. Buat
dialog_change_password.xml, ChangePasswordDialogFragment + ViewModel,
validasi sesuai tabel, pakai AuthRepository.changePassword. Hubungkan ke baris
menu Ubah Password di PengaturanFragment. Tambah tes JVM untuk validasi.
```

### P.3 Keluar dari Akun (S)

**Tata letak.** Dialog konfirmasi (MaterialAlertDialogBuilder dengan ThemeOverlay.SipOlah.Dialog): judul Keluar dari akun?, pesan Anda akan kembali ke halaman login., tombol Batal (tonal) dan Keluar (teks sip\_error Bold).

**Perilaku.** Ketuk btnLogout membuka dialog. Konfirmasi Keluar memanggil AuthRepository.logout() (SessionManager.clear()) lalu navigasi lewat action\_global\_login (popUpTo nav\_graph inclusive), sehingga back stack kosong dan bottom nav tersembunyi. Batal menutup dialog.

**Kriteria selesai.** Setelah Keluar muncul Login; tombol Back dari Login menutup aplikasi (tidak kembali ke Pengaturan); membuka ulang aplikasi menampilkan Login; data database tidak berubah.

**Prompt Antigravity.**

```
Kerjakan HANYA fokus P.3 (Keluar dari Akun) dari docs/PRD-Tahap-1.md.
Buat dialog konfirmasi dan hubungkan btnLogout ke AuthRepository.logout +
action_global_login. Pastikan back stack bersih dan bottom nav tersembunyi.
```

### P.4 Jenis Sampah dan Tarif (M)

**Referensi visual.** Screenshot 12 (bottom sheet).

**Tata letak (sheet\_waste\_type.xml dalam NestedScrollView).**

1. Baris judul: tvSheetTitle Jenis Sampah & Tarif (Bold 15sp) dan btnClose (ikon X); divider.
2. rvWasteTypes: item\_waste\_type.xml berisi tvName (Bold 13sp), tvTariff (11sp, contoh Rp3.200 / kg) dan btnEdit (ikon pensil) di kanan; divider antar item. Hanya jenis sampah aktif. Urut sesuai id.
3. Divider, lalu judul seksi tvFormTitle Tambah Jenis Baru (SectionTitle).
4. Field tilName (label Nama). Satu baris dua kolom: tilUnit (label Satuan, dropdown, default kg) dan tilTariff (label Tarif, angka, awalan Rp).
5. btnSubmit Tambah Jenis (utama, lebar penuh) dan btnCancelEdit Batal edit (Button.Text, gone kecuali mode edit).

**Perilaku.**

- Satuan: kg, buah, liter. Tarif memakai TextWatcher pemformat ribuan (RupiahTextWatcher) dan disimpan sebagai Long; maksimum 9 digit.
- **Tambah:** validasi, simpan waste\_type (is\_active true), Snackbar Jenis sampah ditambahkan, form dikosongkan, daftar bertambah, subtitle menu di Pengaturan ikut berubah.
- **Edit tarif (mode edit):** ketuk pensil mengubah tvFormTitle menjadi Edit Tarif {nama}, tilName dan tilUnit terkunci (nonaktif), tilTariff terisi tarif saat ini dan mendapat fokus, btnSubmit menjadi Simpan Tarif, btnCancelEdit muncul. Simpan memperbarui tariff\_per\_unit saja, Snackbar Tarif diperbarui, form kembali ke mode tambah. **Tidak ada hapus.**
- Perubahan tarif hanya berlaku untuk transaksi berikutnya (nota lama memakai tariff\_snapshot).

**Validasi.**

| Kondisi | Pesan |
| --- | --- |
| Nama kosong | Nama jenis sampah wajib diisi |
| Nama sudah ada (tanpa membedakan huruf besar kecil) | Jenis sampah sudah ada |
| Tarif kosong atau 0 | Tarif harus lebih dari 0 |

**Kriteria selesai.** Tampilan cocok dengan screenshot 12 (data seed muncul: Botol Plastik Rp3.200, Kertas Rp2.400, Organik Rp1.000, Logam Rp6.800, semua per kg); tambah dan edit tarif tersimpan dan tetap ada setelah aplikasi dibuka ulang; nama duplikat ditolak.

**Prompt Antigravity.**

```
Kerjakan HANYA fokus P.4 (Jenis Sampah dan Tarif) dari docs/PRD-Tahap-1.md.
Referensi visual: docs/ui-reference/12-sheet-jenis-sampah.png. Buat sheet_waste_type.xml,
item_waste_type.xml, WasteTypeSheetFragment (BottomSheetDialogFragment), ViewModel,
adapter ListAdapter, RupiahTextWatcher, mode tambah dan mode edit tarif, validasi
sesuai tabel. Hubungkan ke baris menu pertama. Tambah tes JVM untuk validasi.
```

### P.5 PIC Pengolah (S)

**Referensi visual.** Screenshot 14 (dialog di tengah layar).

**Tata letak (dialog\_pic.xml).** Judul PIC Pengolah dengan ikon X; divider; rvPic dengan item\_pic.xml (tvName Bold 13sp, tvRoleLabel Petugas pengolahan 11sp), tinggi daftar dibatasi (maksimum sekitar 40 persen layar, scroll di dalam) agar form tetap terlihat; divider; label Nama PIC dan tilName; label Nomor WhatsApp dan tilWhatsapp (keyboard phone); tombol utama Tambah PIC.

**Validasi dan perilaku.**

| Kondisi | Pesan |
| --- | --- |
| Nama kosong | Nama PIC wajib diisi |
| Nomor kosong | Nomor WhatsApp wajib diisi |
| Format tidak valid (WhatsappValidator) | Format nomor WhatsApp tidak valid |
| Nomor sudah ada | Nomor sudah terdaftar |

Berhasil: simpan pic (nomor ternormalisasi), form dikosongkan, daftar bertambah, subtitle menu ikut berubah, Snackbar PIC ditambahkan. Tidak ada edit atau hapus.

**Kriteria selesai.** Tampilan cocok dengan screenshot 14 (Pak Hadi dan Ibu Rina dari seed); nomor duplikat ditolak; PIC baru tersimpan permanen.

**Prompt Antigravity.**

```
Kerjakan HANYA fokus P.5 (PIC Pengolah) dari docs/PRD-Tahap-1.md.
Referensi visual: docs/ui-reference/14-dialog-pic.png. Buat dialog_pic.xml,
item_pic.xml, PicDialogFragment + ViewModel + adapter, validasi sesuai tabel
(pakai WhatsappValidator dari 0.4). Hubungkan ke baris menu PIC Pengolah.
```

### P.6 Jenis Olahan dan Komposisi (L)

**Referensi visual.** Screenshot 13 (bottom sheet).

**Tata letak (sheet\_processing\_type.xml dalam NestedScrollView).**

1. Baris judul Jenis Olahan & Komposisi dengan ikon X; divider.
2. rvProcessingTypes: item\_processing\_type.xml berisi tvName (Bold 13sp), tvSubtitle (11sp; bahan dipisah koma, lalu titik tengah, lalu tarif per satuan, contoh Organik · Rp5.000/kg dan Botol Plastik · Rp4.500/buah) dan btnEdit (pensil).
3. Divider, tvFormTitle Tambah Jenis Olahan.
4. tilName (label Nama olahan); baris dua kolom tilUnit (Satuan, dropdown kg, buah, liter) dan tilValue (Tarif nilai, angka, awalan Rp); tilDescription (label Deskripsi, multiline 3 baris).
5. **Komposisi bahan:** label Komposisi bahan; tilIngredient (dropdown berisi jenis sampah aktif yang belum dipilih, hint Pilih bahan); di bawahnya chipGroupIngredients (Chip dengan ikon tutup untuk menghapus) berisi bahan terpilih.
6. btnSubmit Simpan Olahan dan btnCancelEdit Batal edit (gone kecuali mode edit).

**Perilaku.**

- Memilih bahan dari dropdown menambahkannya sebagai chip dan menghapusnya dari opsi dropdown; menutup chip mengembalikannya ke opsi.
- **Tambah:** simpan processing\_type beserta processing\_composition dalam satu transaksi (Snackbar Jenis olahan disimpan).
- **Edit:** ketuk pensil mengisi form dengan data tersebut dan chip komposisi saat ini, tvFormTitle menjadi Edit Jenis Olahan, btnSubmit menjadi Simpan Perubahan, btnCancelEdit muncul. Menyimpan mengganti komposisi lama dengan yang baru dalam satu transaksi. Perubahan hanya memengaruhi batch berikutnya, batch lama tidak berubah. Tidak ada hapus.
- Subtitle menu di Pengaturan (N produk olahan) ikut berubah.

**Validasi.**

| Kondisi | Pesan |
| --- | --- |
| Nama kosong | Nama olahan wajib diisi |
| Nama sudah ada | Jenis olahan sudah ada |
| Satuan belum dipilih | Satuan wajib dipilih |
| Tarif nilai kosong atau 0 | Tarif nilai harus lebih dari 0 |
| Tidak ada bahan terpilih | Pilih minimal satu bahan |

**Kriteria selesai.** Tampilan cocok dengan screenshot 13 (Kompos: Organik · Rp5.000/kg; Paving Plastik: Botol Plastik · Rp4.500/buah); tambah dan edit tersimpan dengan komposisinya; data tetap ada setelah aplikasi dibuka ulang.

**Prompt Antigravity.**

```
Kerjakan HANYA fokus P.6 (Jenis Olahan dan Komposisi) dari docs/PRD-Tahap-1.md.
Referensi visual: docs/ui-reference/13-sheet-jenis-olahan.png. Buat
sheet_processing_type.xml, item_processing_type.xml,
ProcessingTypeSheetFragment + ViewModel + adapter, dropdown bahan + ChipGroup,
mode tambah dan edit (transaksi untuk processing_type + composition), validasi
sesuai tabel. Hubungkan ke baris menu Jenis Olahan & Komposisi. Tambah tes JVM.
```

## 7. Pengujian dan Penutup Tahap 1

**Skenario uji tahap 1 (di emulator, instalasi baru).**

1. Buka aplikasi: Splash sekitar 1,5 detik lalu Login. Tidak ada bottom nav di keduanya.
2. Login dengan data salah: muncul Username atau password salah. Login admin / admin123: masuk ke Beranda placeholder dengan bottom nav empat item.
3. Tutup paksa dan buka lagi: langsung ke Beranda. Putar layar di Login dan Pengaturan: isian dan state tidak hilang.
4. Pengaturan: profil dan versi tampil; ubah switch ke Tutup, tutup paksa aplikasi, buka lagi: tetap Tutup.
5. Jenis Sampah: data seed tampil; tambah jenis baru (Kaca, kg, tarif 1.500); edit tarif Botol Plastik; coba nama duplikat dan tarif 0. Subtitle menu menjadi 5 jenis sampah aktif.
6. Jenis Olahan: tambah olahan baru dengan satu bahan; edit komposisi Kompos; coba tanpa bahan.
7. PIC: tambah PIC; coba nomor yang sama dua kali.
8. Ubah Password: semua pesan validasi; ubah berhasil; Keluar; login dengan password lama gagal dan password baru berhasil.
9. Keluar: kembali ke Login, Back menutup aplikasi.
10. Database Inspector: data seed lengkap (5 nota, 3 batch, penyesuaian stok) walau belum ada layar yang menampilkannya.

**Tes otomatis yang harus lulus.** PasswordHasher, WhatsappValidator, RupiahFormat, WeightFormat, Initials, AuthRepository (fake DAO), validasi ViewModel untuk Ubah Password, Jenis Sampah, PIC, dan Jenis Olahan.

**Checklist kecocokan UI tahap 1** (emulator 360x800dp dibanding screenshot 11 sampai 16): font Inter dan ukuran teks; radius kartu 16dp, kartu login 28dp, sheet 28dp, dialog 24dp; warna tombol utama, tonal, destruktif; pill hijau muda pada item bottom nav aktif; ikon pensil, X, chevron, mata; label dan teks persis sama (huruf besar kecil, tanda baca); jarak antar kartu dan padding layar; status bar transparan dengan ikon gelap; tidak ada teks terpotong pada 360dp dan 411dp.

**Definisi selesai tahap 1.** Seluruh 14 fokus lulus kriteria masing-masing; skenario uji di atas lulus; build debug dapat dipasang; kode tersimpan di git dengan satu commit per fokus.

**Tahap berikutnya (dokumen terpisah).** Tahap 2: Kumpul, Antrian Baru, dan Pilah (alur nota). Tahap 3: Olah (batch, riwayat, hasil). Tahap 4: Beranda dan penyempurnaan. Peta fokus seluruh tahap ada di PRD Induk bagian 3.
