# PRD Tahap 3: Olah (Pengolahan)

SipOlah Mobile · Android XML + Kotlin · Dokumen modul tahap 3, mode **sekali jalan**, mengacu ke PRD Induk v3, PRD Tahap 1, dan PRD Tahap 2 · 3 November 2026

## 1. Cara Memakai Dokumen Ini

Tahap 3 membangun modul **Olah**: stok material siap olah, pembuatan batch pengolahan, penyelesaian batch, riwayat, pencatatan hasil, dan publikasi hasil. Modul ini terdiri dari **5 fokus** (O.1 sampai O.5). Berbeda dari tahap sebelumnya, tahap ini dikerjakan **sekali jalan**: satu prompt (bagian 2) menyuruh Antigravity mengerjakan kelima fokus berurutan dalam satu sesi. Fokus tetap ada sebagai urutan internal dan titik periksa (build dan commit lokal), bukan sebagai prompt terpisah.

**Gerbang masuk (Tahap 1 dan 2 harus lulus).** Periksa sebelum mengirim prompt.

1. Build debug berhasil; login, Pengaturan, dan seluruh alur Kumpul, Antrian Baru, dan Pilah berfungsi sesuai skenario uji Tahap 2.
2. Seed lengkap, khususnya 3 batch (BTH-006, BTH-007, BTH-008), 2 jenis olahan beserta komposisi, 2 PIC, dan penyesuaian stok. Pada instalasi baru kartu stok harus bernilai Botol Plastik 42.5, Kertas 28, Organik 67.5, Logam 16 (angka berubah bila sudah ada nota yang dipilah; itu wajar).
3. Tersedia dari tahap sebelumnya: NavigationRequestViewModel (tabSelectRequest, kumpulTabRequest, snackbarMessage), ConfirmDialogFragment generik, pola TabLayout pill dari Kumpul (view\_tab\_badge), tema bottom sheet dan dialog, RupiahTextWatcher (dari P.4), WeightFormat, RupiahFormat, WeightInput, ProcessingTypeDao beserta komposisi, PicDao, WasteTypeDao.
4. Pengaturan: jenis olahan, komposisi, dan PIC dapat ditambah dan diedit (data master dipakai sheet Buat Batch).
5. Olah masih berupa placeholder; git bersih.

**Taruh dokumen ini** di docs/PRD-Tahap-3.md. Screenshot yang dipakai: **07, 08, 09, 10** (sudah ada di docs/ui-reference/); gaya kartu juga mengacu ke 02 dan 05.

**Mode sekali jalan: konsekuensinya.** Tidak ada pemeriksaan manual di antara fokus, jadi (1) spesifikasi di dokumen ini sengaja lengkap dengan angka, teks, dan aturan; (2) Antigravity wajib membangun dan menjalankan tes sebelum lanjut ke fokus berikutnya; (3) bila ada ambiguitas, Antigravity memilih opsi PRD yang paling konservatif dan mencatatnya di laporan akhir, bukan berhenti bertanya; (4) kamu memeriksa hasil sekali di akhir memakai skenario di bagian 7.

## 2. Prompt Tunggal untuk Antigravity

Kirim prompt ini **sekali**, setelah dokumen ini tersimpan di docs/PRD-Tahap-3.md.

```
PERAN DAN MODE KERJA
Kamu melanjutkan proyek Android SipOlah Mobile (Kotlin, XML + ViewBinding, BUKAN
Compose; Single Activity + Fragment, MVVM + Repository, Room, Navigation Component,
SharedPreferences untuk sesi). Tahap 1 dan Tahap 2 sudah selesai dan berjalan.
Sekarang kerjakan TAHAP 3 (modul Olah) SEKALI JALAN: kelima fokus O.1 sampai O.5
berurutan dalam satu sesi, tanpa berhenti menunggu persetujuan di antara fokus.

PENGGANTI ATURAN SEBELUMNYA (khusus sesi ini)
- Aturan 'berhenti setelah tiap fokus' dan 'saya yang commit' diganti: setelah tiap
  fokus, jalankan build dan tes yang relevan; jika gagal, perbaiki sampai lulus SEBELUM
  lanjut; lalu buat satu commit lokal per fokus dengan pesan 'O.1: ...', 'O.2: ...', dst.
  sebagai titik periksa.
- Aturan lain tetap berlaku: UI XML + ViewBinding, semua teks Indonesia di strings.xml,
  tanpa hex atau dimensi langsung di layout, data dari Room lewat repository, tanpa
  java.time, tampilan sama dengan screenshot (abaikan bingkai telepon dan notch).

LANGKAH 0: BACA DAN PERIKSA (sebelum menulis kode)
1. Baca docs/PRD-Tahap-3.md sampai habis (dokumen utama). Baca juga docs/PRD-Induk.md
   bagian 7 (database, terutama 7.3 query stok dan 7.4 aturan transaksi), bagian 8, dan
   bagian 10.4. Lihat gambar docs/ui-reference/07, 08, 09, 10 (dan 02, 05 untuk gaya kartu).
2. Periksa 'gerbang masuk' di bagian 1 dokumen terhadap proyek sekarang. Jika ada item
   yang tidak ada atau penamaannya berbeda, sesuaikan dengan yang ada di proyek (jangan
   membuat duplikat) dan catat di laporan akhir. Jika build baseline gagal, perbaiki dulu.

LANGKAH 1 SAMPAI 5: KERJAKAN BERURUTAN
O.1 Olah: tab, kartu stok, daftar batch berjalan (bagian 5.1)
O.2 Olah: sheet Buat Batch (bagian 5.2)
O.3 Olah: Tandai Selesai (bagian 5.3)
O.4 Olah: Riwayat Olah (bagian 5.4)
O.5 Olah: Hasil Olahan, Catat Hasil, Publikasikan (bagian 5.5)
Pada mode ini implementasikan perilaku AKHIR langsung; jangan membuat placeholder
Segera hadir. Ikuti teks, angka, ukuran, dan aturan persis seperti di dokumen.

BATASAN
- Jangan menambah fitur di luar PRD (tidak ada edit atau hapus batch, tidak ada grafik).
- Jangan mengubah perilaku Tahap 1 dan 2. Perubahan yang diizinkan hanya yang disebut di
  dokumen: olahTabRequest di NavigationRequestViewModel, warna baru di colors.xml, dan
  penambahan query di DAO.
- Jangan menebak perilaku yang tidak ada di PRD; pilih opsi PRD yang paling konservatif
  dan catat di laporan sebagai 'Keputusan otomatis'.
- Operasi tulis yang menyentuh lebih dari satu tabel wajib @Transaction dan dijaga status.

VERIFIKASI AKHIR
Jalankan seluruh tes JVM dan instrumented yang disebut di dokumen, build assembleDebug,
lalu telusuri skenario uji bagian 7 secara logis terhadap kode (dan di emulator bila
tersedia). Bandingkan tampilan dengan screenshot 07, 08, 09, 10.

FORMAT LAPORAN AKHIR
A. Ringkasan per fokus (O.1 sampai O.5): apa yang dibuat, file baru dan file yang diubah,
   hash commit.
B. Hasil build dan tes (jumlah lulus dan gagal; jika ada yang gagal, jelaskan).
C. Keputusan otomatis dan penyesuaian terhadap proyek (item bagian 'gerbang masuk' yang
   berbeda, ambiguitas yang kamu putuskan sendiri).
D. Perbedaan yang tersisa antara tampilan dan screenshot.
E. Hal yang tidak sempat atau tidak bisa diverifikasi, dan cara saya memverifikasinya.
```

## 3. Peta Fokus Tahap 3

| Kode | Fokus | Ukuran | Prasyarat | Lampiran UI |
| --- | --- | --- | --- | --- |
| O.1 | Tab, kartu stok, daftar batch berjalan | M | Tahap 2 | 07 |
| O.2 | Sheet Buat Batch (validasi stok dan PIC, transaksi) | L | O.1 | 07 |
| O.3 | Tandai Selesai | S | O.1 | 07 |
| O.4 | Riwayat Olah | S | O.3 | 08 |
| O.5 | Hasil Olahan: Catat Hasil dan Publikasikan | M | O.3 | 09, 10 |

**Alur batch (ringkasan).** Buat Batch membuat batch DIOLAH dan langsung mengurangi stok. Tandai Selesai membuat batch SELESAI dengan result\_state BELUM\_DICATAT. Catat Hasil membuatnya DICATAT. Publikasikan membuatnya DIPUBLIKASIKAN. Tidak ada jalan mundur dan tidak ada edit atau hapus batch.

## 4. Keputusan Teknis Bersama Tahap 3

### 4.1 Navigasi

Tidak ada tujuan baru: olahFragment sudah ada sebagai tab bottom nav. Tambahkan ke NavigationRequestViewModel (bagian 3.2 PRD Tahap 2) olahTabRequest: LiveData Event dari enum OlahTab (SEDANG\_DIOLAH, RIWAYAT, HASIL). OlahFragment mengamatinya dan memilih tab yang diminta; dipakai Beranda di Tahap 4 (baris Batch siap dicatat membuka tab Hasil Olahan). Avatar AD di header memakai tabSelectRequest ke Pengaturan seperti di Kumpul.

### 4.2 Lapisan data

Buat **BatchDao** dan **ProcessingRepository** (Tahap 1 hanya membuat DAO master). Status disimpan sebagai nama enum; parameter di query memakai String.

**Stok per jenis sampah** (query dari PRD Induk 7.3; Flow): bobot rincian nota berstatus MENUNGGU\_BAYAR atau SELESAI + penyesuaian stok - bahan batch. Hasil: StockItem(wasteTypeId, name, stockKg) untuk jenis sampah aktif, urut id.

**Bahan sebuah jenis olahan:** SELECT w.id, w.name FROM processing\_composition c JOIN waste\_type w ON w.id = c.waste\_type\_id WHERE c.processing\_type\_id = :typeId AND w.is\_active = 1 ORDER BY w.id; digabung dengan stok di repository menjadi IngredientOption(wasteTypeId, name, stockKg).

**Daftar batch:**

```
SELECT b.id AS id, b.code AS code, pt.name AS typeName, p.name AS picName,
       b.status AS status, b.started_at AS startedAt, b.finished_at AS finishedAt,
       b.result_state AS resultState, b.result_weight_kg AS resultWeightKg,
       b.result_value AS resultValue,
       COALESCE((SELECT SUM(m.weight_kg) FROM batch_material m
                 WHERE m.batch_id = b.id), 0) AS totalMaterialKg
FROM batch b
JOIN processing_type pt ON pt.id = b.processing_type_id
JOIN pic p ON p.id = b.pic_id
WHERE b.status = :status
ORDER BY COALESCE(b.finished_at, b.started_at) DESC, b.id DESC
```

Dipakai dua kali: status DIOLAH (tab Sedang Diolah) dan SELESAI (tab Riwayat Olah dan Hasil Olahan). Urutan terbaru di atas; seed tanpa finished\_at tetap terurut benar karena id menjadi pembeda (BTH-007 di atas BTH-006).

**Operasi tulis** (semua suspend, mengembalikan hasil bertipe sealed):

| Operasi | Aturan |
| --- | --- |
| createBatch(typeId, picId, materials) | @Transaction. Hitung ulang stok di dalam transaksi; bahan dengan berat lebih dari 0 yang melebihi stok mengembalikan StockExceeded(daftar jenis sampah) tanpa menulis apa pun. Kode BTH-%03d dari MAX angka kode batch + 1 (setelah BTH-008 menjadi BTH-009). Insert batch (status DIOLAH, started\_at sekarang, result\_state BELUM\_DICATAT, kolom hasil kosong) dan batch\_material hanya untuk berat lebih dari 0. Berhasil: Success(code) |
| markFinished(id) | UPDATE batch SET status SELESAI, finished\_at sekarang WHERE id dan status DIOLAH; 1 baris = Success, 0 = AlreadyProcessed |
| saveResult(id, weightKg, valueRp) | UPDATE batch SET result\_weight\_kg, result\_value, result\_recorded\_at sekarang, result\_state DICATAT WHERE id dan status SELESAI dan result\_state BELUM\_DICATAT; 1 baris = Success, 0 = AlreadyProcessed |
| publish(id) | UPDATE batch SET result\_state DIPUBLIKASIKAN, published\_at sekarang WHERE id dan result\_state DICATAT; 1 baris = Success, 0 = AlreadyProcessed |

**Perbandingan stok.** Stok adalah jumlah bilangan Double sehingga bisa berbentuk 42.49999999. Bandingkan berat bahan dan stok dengan BigDecimal yang dibulatkan ke 3 desimal (HALF\_UP); jangan membandingkan Double langsung. Util StockMath.exceeds(weight, stock) dipakai oleh tampilan (O.2) dan repository agar hasilnya sama.

### 4.3 Tampilan bersama

- **Warna baru** di colors.xml: sip\_amount\_text (perkiraan #A8642A; teks N kg bahan) dan sip\_info\_teal (perkiraan #2E7D7A; teks strip Riwayat Olah). Nilai perkiraan dari screenshot; ganti dengan nilai dari kode Figma Make bila ada.
- **Chip batch** (drawable chip dari 0.3): fungsi batchChip(status, resultState): DIOLAH menjadi **Sedang Diolah**; SELESAI + BELUM\_DICATAT menjadi **Selesai**; SELESAI + DICATAT menjadi **Dicatat**; DIPUBLIKASIKAN menjadi **Dipublikasikan**.
- **BatchAdapter** (ListAdapter, item\_batch.xml) dengan tiga mode: ACTIVE (tab Sedang Diolah), HISTORY (Riwayat Olah), RESULT (Hasil Olahan). Satu layout, bagian bawah kartu diganti sesuai mode dan status hasil (lihat 5.x).
- **item\_batch.xml** (MaterialCardView, Widget.SipOlah.Card, padding 16dp): baris atas tvCode (Label 11sp) dan tvStatus (chip); tvType (CardTitle 16sp SemiBold, jarak atas 4dp); baris PIC: ikon person 14dp dan tvPic (11sp, sip\_text\_secondary) di kiri, tvMaterial (contoh 25 kg bahan, 11sp, sip\_amount\_text) di kanan; area bawah (jarak atas 12dp) berisi salah satu dari tombol tonal lebar penuh (btnFinish), strip info (tvStrip), tombol utama lebar penuh (btnRecord dan btnPublish), atau strip hasil.
- **Strip hasil** (bg\_strip, radius 12dp, padding 12dp): dua kolom sama lebar; label Berat hasil (10sp, sip\_text\_secondary) di atas nilai 14sp Bold (contoh 22 kg); label Nilai jual di atas nilai (contoh Rp110.000).
- **Berat** memakai WeightFormat (25 kg, 7.4 kg); **uang** memakai RupiahFormat.
- **Sheet** memakai tema bottom sheet dari Pengaturan: terentang, isi bisa di-scroll, ikut naik saat keyboard muncul, ikon X menutup.

## 5. Modul 6: Olah (Pengolahan)

Tujuan modul: mengelola batch pengolahan dari bahan baku sampai hasil dipublikasikan. Satu layar (olahFragment, tab bottom nav) dengan tiga tab: **Sedang Diolah**, **Riwayat Olah**, **Hasil Olahan**, ditambah dua bottom sheet (Buat Batch dan Catat Hasil). Pada mode sekali jalan, tiap fokus langsung diimplementasikan dalam bentuk akhirnya (tanpa placeholder).

### 5.1 O.1 Tab, kartu stok, daftar batch berjalan (M)

**Referensi visual.** Screenshot 07.

**Tugas.**

1. **Data:** BatchDao, ProcessingRepository (stok, daftar batch, query bagian 4.2), model StockItem dan BatchListItem; olahTabRequest di NavigationRequestViewModel (bagian 4.1); warna baru bagian 4.3.
2. **UI:** fragment\_olah.xml, item\_stock\_card.xml, item\_stock\_cell.xml, item\_batch.xml (bagian 4.3), BatchAdapter (tiga mode), StockHeaderAdapter, OlahViewModel, OlahFragment.

**Tata letak fragment\_olah.xml.**

- **Header** (view\_page\_header): caption **Kelola proses & hasil**, judul **Pengolahan**, avatar AD (ketuk membuka Pengaturan lewat tabSelectRequest).
- **TabLayout** (tabLayout): tabMode fixed dengan tabGravity fill, tiga tab sama lebar: **Sedang Diolah**, **Riwayat Olah**, **Hasil Olahan**; **tanpa badge**. Gaya pill sama dengan tab Kumpul (indikator bg\_tab\_indicator, tabIndicatorGravity stretch; aktif Bold sip\_primary, tidak aktif Medium sip\_text\_primary, 12sp); garis pemisah 1dp di bawahnya.
- **rvOlah:** RecyclerView dengan clipToPadding false, padding atas 12dp, bawah 88dp, horizontal 16dp, jarak antar item 12dp.
- **fabCreate:** ExtendedFloatingActionButton teks **Buat Batch**, ikon add, latar sip\_primary, teks putih, kanan bawah margin 16dp. **Hanya terlihat di tab Sedang Diolah** (screenshot 08 dan 09 tidak memiliki FAB); disembunyikan dan ditampilkan dengan animasi singkat saat pindah tab.
- Keadaan kosong (include view\_empty\_state) dengan teks per tab:

| Tab | Judul | Penjelasan |
| --- | --- | --- |
| Sedang Diolah | Belum ada batch berjalan | Ketuk Buat Batch untuk memulai pengolahan. |
| Riwayat Olah | Belum ada riwayat olah | Batch yang selesai akan muncul di sini. |
| Hasil Olahan | Belum ada hasil olahan | Batch yang selesai bisa dicatat hasilnya di sini. |

**Isi tab Sedang Diolah.** Daftar = ConcatAdapter(StockHeaderAdapter, BatchAdapter mode ACTIVE). Kartu stok tetap tampil walau belum ada batch; keadaan kosong batch tampil di bawah kartu stok.

- **Kartu stok** (item\_stock\_card, Widget.SipOlah.Card, padding 16dp): label kapital **STOK TERSEDIA** (Overline) di kiri atas dan ikon recycling (20dp, sip\_text\_primary) di kanan atas; judul **Material Siap Olah** (CardTitle 16sp, jarak atas 4dp); di bawahnya grid dua kolom sel (RecyclerView dengan GridLayoutManager span 2, tanpa scroll sendiri, jarak antar sel 8dp). **Sel** (item\_stock\_cell): bg\_strip radius 12dp, padding 12dp; tvLabel nama jenis sampah (11sp) di atas tvValue stok (14sp Bold, WeightFormat, contoh 42.5 kg). Urutan sel mengikuti id jenis sampah aktif sehingga dengan seed menjadi baris 1: Botol Plastik, Kertas; baris 2: Organik, Logam. Stok yang tampil tidak pernah negatif (dibulatkan ke 0 untuk tampilan). Catatan: label pada screenshot tampak bernuansa hijau zaitun atau teal; bila kode Figma Make menunjukkan warna khusus, terapkan; bila tidak, pakai sip\_text\_secondary.
- **BatchCard mode ACTIVE:** kode (BTH-008), chip **Sedang Diolah**, jenis olahan (Kompos), baris PIC dengan ikon person (Pak Hadi) di kiri dan **25 kg bahan** (sip\_amount\_text) di kanan, lalu tombol tonal lebar penuh (tinggi 40dp) **Tandai Selesai** (btnFinish). Total bahan dari totalMaterialKg.

**Perilaku.** Tab terpilih awal SEDANG\_DIOLAH atau sesuai olahTabRequest, tersimpan di SavedStateHandle agar selamat dari rotasi. Stok dan daftar adalah Flow sehingga berubah otomatis saat batch dibuat atau diselesaikan. Tab Riwayat Olah dan Hasil Olahan diisi oleh 5.4 dan 5.5 (fokus O.4 dan O.5).

**Kriteria selesai (instalasi baru).**

- Tab Sedang Diolah: kartu stok Botol Plastik 42.5 kg, Kertas 28 kg, Organik 67.5 kg, Logam 16 kg dalam grid 2x2; satu kartu batch BTH-008, Kompos, Pak Hadi, 25 kg bahan, chip Sedang Diolah, tombol Tandai Selesai; FAB Buat Batch.
- FAB hilang di tab lain; tab terpilih bertahan setelah rotasi; tampilan header, tab, kartu stok, dan kartu batch cocok dengan screenshot 07.

### 5.2 O.2 Sheet Buat Batch (L)

**Referensi visual.** Tidak ada screenshot sheet ini; gaya mengikuti sheet Jenis Olahan (screenshot 13) dan sheet Catat Hasil (screenshot 10).

**Tugas.** BuatBatchSheetFragment (BottomSheetDialogFragment), sheet\_create\_batch.xml, item\_batch\_material.xml, BuatBatchViewModel (SavedStateHandle: jenis olahan, PIC, berat per bahan), StockMath, ProcessingRepository.createBatch. FAB **Buat Batch** membuka sheet.

**Tata letak (NestedScrollView).**

1. Judul **Buat Batch Baru** (Bold 15sp) dengan ikon X; divider.
2. Label **Jenis Olahan** dan dropdown tilType (hint Pilih jenis olahan; isi dari semua jenis olahan).
3. Label **PIC Pengolah** dan dropdown tilPic (hint Pilih PIC; isi dari semua PIC).
4. Seksi **Bahan baku** (SectionTitle), terlihat setelah jenis olahan dipilih: satu baris per bahan pada komposisi (item\_batch\_material, disusun di LinearLayout dan dikunci dengan wasteTypeId): kiri nama bahan (Bold 13sp) dan di bawahnya **Stok 67.5 kg** (11sp, sip\_text\_secondary); kanan field berat (lebar sekitar 120dp, hint 0,0, suffix kg, angka desimal, filter 3 desimal dari WeightInput).
5. Baris ringkasan: **Total bahan** di kiri dan jumlah berat (WeightFormat, Bold) di kanan, diperbarui langsung.
6. tvFormError (sip\_error, 11sp, awalnya tersembunyi) untuk pesan tingkat formulir.
7. Tombol utama **Buat Batch** (lebar penuh, 48dp).

**Aturan dan validasi.**

- Memilih jenis olahan mengosongkan berat sebelumnya dan memuat bahan beserta stok terkini. Bahan baru berbobot kosong.
- Berat kosong atau 0 berarti bahan itu tidak dipakai (tidak ada error dan tidak disimpan).
- **Langsung saat mengetik:** berat yang melebihi stok (StockMath.exceeds, perbandingan BigDecimal 3 desimal) menampilkan error di bawah field **Bahan baku melebihi stok**; teks tidak valid menampilkan **Format berat tidak valid**. Bila stok berubah saat sheet terbuka, validasi diulang.
- **Saat tombol ditekan** (berurutan):

| Kondisi | Pesan dan tempat |
| --- | --- |
| Jenis olahan belum dipilih | Jenis olahan wajib dipilih (tilType) |
| PIC belum dipilih | **PIC wajib dipilih** (tilPic) |
| Ada baris yang masih error | Tidak lanjut; error baris tetap tampil |
| Tidak ada bahan berbobot lebih dari 0 | Masukkan berat minimal satu bahan (tvFormError) |

- **Keadaan khusus:** jenis olahan tanpa komposisi aktif menampilkan tvFormError **Komposisi belum diatur, atur di Pengaturan** dan tombol dinonaktifkan; bila tidak ada PIC, teks bantu di bawah dropdown PIC **Belum ada PIC, tambahkan di Pengaturan.** (tombol tetap bisa ditekan dan menghasilkan PIC wajib dipilih); bila tidak ada jenis olahan, teks bantu **Belum ada jenis olahan, tambahkan di Pengaturan.**
- **Menyimpan:** createBatch (bagian 4.2) dengan penjaga isSaving (tombol nonaktif dan indikator kecil). Success: sheet tertutup, Snackbar **Batch BTH-009 dimulai** lewat NavigationRequestViewModel, batch baru muncul di atas daftar dan stok berkurang otomatis. StockExceeded (stok berubah di antara pengisian dan penyimpanan): sheet tetap terbuka dan baris terkait menampilkan **Bahan baku melebihi stok**. Kegagalan lain: Snackbar **Gagal membuat batch**.
- Isian, pilihan, dan error bertahan setelah rotasi.

**Tes.** JVM: StockMath (sama dengan stok, lebih sedikit, lebih banyak, 42.49999999 versus 42.5); ViewModel (urutan validasi, total bahan, error langsung, reset saat ganti jenis). Instrumented (Room in-memory): createBatch berhasil menyimpan batch dan hanya bahan berbobot lebih dari 0, stok turun sesuai berat; StockExceeded tidak menulis baris apa pun (batch maupun bahan); kode berurutan BTH-009 lalu BTH-010; dua bahan sekaligus.

**Kriteria selesai (seed).** Kompos dengan Organik 30 memberi Total bahan 30 kg; tanpa PIC muncul PIC wajib dipilih; dengan Ibu Rina batch BTH-009 berhasil dibuat di atas BTH-008 dan stok Organik menjadi 37.5 kg. Organik 100 menampilkan Bahan baku melebihi stok dan tidak bisa disimpan. Paving Plastik dengan Botol Plastik 10 mengurangi stok menjadi 32.5 kg. Jenis olahan yang ditambah di Pengaturan dan PIC baru langsung muncul di dropdown.

### 5.3 O.3 Tandai Selesai (S)

**Referensi visual.** Screenshot 07 (tombol di kartu).

**Tugas.**

1. Tombol **Tandai Selesai** pada kartu ACTIVE membuka ConfirmDialogFragment (bukan destruktif; tombol positif berwarna sip\_primary): judul **Tandai batch selesai?**, pesan **Batch BTH-008 akan dipindahkan ke Riwayat Olah.**, tombol negatif **Batal**, tombol positif **Tandai Selesai**.
2. Konfirmasi memanggil ProcessingRepository.markFinished(id). Berhasil: Snackbar **Batch BTH-008 ditandai selesai**; batch hilang dari Sedang Diolah dan muncul di Riwayat Olah dan Hasil Olahan dengan chip **Selesai** (belum dicatat). AlreadyProcessed: Snackbar **Batch sudah diproses**. Stok tidak berubah (sudah berkurang saat batch dibuat).
3. Tes instrumented: markFinished berhasil dari DIOLAH, mengisi finished\_at; ditolak dari SELESAI; tidak mengubah result\_state.

**Kriteria selesai.** Menandai BTH-008 selesai memindahkannya dari tab Sedang Diolah (keadaan kosong batch muncul di bawah kartu stok) ke tab Riwayat dan Hasil; Batal tidak mengubah apa pun.

### 5.4 O.4 Riwayat Olah (S)

**Referensi visual.** Screenshot 08. Teks strip **direvisi**: screenshot memakai satu teks yang sama untuk semua kartu, versi Android menyesuaikannya dengan status hasil.

**Tugas.** Isi tab **Riwayat Olah**: BatchAdapter mode HISTORY memakai daftar batch berstatus SELESAI (query bagian 4.2; terbaru selesai di atas).

**Isi kartu (mode HISTORY).** Kode, chip (batchChip), jenis olahan, baris PIC dan N kg bahan, lalu strip (bg\_strip, padding 12dp x 10dp, jarak atas 12dp) berisi satu baris teks 11sp berwarna sip\_info\_teal:

| Status hasil | Chip | Teks strip |
| --- | --- | --- |
| BELUM\_DICATAT | Selesai | Selesai diproses dan siap dicatat hasilnya |
| DICATAT | Dicatat | Hasil sudah dicatat, siap dipublikasikan |
| DIPUBLIKASIKAN | Dipublikasikan | Hasil sudah dipublikasikan |

Tidak ada tombol di tab ini. Daftar kosong menampilkan keadaan kosong Belum ada riwayat olah (bagian 5.1).

**Kriteria selesai (seed).** Urutan BTH-007 (Paving Plastik, Ibu Rina, 18 kg bahan, chip Selesai, strip Selesai diproses dan siap dicatat hasilnya) lalu BTH-006 (Kompos, Pak Hadi, 32 kg bahan, chip Dipublikasikan, strip Hasil sudah dipublikasikan). Tampilan cocok dengan screenshot 08 kecuali teks strip BTH-006.

### 5.5 O.5 Hasil Olahan: Catat Hasil dan Publikasikan (M)

**Referensi visual.** Screenshot 09 (daftar) dan 10 (sheet Catat Hasil).

**Tab Hasil Olahan.** BatchAdapter mode RESULT memakai daftar yang sama dengan Riwayat Olah (batch SELESAI). Kartu seperti item\_batch (kode, chip, jenis olahan, PIC, N kg bahan), tetapi bagian bawah ditentukan oleh result\_state:

| result\_state | Chip | Bagian bawah kartu |
| --- | --- | --- |
| BELUM\_DICATAT | Selesai | Tombol utama lebar penuh (tinggi 44dp) **Catat Hasil** |
| DICATAT | Dicatat | Strip hasil, lalu tombol utama lebar penuh **Publikasikan** (jarak 8dp di bawah strip) |
| DIPUBLIKASIKAN | Dipublikasikan | Strip hasil saja (tanpa tombol) |

Strip hasil (bagian 4.3): **Berat hasil** (contoh 22 kg) dan **Nilai jual** (contoh Rp110.000). Keadaan kosong: Belum ada hasil olahan (bagian 5.1).

**Bottom sheet Catat Hasil** (screenshot 10). CatatHasilSheetFragment (argumen batchId dan kode), sheet\_record\_result.xml, CatatHasilViewModel.

- Judul **Catat Hasil BTH-007** (Bold 15sp) dengan ikon X; divider.
- Label **Berat hasil (kg)** dan field tilWeight **kosong** (angka desimal, filter 3 desimal dari WeightInput).
- Label **Nilai jual** dan field tilValue **kosong** dengan placeholder **Rp** (angka bulat; RupiahTextWatcher menampilkan pemisah ribuan saat mengetik, maksimum 9 digit). Nilai jual adalah **total Rupiah hasil olahan**, bukan harga per satuan, dan **tidak diisi otomatis**.
- Tombol utama **Simpan Hasil** (lebar penuh). Latar belakang diberi scrim gelap (dan blur ringan bila didukung).

**Validasi** (pesan di bawah field; tampil saat tombol ditekan dan saat field kehilangan fokus setelah pernah diisi):

| Kondisi | Pesan |
| --- | --- |
| Berat kosong, nol, atau negatif | Berat hasil harus lebih dari 0 |
| Format berat tidak valid | Format berat tidak valid |
| Berat lebih dari 99999 | Berat maksimal 99999 kg |
| Nilai jual kosong atau nol | Nilai jual harus lebih dari 0 |

**Menyimpan.** Simpan Hasil memanggil ProcessingRepository.saveResult dengan penjaga isSaving. Success: sheet tertutup, Snackbar **Hasil BTH-007 dicatat**, kartu berubah menjadi chip Dicatat dengan strip hasil dan tombol Publikasikan. AlreadyProcessed: sheet tertutup dan Snackbar **Batch sudah diproses**.

**Publikasikan.** Tombol membuka ConfirmDialogFragment (bukan destruktif): judul **Publikasikan hasil BTH-007?**, pesan **Setelah dipublikasikan, hasil tidak dapat diubah.**, tombol negatif **Batal**, tombol positif **Publikasikan**. Konfirmasi memanggil publish(id). Success: Snackbar **Hasil BTH-007 dipublikasikan**, chip menjadi Dipublikasikan, tombol hilang; teks strip di Riwayat Olah ikut berubah. AlreadyProcessed: Snackbar **Batch sudah diproses**. Setelah dipublikasikan tidak ada aksi lagi (tidak bisa diubah).

**Tes.** JVM: validasi form Catat Hasil (semua baris tabel). Instrumented: saveResult menyimpan berat, nilai, dan result\_recorded\_at serta mengubah state menjadi DICATAT; ditolak bila batch masih DIOLAH atau sudah DICATAT; publish hanya dari DICATAT (ditolak dari BELUM\_DICATAT dan DIPUBLIKASIKAN) dan mengisi published\_at.

**Kriteria selesai.** Tab Hasil Olahan (seed): BTH-007 dengan tombol Catat Hasil dan BTH-006 dengan strip 22 kg dan Rp110.000 tanpa tombol, cocok dengan screenshot 09. Mencatat BTH-007 dengan 15 kg dan 67.500 menghasilkan chip Dicatat, strip 15 kg dan Rp67.500, dan tombol Publikasikan; mempublikasikannya mengubah chip menjadi Dipublikasikan dan tombol hilang. Sheet cocok dengan screenshot 10.

## 6. Ringkasan Teks dan Pesan Modul Olah

Daftar ini untuk pencocokan cepat; semua teks disimpan di strings.xml.

| Konteks | Teks |
| --- | --- |
| Header | Kelola proses & hasil / Pengolahan |
| Tab | Sedang Diolah, Riwayat Olah, Hasil Olahan |
| Kartu stok | STOK TERSEDIA / Material Siap Olah |
| Tombol kartu | Tandai Selesai, Catat Hasil, Publikasikan |
| FAB | Buat Batch |
| Dialog selesai | Tandai batch selesai? / Batch {kode} akan dipindahkan ke Riwayat Olah. / Batal / Tandai Selesai |
| Dialog publikasi | Publikasikan hasil {kode}? / Setelah dipublikasikan, hasil tidak dapat diubah. / Batal / Publikasikan |
| Sheet Buat Batch | Buat Batch Baru; Jenis Olahan; PIC Pengolah; Bahan baku; Total bahan; Buat Batch |
| Error Buat Batch | Jenis olahan wajib dipilih; PIC wajib dipilih; Bahan baku melebihi stok; Format berat tidak valid; Masukkan berat minimal satu bahan; Komposisi belum diatur, atur di Pengaturan |
| Sheet Catat Hasil | Catat Hasil {kode}; Berat hasil (kg); Nilai jual; Simpan Hasil |
| Error Catat Hasil | Berat hasil harus lebih dari 0; Format berat tidak valid; Berat maksimal 99999 kg; Nilai jual harus lebih dari 0 |
| Snackbar | Batch {kode} dimulai; Batch {kode} ditandai selesai; Hasil {kode} dicatat; Hasil {kode} dipublikasikan; Batch sudah diproses; Gagal membuat batch |

## 7. Pengujian dan Penutup Tahap 3

**Skenario uji (instalasi baru, atau database yang sudah dibersihkan).**

1. Buka tab Olah: kartu stok Botol Plastik 42.5, Kertas 28, Organik 67.5, Logam 16 kg; satu batch BTH-008 Kompos (Pak Hadi, 25 kg bahan); FAB tampil. Pindah ke tab lain: FAB hilang. Bila Tahap 2 sudah diuji di database yang sama, angka stok bertambah sesuai berat nota yang sudah dipilah; verifikasi dengan query stok.
2. Tandai Selesai pada BTH-008: tekan Batal (tidak berubah), lalu konfirmasi: batch pindah ke Riwayat dan Hasil dengan chip Selesai; stok tidak berubah.
3. Buat Batch: Kompos, tanpa PIC, Organik 30: muncul PIC wajib dipilih. Pilih Ibu Rina: BTH-009 dimulai, stok Organik 37.5 kg (bila awalnya 67.5).
4. Buat Batch Kompos dengan Organik melebihi stok: error Bahan baku melebihi stok dan tidak bisa disimpan; tanpa berat sama sekali: Masukkan berat minimal satu bahan.
5. Buat Batch Paving Plastik dengan Botol Plastik 10 kg: stok Botol Plastik berkurang 10 kg.
6. Riwayat Olah: urutan terbaru di atas; teks strip sesuai status (tabel 5.4).
7. Hasil Olahan: Catat Hasil BTH-007 dengan berat 0 (error), lalu 15 dan 67.500 (berhasil, chip Dicatat); Publikasikan: batal lalu konfirmasi; chip Dipublikasikan dan strip di Riwayat berubah. BTH-006 menampilkan 22 kg dan Rp110.000.
8. Pengaturan: tambah PIC dan jenis olahan baru; keduanya muncul di sheet Buat Batch tanpa membuka ulang aplikasi. Hapus satu bahan dari komposisi Kompos: baris bahan di sheet ikut berubah; batch lama tidak berubah.
9. Rotasi pada tab Olah dan pada sheet Buat Batch (isian, pilihan, dan error bertahan).
10. Kumpul: pilah nota baru yang berisi jenis sampah bahan baku; kartu stok di Olah bertambah sesuai berat.
11. Database Inspector: batch\_material hanya berisi bahan berbobot lebih dari 0; kolom started\_at, finished\_at, result\_recorded\_at, dan published\_at terisi sesuai langkah; tidak ada batch tanpa bahan.

**Tes otomatis yang harus lulus.** StockMath; validasi form Buat Batch dan Catat Hasil; ViewModel Buat Batch (urutan validasi, total, reset ganti jenis); ProcessingRepository (createBatch berhasil, StockExceeded tanpa tulis apa pun, kode BTH berurutan, markFinished, saveResult, publish beserta penolakan urutan yang salah); query stok (seed menghasilkan 42.5 / 28 / 67.5 / 16, dan turun setelah createBatch).

**Checklist kecocokan UI** (emulator 360x800dp dibanding screenshot 07, 08, 09, 10): header dan tab pill tiga sama lebar; kartu Stok Tersedia (label kapital, ikon, grid 2x2, sel hijau muda); kartu batch (kode, chip, nama, ikon person, teks N kg bahan berwarna cokelat, tombol); FAB hanya di tab Sedang Diolah; strip Riwayat berwarna teal; tombol Catat Hasil penuh lebar; strip hasil dua kolom; sheet Catat Hasil (judul, X, dua field kosong, tombol) dengan scrim; tidak ada teks terpotong pada 360dp dan 411dp. Teks strip BTH-006 di Riwayat mengikuti PRD (direvisi), bukan screenshot.

**Definisi selesai tahap 3.** Seluruh 5 fokus lulus kriteria masing-masing; skenario uji lulus; tes otomatis lulus; build debug dapat dipasang; ada satu commit lokal per fokus (O.1 sampai O.5); laporan akhir Antigravity (format di bagian 2) sudah kamu baca, termasuk bagian Keputusan otomatis.

**Tahap berikutnya.** Tahap 4: Beranda (4 fokus) dan Finalisasi (2 fokus). Beranda membaca data dari semua modul dan memakai olahTabRequest untuk membuka tab Hasil Olahan dari baris Batch siap dicatat, sehingga alur Olah harus stabil lebih dulu.
