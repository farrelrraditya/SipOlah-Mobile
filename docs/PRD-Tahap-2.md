# PRD Tahap 2: Kumpul, Antrian Baru, dan Pilah

SipOlah Mobile · Android XML + Kotlin · Dokumen modul tahap 2, mengacu ke PRD Induk v3 dan PRD Tahap 1 · 3 November 2026

## 1. Cara Memakai Dokumen Ini

Tahap 2 membangun **alur nota** dari warga datang sampai nota lunas: daftar nota di **Kumpul**, pencatatan antrian di **Antrian Baru**, dan pengisian jenis serta berat sampah di **Pilah**. Setelah tahap ini selesai, alur Menunggu Pilah, Menunggu Bayar, dan Selesai sudah berjalan end-to-end dengan data nyata di Room. Modul yang dibahas: **Kumpul** (4 fokus), **Antrian Baru** (3 fokus), **Pilah** (3 fokus), total **10 fokus**.

**Gerbang masuk (Tahap 1 harus lulus).** Periksa semuanya sebelum mengirim prompt pertama. Bila ada yang belum, selesaikan dulu di Tahap 1.

1. Build debug berhasil; login admin / admin123 berfungsi; sesi bertahan setelah aplikasi ditutup.
2. Database Inspector menunjukkan seed lengkap: 5 warga, 4 jenis sampah, 5 nota (dengan rincian untuk 4 di antaranya), 2 jenis olahan, 2 PIC, 3 batch, penyesuaian stok.
3. Bottom nav empat item tampil hanya di Beranda, Kumpul, Olah, Pengaturan; Kumpul masih berupa placeholder.
4. Komponen dasar dari fokus 0.3 tersedia: tombol utama, tonal, destruktif, teks; kartu; field dan dropdown; chip status; strip info; tombol garis putus (bg\_dashed\_primary); header halaman (dengan varian tombol kembali); keadaan kosong; Snackbar; tema dialog dan sheet.
5. Util dari fokus 0.4 tersedia: RupiahFormat, WeightFormat, DateFormatId, WhatsappValidator, Initials, dan semua entity beserta enum.
6. Pengaturan: tarif jenis sampah dapat diubah dan tersimpan (dibutuhkan untuk Pilah).
7. Git bersih dan setiap fokus Tahap 1 sudah di-commit.

**Aturan kerja** (sama dengan Tahap 1): satu fokus per prompt, berurutan sesuai kolom Prasyarat; setelah tiap fokus build, uji di emulator, cocokkan dengan screenshot, lalu commit dengan kode fokus di pesan. Perilaku mengikuti PRD; tampilan mengikuti screenshot kecuali bagian bertanda **Direvisi**. Konvensi penamaan dan arsitektur di PRD Tahap 1 bagian 3 tetap berlaku.

**Taruh dokumen ini** di docs/PRD-Tahap-2.md. Screenshot yang dipakai tahap ini: 02, 03, 04, 05, 06 (sudah ada di docs/ui-reference/).

**Prompt pembuka Tahap 2** (kirim sekali sebelum fokus K.1, untuk menyamakan pemahaman):

```
Kita masuk Tahap 2 proyek SipOlah Mobile (XML + ViewBinding, BUKAN Compose).
Baca docs/PRD-Tahap-2.md sampai habis, lalu baca ulang docs/PRD-Induk.md bagian
1.2 (siklus status nota), 7 (database), 9 (navigasi), dan 10.1 sampai 10.3.
Lihat gambar docs/ui-reference/02, 03, 04, 05, 06.

JANGAN mengerjakan fokus apa pun dulu. Lakukan:
1. Periksa gerbang masuk di bagian 1 dokumen Tahap 2 terhadap kondisi proyek
   sekarang (build, isi database seed lewat kode/Database Inspector, util dan
   komponen yang ada). Laporkan yang sudah ada, yang kurang, dan yang berbeda
   penamaannya.
2. Jelaskan dengan kata-katamu sendiri alur Kumpul, Antrian Baru, dan Pilah,
   termasuk tiga status nota, tombol di tiap status, dan perbedaan screenshot 02,
   03, 04 dari perilaku akhir (bagian bertanda Direvisi).
3. Tuliskan urutan 10 fokus Tahap 2 dan apa yang terlihat berfungsi di emulator
   setelah tiap fokus.
4. Sebutkan pertanyaan atau ketidakjelasan (maks 8) tanpa menebak jawabannya.
Berhenti setelah melapor dan tunggu saya.
```

## 2. Peta Fokus Tahap 2

| Kode | Fokus | Ukuran | Prasyarat | Lampiran UI |
| --- | --- | --- | --- | --- |
| K.1 | Kumpul: daftar, tab, badge, kartu nota | M | Tahap 1 | 02, 05, 06 |
| K.2 | Kumpul: pagination dan keadaan kosong | S | K.1 | 02, 05, 06 |
| K.3 | Kumpul: Lihat Nota dan Tandai Lunas | M | K.1 | 05, 06 |
| K.4 | Kumpul: Batalkan Antrian (dan dialog konfirmasi bersama) | S | K.1 | 02 |
| Q.1 | Antrian Baru: form dan validasi | M | K.1 | 03 |
| Q.2 | Antrian Baru: saran warga dan pemakaian ulang | S | Q.1 | 03 |
| Q.3 | Antrian Baru: simpan, dialog Antrian Tersimpan, navigasi | M | Q.2, K.4 | 03 |
| L.1 | Pilah: layar, kartu warga, baris dinamis | M | Q.3 | 03, 04 |
| L.2 | Pilah: kalkulasi, dropdown unik, validasi | M | L.1 | 03, 04 |
| L.3 | Pilah: simpan transaksional dan transisi status | M | L.2 | 04, 05 |

**Yang terlihat berfungsi setelah tiap fokus.**

- K.1: Kumpul menampilkan data seed di empat tab dengan badge benar; FAB dan Lanjut Pilah membuka layar placeholder.
- K.2: Muat lebih banyak dan keadaan kosong bekerja.
- K.3: Lihat Nota menampilkan rincian; Tandai Lunas memindahkan nota ke Selesai.
- K.4: Batalkan Antrian menghapus nota dari Menunggu Pilah.
- Q.1: form validasi berfungsi (belum menyimpan).
- Q.2: saran warga muncul dan terisi otomatis; bentrok nomor terdeteksi.
- Q.3: antrian tersimpan, dialog dua pilihan bekerja, nota baru muncul di Kumpul.
- L.1: layar Pilah terbuka dari Lanjut Pilah dan menampilkan baris sampah (tanpa perhitungan).
- L.2: nilai dan total terhitung, validasi berat bekerja.
- L.3: Tandai Selesai Pilah memindahkan nota ke Menunggu Bayar. Alur lengkap selesai.

**Alur status (ringkasan).** Simpan Antrian membuat nota MENUNGGU\_PILAH tanpa rincian dan total Rp0. Dari sana: Lanjut Pilah lalu Tandai Selesai Pilah membuat nota MENUNGGU\_BAYAR dengan rincian dan total; atau Batalkan menghapus nota. Dari MENUNGGU\_BAYAR: Tandai Lunas membuat nota SELESAI. Tidak ada jalan mundur selain Batalkan pada MENUNGGU\_PILAH.

## 3. Keputusan Teknis Bersama Tahap 2

Bagian ini dipakai lebih dari satu fokus. Antigravity membuat bagian yang dibutuhkan pada fokus pertama yang memakainya (ditandai di tabel).

### 3.1 Navigasi

Tambahkan ke nav\_graph.xml (dikerjakan di K.1):

| Tujuan atau aksi | Keterangan |
| --- | --- |
| antrianBaruFragment | Tanpa argumen; bottom nav tersembunyi |
| pilahFragment | Argumen depositId (Long, lewat Bundle dengan kunci konstanta KEY\_DEPOSIT\_ID); bottom nav tersembunyi |
| Aksi kumpulFragment ke antrianBaruFragment | Dipicu FAB Tambah |
| Aksi kumpulFragment ke pilahFragment | Dipicu tombol Lanjut Pilah |
| Aksi antrianBaruFragment ke pilahFragment | popUpTo antrianBaruFragment inclusive true (dipakai di Q.3) |

Listener visibilitas bottom nav dari fokus 0.5 sudah menyembunyikannya pada tujuan selain empat tab, jadi tidak perlu diubah selain memastikan kedua tujuan baru ikut tersembunyi.

### 3.2 NavigationRequestViewModel (activity-scoped, dibuat di K.1)

ViewModel yang dibagikan lewat activityViewModels agar layar mana pun bisa meminta tab Kumpul tertentu dan menampilkan Snackbar setelah navigasi, tanpa bergantung pada lifecycle fragment yang sedang hilang.

- kumpulTabRequest: LiveData Event dari enum KumpulTab (MENUNGGU\_PILAH, MENUNGGU\_BAYAR, SELESAI, SEMUA). KumpulFragment mengamatinya dan memilih tab yang diminta.
- snackbarMessage: LiveData Event String. MainActivity mengamatinya dan menampilkan Snackbar (gaya Widget.SipOlah.Snackbar) dianchor ke bottom nav bila terlihat.
- Tahap 4 (Beranda) memakai mekanisme yang sama untuk membuka tab dari baris Perlu Ditindaklanjuti.

### 3.3 ConfirmDialogFragment generik (dibuat di K.4)

Dialog konfirmasi yang dapat dipakai ulang: parameter title, message, positiveLabel, negativeLabel, isDestructive; hasilnya dikirim lewat Fragment Result API dengan requestKey dari pemanggil. Dipakai oleh Batalkan Antrian (K.4), Buang perubahan (Q.1 dan L.3). Bila P.3 di Tahap 1 sudah membuat dialog konfirmasi yang bisa digeneralisasi, pakai ulang dan pindahkan ke ui/common; jangan membuat dua versi.

### 3.4 Lapisan data

DAO dan repository baru (Tahap 1 hanya membuat untuk auth dan master): **DepositDao**, **ResidentDao**, **DepositRepository**. Status disimpan sebagai nama enum; parameter status di query memakai String? agar aman.

Query daftar nota (dipakai K.1, K.2):

```
SELECT d.id AS id, d.code AS code, r.name AS residentName, d.status AS status,
       d.queued_at AS queuedAt, d.total_cost AS totalCost,
       COALESCE((SELECT SUM(i.weight_kg) FROM deposit_item i
                 WHERE i.deposit_id = d.id), 0) AS totalWeightKg
FROM deposit d JOIN resident r ON r.id = d.resident_id
WHERE (:status IS NULL OR d.status = :status)
ORDER BY d.queued_at DESC, d.id DESC
LIMIT :limit
```

Query hitungan badge: SELECT status AS status, COUNT(\*) AS total FROM deposit GROUP BY status (Flow; status yang tidak muncul dianggap 0).

Query detail nota (K.3): satu query nota + warga (id, code, residentName, whatsapp, status, queuedAt, paidAt, totalCost) dan satu query rincian (nama jenis sampah, weightKg, tariffSnapshot, lineValue, diurutkan berdasarkan id rincian).

Query warga (Q.2): saran nama dengan LIKE pada nama (maksimal 5, urut nama; karakter % dan \_ pada input di-escape) dan pencarian satu warga berdasarkan nomor ternormalisasi.

Kode nota berikutnya (Q.3): ambil MAX(CAST(SUBSTR(code, 5) AS INTEGER)) dari deposit (0 bila kosong), tambah 1, format SPL-%05d. Dengan seed berakhir di SPL-24016, nota baru pertama adalah **SPL-24017**.

Model hasil query: DepositListItem, StatusCount, DepositHeader, DepositLine. Semua operasi tulis berupa suspend fun dan yang menyentuh lebih dari satu tabel berupa @Transaction.

### 3.5 Util baru atau penegasan

| Util | Aturan |
| --- | --- |
| DateFormatId.shortDate | Format dd MMM yyyy dengan hari dua digit dan nama bulan singkat Indonesia yang ditulis eksplisit (Jan, Feb, Mar, Apr, Mei, Jun, Jul, Agu, Sep, Okt, Nov, Des): 21 Mei 2025 dan 03 Nov 2026 seperti pada screenshot. Jika implementasi di 0.4 berbeda, perbaiki di sini |
| MoneyCalculator | lineValue(weightText atau BigDecimal, tariff Long): Long memakai BigDecimal, perkalian lalu pembulatan HALF\_UP ke Rupiah (contoh 2.5 kg x 3200 = 8000; 0.333 kg x 1000 = 333). Dipakai oleh tampilan (L.2) dan penyimpanan (L.3) agar hasilnya identik |
| WeightInput | Parser teks berat: menerima titik atau koma, maksimal 3 desimal, mengembalikan BigDecimal atau null bila tidak valid; InputFilter yang menolak lebih dari 3 desimal |
| Nomor tampilan | Nomor tersimpan 62xxxxxxxxxx ditampilkan sebagai 08xxxxxxxxxx (screenshot: 081234567801) |

### 3.6 Tombol kompak

Tombol pada kartu nota lebih kecil dari tombol form (screenshot 05: tinggi sekitar 36dp, teks sekitar 12sp Bold). Tambahkan varian Widget.SipOlah.Button.Primary.Small, Widget.SipOlah.Button.Tonal.Small, dan Widget.SipOlah.Button.Destructive.Small (tinggi 36dp, teks 12sp SemiBold, padding horizontal 14dp, insetTop dan insetBottom 0, cornerRadius 12dp). Dibuat di K.1.

## 4. Modul 3: Kumpul Sampah

Tujuan modul: melihat semua nota dan menjalankan aksi sesuai status. Modul ini terdiri dari **4 fokus**: daftar (K.1), pagination dan keadaan kosong (K.2), Lihat Nota dan Tandai Lunas (K.3), Batalkan Antrian (K.4). Kumpul dikerjakan lebih dulu dari Antrian Baru dan Pilah agar daftar bisa diuji dengan data seed sebelum pembuat datanya ada.

**Isi kartu per status** (acuan untuk K.1 sampai K.4).

| Status | Chip | Strip | Tombol |
| --- | --- | --- | --- |
| MENUNGGU\_PILAH (**direvisi dari screenshot 02**) | Menunggu Pilah | Tanggal di kiri; teks Belum dipilah di kanan; tanpa kg dan Rp | **Batalkan** (destruktif kecil) + **Lanjut Pilah** (utama kecil) |
| MENUNGGU\_BAYAR (screenshot 05) | Menunggu Bayar | Tanggal; total berat; total biaya (Bold) | **Lihat Nota** (tonal kecil) + **Tandai Lunas** (utama kecil) |
| SELESAI (screenshot 06) | Selesai | Tanggal; total berat; total biaya (Bold) | **Lihat Nota** (tonal kecil) |

### K.1 Daftar, tab, badge, kartu nota (M)

**Referensi visual.** Screenshot 02, 05, 06. Bagian Menunggu Pilah direvisi (tabel di atas).

**Tugas.**

1. **Data:** buat DepositDao (observeList dan observeCounts, query bagian 3.4), DepositRepository, dan model DepositListItem dan StatusCount.
2. **NavigationRequestViewModel** (bagian 3.2) dan pengamat Snackbar di MainActivity. Tambahkan juga tabSelectRequest (Event berisi id tujuan tab) yang diamati MainActivity dengan menetapkan selectedItemId bottom nav; dipakai agar avatar AD di header membuka Pengaturan.
3. **Navigasi:** tambahkan tujuan, argumen, dan aksi di bagian 3.1; buat AntrianBaruFragment dan PilahFragment sebagai **placeholder** (judul besar dan teks saja).
4. **Tombol kecil** (bagian 3.6) dan warna baru sip\_badge\_bg (perkiraan #DCE8DF) di colors.xml.
5. **UI:** fragment\_kumpul.xml, item\_deposit.xml, view\_tab\_badge.xml, DepositAdapter, KumpulViewModel, KumpulFragment.

**Tata letak fragment\_kumpul.xml.**

- Header (include view\_page\_header): caption Kelola setoran warga, judul Kumpul Sampah, avatar AD (ketuk memanggil tabSelectRequest ke Pengaturan).
- **TabLayout** (tabLayout): tabMode scrollable, latar transparan, empat tab berurutan: Menunggu Pilah, Menunggu Bayar, Selesai, Semua. Indikator berupa pill: drawable bg\_tab\_indicator (rounded 20dp, warna sip\_primary\_container) dengan tabIndicatorGravity stretch dan tabIndicatorFullWidth true, tanpa ripple. Setiap tab memakai tampilan kustom view\_tab\_badge.xml: label (12sp; aktif Bold sip\_primary, tidak aktif Medium sip\_text\_primary) dan badge bulat kecil di kanannya (bg lingkaran sip\_badge\_bg, angka 10sp Bold; aktif sip\_primary, tidak aktif sip\_text\_secondary). Tab Semua tanpa badge. Warna label dan badge diperbarui oleh OnTabSelectedListener. Di bawah TabLayout ada garis pemisah 1dp.
- **rvDeposits:** RecyclerView dengan clipToPadding false, padding atas 12dp, padding bawah 88dp (agar tidak tertutup FAB), padding horizontal 16dp, jarak antar item 12dp.
- **fabAdd:** ExtendedFloatingActionButton teks Tambah, ikon add, latar sip\_primary, teks putih, di kanan bawah dengan margin 16dp.

**Tata letak item\_deposit.xml.** MaterialCardView (Widget.SipOlah.Card), padding 16dp.

1. Baris atas: tvCode (Label 11sp) di kiri, tvStatus (chip bg\_chip\_\*, teks 10sp SemiBold) di kanan.
2. tvResident (CardTitle 16sp SemiBold), jarak atas 4dp.
3. Strip (bg\_strip, padding 12dp x 10dp, jarak atas 10dp): tvDate (11sp, sip\_text\_secondary) di kiri; di kanan tvWeight (11sp) dan tvTotal (Bold 13sp), atau tvNotSorted (Belum dipilah, 11sp, sip\_text\_secondary) untuk Menunggu Pilah.
4. Baris tombol (jarak atas 12dp, rata kanan, jarak antar tombol 8dp): btnCancel, btnView, btnPrimary; yang tidak relevan untuk status itu disembunyikan (gone).

**Aturan tampilan.** Tanggal memakai DateFormatId.shortDate dari queued\_at. Berat memakai WeightFormat (2 kg, 6 kg, 7.4 kg). Total memakai RupiahFormat. Badge tab mengikuti hitungan per status (tab dengan nol tetap menampilkan angka 0). Tab terpilih awal MENUNGGU\_PILAH atau tab dari kumpulTabRequest, dan tersimpan di ViewModel (SavedStateHandle) agar selamat dari rotasi. Pada fokus ini batas data tetap 10 (dibuat dinamis di K.2).

**Perilaku tombol pada fokus ini.** FAB membuka antrianBaruFragment. Lanjut Pilah membuka pilahFragment dengan depositId. Lihat Nota, Tandai Lunas, dan Batalkan sementara menampilkan Snackbar Segera hadir (diisi K.3 dan K.4).

**Kriteria selesai (dengan data seed).**

- Badge: Menunggu Pilah 1, Menunggu Bayar 2, Selesai 2.
- Menunggu Pilah: SPL-24016, Umar, 21 Mei 2025, strip Belum dipilah, tombol Batalkan dan Lanjut Pilah.
- Menunggu Bayar: urutan SPL-24015 (Sari, 20 Mei 2025, 6 kg, Rp26.400) lalu SPL-24013 (Sri Wahyuni, 18 Mei 2025, 8 kg, Rp19.200), tombol Lihat Nota dan Tandai Lunas.
- Selesai: SPL-24014 (Budi, 19 Mei 2025, 12 kg, Rp12.000) lalu SPL-24012 (Darto, 16 Mei 2025, 7 kg, Rp22.400), tombol Lihat Nota.
- Semua: lima nota, urutan terbaru di atas.
- Tampilan kartu, tab, dan FAB cocok dengan screenshot 02, 05, 06 (kecuali revisi Menunggu Pilah). Tab terpilih bertahan setelah rotasi.

**Prompt Antigravity.**

```
Kerjakan HANYA fokus K.1 (Kumpul: daftar, tab, badge, kartu nota) dari
docs/PRD-Tahap-2.md. Referensi visual: docs/ui-reference/02-kumpul-menunggu-pilah.png,
05-kumpul-menunggu-bayar.png, 06-kumpul-selesai.png. Bagian Menunggu Pilah
DIREVISI: ikuti tabel isi kartu di PRD (tanpa kg dan Rp, tombol Batalkan + Lanjut Pilah).
Kerjakan: DepositDao + DepositRepository (query bagian 3.4), NavigationRequestViewModel
(termasuk tabSelectRequest) + pengamat Snackbar di MainActivity, tujuan nav baru dan
placeholder AntrianBaruFragment/PilahFragment, tombol varian Small, fragment_kumpul.xml,
item_deposit.xml, view_tab_badge.xml, DepositAdapter, KumpulViewModel, KumpulFragment.
Batas data sementara 10. Lihat Nota/Tandai Lunas/Batalkan: Snackbar Segera hadir.
Pakai komponen dan token dari Tahap 1. Verifikasi dengan data seed sesuai kriteria selesai.
```

### K.2 Pagination dan keadaan kosong (S)

**Referensi visual.** Screenshot 02, 05, 06 (daftar); tombol Muat lebih banyak tidak ada di screenshot, ikuti gaya tombol tonal.

**Tugas.**

1. **Pagination:** KumpulViewModel menyimpan limit (awal 10, di SavedStateHandle). Repository mengambil limit + 1 baris; jika jumlahnya lebih dari limit maka hasMore true dan daftar yang ditampilkan dipotong ke limit. Fungsi loadMore() menambah limit 10. **Mengganti tab mengembalikan limit ke 10.**
2. **Footer:** ConcatAdapter(DepositAdapter, LoadMoreAdapter). LoadMoreAdapter menampilkan satu item (item\_load\_more.xml) berisi tombol tonal lebar penuh dengan teks **Muat lebih banyak** hanya saat hasMore true. Posisi scroll tidak melompat setelah memuat.
3. **Keadaan kosong** (include view\_empty\_state, ikon shopping\_bag bertint hijau) dengan teks per tab:

| Tab | Judul | Penjelasan |
| --- | --- | --- |
| Menunggu Pilah | Belum ada antrian | Ketuk Tambah untuk mencatat warga yang datang. |
| Menunggu Bayar | Tidak ada nota menunggu bayar | Nota yang sudah dipilah akan muncul di sini. |
| Selesai | Belum ada nota selesai | Nota yang sudah dibayar akan muncul di sini. |
| Semua | Belum ada setoran | Ketuk Tambah untuk mencatat setoran pertama. |

Keadaan kosong tidak boleh sempat berkedip sebelum data pertama tiba (tunggu emisi pertama). 4. **Data uji:** tambahkan pembantu khusus debug (dibungkus BuildConfig.DEBUG), misalnya ketuk lama judul halaman menambah 25 nota contoh, untuk menguji pagination. Tidak ikut rilis. 5. Tes instrumented (Room in-memory): urutan terbaru di atas, filter status, LIMIT, hitungan per status.

**Kriteria selesai.** Dengan 25 nota di Semua: tampil 10, Muat lebih banyak menampilkan 20 lalu 25 dan tombol hilang; pindah tab lalu kembali mengembalikan ke 10; keadaan kosong tampil benar untuk tiap tab (uji dengan menghapus data lewat pembantu debug atau database kosong).

**Prompt Antigravity.**

```
Kerjakan HANYA fokus K.2 (Pagination dan keadaan kosong) dari docs/PRD-Tahap-2.md.
Tambahkan limit dinamis (awal 10, +10 per Muat lebih banyak, reset saat ganti tab),
ambil limit+1 untuk hasMore, ConcatAdapter dengan LoadMoreAdapter, keadaan kosong
per tab (teks di tabel PRD), pembantu data uji khusus debug (25 nota), dan tes
instrumented Room in-memory untuk urutan, filter, limit, dan hitungan. Jangan mengubah
perilaku fokus lain.
```

### K.3 Lihat Nota dan Tandai Lunas (M)

**Referensi visual.** Screenshot 05 (tombol), 06 (kartu Selesai). Kedua dialog tidak punya screenshot; gayanya mengikuti dialog PIC (screenshot 14).

**Tugas.**

1. **Data:** DepositDao tambah getHeader(id), getLines(id), dan markPaid (UPDATE deposit SET status SELESAI, paid\_at = waktu sekarang WHERE id dan status MENUNGGU\_BAYAR; mengembalikan jumlah baris yang berubah). Repository menyediakan getDetail(id) dan markPaid(id) yang mengembalikan hasil Success atau AlreadyProcessed.
2. **LihatNotaDialogFragment** (dialog\_nota\_detail.xml): judul **Nota SPL-24015** dengan ikon X; divider; baris info label-nilai: Warga, Tanggal, Status (chip); **Dilunasi** (tanggal paid\_at) hanya untuk nota SELESAI; tabel dengan judul kolom Jenis Sampah, Berat, Nilai (Overline 10sp) dan baris dari rincian (nama Bold 12sp, berat WeightFormat, nilai RupiahFormat dari tariff\_snapshot); divider; baris **Total Biaya** (Bold, nilai 16sp sip\_primary); tombol tonal **Tutup** lebar penuh. Isi dibungkus NestedScrollView dengan tinggi maksimum sekitar 80 persen layar.
3. **TandaiLunasDialogFragment** (dialog\_mark\_paid.xml): judul **Tandai Lunas** dengan ikon X; teks **Konfirmasi pembayaran nota SPL-24015 atas nama Sari.** (13sp); strip bg\_strip berisi label Total Biaya di kiri dan nilai Rupiah di kanan (Bold 18sp sip\_primary) sebagai **informasi saja, bukan field input**; dua tombol sama lebar: **Batal** (tonal) dan **Tandai Lunas** (utama).
4. **Perilaku:** Lihat Nota membuka dialog 2 dari kartu MENUNGGU\_BAYAR dan SELESAI. Tandai Lunas membuka dialog 3; konfirmasi memanggil repository.markPaid. Berhasil: dialog tertutup, Snackbar **Nota SPL-24015 ditandai lunas**; daftar ikut berubah otomatis (nota hilang dari Menunggu Bayar, muncul di Selesai, badge diperbarui). Jika hasilnya AlreadyProcessed: dialog tertutup dan Snackbar **Nota sudah diproses**. Tombol utama dinonaktifkan selama memproses (cegah ketuk ganda).
5. Hubungkan tombol Lihat Nota dan Tandai Lunas di DepositAdapter (menggantikan Segera hadir).
6. Tes: repository markPaid (berhasil dari MENUNGGU\_BAYAR; ditolak dari MENUNGGU\_PILAH dan SELESAI).

**Kriteria selesai.** Lihat Nota SPL-24015 menampilkan Sari, 20 Mei 2025, status Menunggu Bayar, baris Botol Plastik 4 kg Rp12.800 dan Logam 2 kg Rp13.600, total Rp26.400. Tandai Lunas SPL-24015 memindahkan nota ke Selesai; badge menjadi Menunggu Bayar 1 dan Selesai 3. Lihat Nota nota SELESAI menampilkan baris Dilunasi.

**Prompt Antigravity.**

```
Kerjakan HANYA fokus K.3 (Lihat Nota dan Tandai Lunas) dari docs/PRD-Tahap-2.md.
Referensi gaya dialog: docs/ui-reference/14-dialog-pic.png (dialog tengah layar).
Buat query getHeader/getLines/markPaid, DepositRepository.getDetail dan markPaid
(hanya valid dari MENUNGGU_BAYAR), LihatNotaDialogFragment + dialog_nota_detail.xml,
TandaiLunasDialogFragment + dialog_mark_paid.xml (Total Biaya read-only, bukan input),
hubungkan tombol di DepositAdapter, Snackbar lewat NavigationRequestViewModel, dan tes
repository. Teks persis seperti di PRD.
```

### K.4 Batalkan Antrian (S)

**Referensi visual.** Screenshot 02 (kartu Menunggu Pilah; tombol Batalkan **ditambahkan**, tidak ada di screenshot).

**Tugas.**

1. **ConfirmDialogFragment generik** (bagian 3.3).
2. **Data:** repository.cancelQueue(id) menjalankan DELETE FROM deposit WHERE id dan status MENUNGGU\_PILAH, mengembalikan jumlah baris terhapus; 1 berarti Success, 0 berarti AlreadyProcessed. Data warga tidak ikut terhapus.
3. **Dialog:** tombol Batalkan pada kartu membuka dialog konfirmasi dengan judul **Batalkan antrian?**, pesan **Antrian SPL-24016 atas nama Umar akan dihapus.**, tombol negatif **Kembali**, tombol positif **Batalkan Antrian** (berwarna sip\_error, destruktif).
4. **Perilaku:** konfirmasi memanggil cancelQueue; berhasil: Snackbar **Antrian dibatalkan**, nota hilang dari daftar dan badge Menunggu Pilah berkurang; AlreadyProcessed: Snackbar **Nota sudah diproses**.
5. Tes: cancelQueue berhasil untuk MENUNGGU\_PILAH, ditolak untuk status lain, dan warga tetap ada.

**Kriteria selesai.** Membatalkan SPL-24016 menghapusnya dari Kumpul (badge Menunggu Pilah menjadi 0) tanpa menghapus Umar dari tabel resident; tombol Kembali tidak mengubah apa pun.

**Prompt Antigravity.**

```
Kerjakan HANYA fokus K.4 (Batalkan Antrian) dari docs/PRD-Tahap-2.md.
Buat ConfirmDialogFragment generik di ui/common (title, message, positive/negative label,
isDestructive, hasil lewat Fragment Result API; periksa dulu apakah dialog konfirmasi dari P.3
bisa dipakai ulang), DepositRepository.cancelQueue (hapus hanya yang berstatus
MENUNGGU_PILAH, warga tidak dihapus), hubungkan tombol Batalkan di DepositAdapter dengan teks
dialog persis seperti di PRD, Snackbar hasil, dan tes.
```

## 5. Modul 4: Antrian Baru

**Direvisi dari screenshot 03.** Pada prototipe, layar Tambah Setoran menggabungkan pemilihan warga dan rincian sampah sehingga status nota tidak jelas. Sekarang dipecah: **Antrian Baru** hanya mencatat nama dan nomor WhatsApp warga lalu menyimpannya sebagai nota MENUNGGU\_PILAH; rincian sampah diisi kemudian di layar **Pilah** (modul 5). Bagian Rincian sampah, Total Biaya, dan tombol Tandai Selesai Pilah pada screenshot 03 dan 04 pindah ke Pilah.

Modul ini terdiri dari **3 fokus**: form dan validasi (Q.1), saran warga dan pemakaian ulang (Q.2), simpan, dialog, dan navigasi (Q.3). Rute: antrianBaruFragment; bottom nav tersembunyi.

### Q.1 Form dan validasi (M)

**Referensi visual.** Screenshot 03 untuk gaya header (tombol kembali, caption kecil, judul besar), label, dan field.

**Tata letak (fragment\_antrian\_baru.xml).**

1. Header varian tombol kembali (view\_page\_header): caption **Setoran baru**, judul **Tambah Setoran**.
2. NestedScrollView berisi: judul seksi **1. Data warga** (SectionTitle); label **Nama warga** dan tilName/etName (hint Nama lengkap warga, inputType textPersonName dan textCapWords, maxLength 60, imeOptions actionNext); label **Nomor WhatsApp** dan tilWhatsapp/etWhatsapp (hint 08xxxxxxxxxx, inputType phone, hanya karakter 0-9, plus, spasi, tanda hubung, dan kurung, maxLength 16, imeOptions actionDone); kartu info (bg\_strip, radius 12dp, padding 12dp) berisi ikon info 16dp dan teks 11sp **Berat dan jenis sampah diisi pada tahap pilah, setelah sampah ditimbang.**
3. Panel bawah menempel di dasar layar berisi tombol utama **Simpan Antrian** (lebar penuh, 48dp). Panel ikut naik saat keyboard muncul (tangani inset IME dan navigation bar; windowSoftInputMode adjustResize).

**Validasi lokal.**

| Kondisi | Pesan (di bawah field terkait) |
| --- | --- |
| Nama kosong atau kurang dari 2 karakter setelah dipotong spasi | Nama warga wajib diisi |
| Nomor kosong | Nomor WhatsApp wajib diisi |
| Nomor tidak lolos WhatsappValidator (aturan PRD Induk 7.4 butir 9) | Format nomor WhatsApp tidak valid |

- Pesan muncul saat field kehilangan fokus (setelah pernah diisi) dan saat tombol ditekan; fokus berpindah ke field pertama yang salah. Pesan hilang begitu pengguna mengetik lagi.
- Tombol Simpan Antrian nonaktif (pudar) selama salah satu field kosong setelah dipotong spasi.
- **Dirty:** salah satu field tidak kosong. Bila dirty, tombol kembali di header dan tombol Back sistem membuka ConfirmDialogFragment: judul **Buang perubahan?**, pesan **Data warga yang diisi belum disimpan.**, tombol negatif **Batal**, tombol positif **Buang** (destruktif); Buang menutup layar tanpa menyimpan. Bila tidak dirty, Back langsung menutup layar.
- Isian dan error bertahan setelah rotasi (SavedStateHandle).
- Pada fokus ini, menekan Simpan Antrian dengan data valid hanya menampilkan Snackbar sementara **Data valid** (penyimpanan dikerjakan di Q.3).

**Tes.** Tes JVM untuk AntrianFormValidator (kasus kosong, satu huruf, spasi saja, nomor 08, +62, 62, dengan spasi atau tanda hubung, terlalu pendek, berisi huruf).

**Kriteria selesai.** Tampilan header, label, dan field cocok dengan gaya screenshot 03; semua pesan validasi tampil sesuai tabel; panel tombol tidak tertutup keyboard; dialog Buang perubahan? bekerja; rotasi tidak menghapus isian.

**Prompt Antigravity.**

```
Kerjakan HANYA fokus Q.1 (Antrian Baru: form dan validasi) dari docs/PRD-Tahap-2.md.
Referensi visual: docs/ui-reference/03-tambah-setoran-kosong.png (gaya header, label,
field; layar ini DIREVISI: hanya nama + nomor WhatsApp, tanpa rincian sampah). Ganti
placeholder AntrianBaruFragment dengan fragment_antrian_baru.xml, AntrianBaruViewModel,
AntrianFormValidator, panel tombol bawah yang mengikuti keyboard, dialog Buang
perubahan? memakai ConfirmDialogFragment dari K.4, dan tes JVM validator. Simpan Antrian
sementara hanya menampilkan Snackbar Data valid. Teks persis seperti di PRD.
```

### Q.2 Saran warga dan pemakaian ulang (S)

**Referensi visual.** Tidak ada screenshot; saran memakai gaya dropdown dari field di 0.3.

**Tugas.**

1. **Data:** ResidentDao.searchByName(query, limit 5) dan findByWhatsapp(normalized); ResidentRepository. Pencarian nama memakai LIKE (karakter % dan \_ pada input di-escape) dan tidak membedakan huruf besar kecil.
2. **Saran nama:** etName diubah menjadi AutoCompleteTextView (threshold 1) dengan adapter kustom item\_resident\_suggestion.xml (nama Bold 13sp, nomor tampilan 08xxxxxxxxxx 11sp). Data disaring oleh database (debounce sekitar 150 ms), jadi filter bawaan adapter tidak boleh menyaring lagi. Memilih saran mengisi nama dan nomor sekaligus, menyimpan selectedResidentId, dan menampilkan teks bantu **Warga terdaftar** di tilName. Mengubah teks nama atau nomor secara manual sesudahnya menghapus pilihan dan teks bantu itu.
3. **Pemeriksaan nomor:** saat nomor lolos validasi format dan nama sudah terisi (debounce sekitar 300 ms atau saat field kehilangan fokus), cari warga berdasarkan nomor ternormalisasi:
   - tidak ada: tidak menampilkan apa pun;
   - ada dengan nama sama (dipotong spasi, tanpa membedakan huruf besar kecil): teks bantu **Warga terdaftar** (warga akan dipakai ulang);
   - ada dengan nama berbeda: error di tilWhatsapp **Nomor sudah terdaftar atas nama {nama}** dan tampilkan tombol teks **Gunakan data ini** (btnUseExisting) di bawah field; mengetuknya mengisi nama dengan nama terdaftar dan menghapus error. Pemeriksaan diulang bila nama berubah.
4. **Tombol simpan:** nonaktif selama error bentrok nomor aktif.
5. **Tes:** ViewModel dengan repository palsu untuk matriks kasus di atas (tidak ada, nama sama, nama berbeda, nama diubah setelahnya, memilih saran).

**Kriteria selesai.** Mengetik um menampilkan Umar (081234567801); memilihnya mengisi nama dan nomor. Mengisi nomor 081234567801 dengan nama Budi menampilkan error atas nama Umar beserta Gunakan data ini; tombol itu mengubah nama menjadi Umar dan error hilang. Nomor baru tanpa pasangan tidak menampilkan pesan.

**Prompt Antigravity.**

```
Kerjakan HANYA fokus Q.2 (Antrian Baru: saran warga dan pemakaian ulang) dari
docs/PRD-Tahap-2.md. Tambahkan ResidentDao/ResidentRepository, AutoCompleteTextView
saran nama (data dari DB, debounce, filter adapter tidak menyaring ulang), pemeriksaan
nomor dengan tiga hasil (tidak ada / nama sama / nama berbeda), tombol Gunakan data ini,
nonaktifkan Simpan Antrian saat bentrok, dan tes ViewModel. Jangan menyimpan data apa pun
(itu Q.3). Teks persis seperti di PRD.
```

### Q.3 Simpan, dialog Antrian Tersimpan, navigasi (M)

**Referensi visual.** Tidak ada screenshot untuk dialog; gaya mengikuti dialog tengah layar (screenshot 14, 15).

**Tugas.**

1. **Simpan (data):** DepositRepository.createQueue(name, whatsappRaw) dalam satu @Transaction: normalisasi nomor; cari warga berdasarkan nomor; bila ada dan nama sama, pakai ulang; bila ada dan nama berbeda, kembalikan Conflict(namaTerdaftar) tanpa menulis apa pun; bila tidak ada, insert resident (nama dipotong dan spasi ganda dirapikan, whatsapp ternormalisasi, created\_at sekarang); buat kode nota (bagian 3.4, SPL-24017 untuk yang pertama); insert deposit dengan status MENUNGGU\_PILAH, queued\_at sekarang, total\_cost 0, sorted\_at dan paid\_at kosong. Kembalikan Success(depositId, code, residentName). Format tidak valid mengembalikan InvalidInput.
2. **ViewModel:** submit() dengan penjaga isSaving (tombol dinonaktifkan dan tampil indikator kecil selama menyimpan, mencegah ketuk ganda). Conflict memunculkan error yang sama dengan Q.2. Setelah sukses, formulir ditandai tersimpan agar Back tidak lagi menanyakan Buang perubahan?.
3. **QueueSavedDialogFragment** (dialog\_queue\_saved.xml), tidak bisa ditutup dengan ketuk di luar maupun Back: ikon centang hijau (56dp, lingkaran sip\_primary\_container), judul **Antrian Tersimpan**, pesan **{Nama} masuk antrian dengan nota {kode}. Lanjut memilah sekarang?**, dua tombol sama lebar: **Kembali ke Kumpul** (tonal) dan **Lanjut Pilah** (utama). Pilihan dikirim ke AntrianBaruFragment lewat Fragment Result API.
4. **Navigasi:**
   - **Kembali ke Kumpul:** popBackStack ke kumpulFragment; minta tab MENUNGGU\_PILAH lewat NavigationRequestViewModel; Snackbar **Antrian {kode} tersimpan**.
   - **Lanjut Pilah:** navigate ke pilahFragment dengan depositId dan popUpTo antrianBaruFragment inclusive, sehingga Back dari Pilah kembali ke Kumpul, bukan ke Antrian Baru. Pada fokus ini Pilah masih placeholder.
5. **Tes instrumented (Room in-memory):** warga baru; warga lama dengan nama sama dipakai ulang (jumlah baris resident tidak bertambah); bentrok nomor dengan nama berbeda; kode berurutan SPL-24017 lalu SPL-24018; nota baru berstatus MENUNGGU\_PILAH dengan total 0.

**Kriteria selesai.**

- Menyimpan Siti Aminah dengan 081234567890 membuat SPL-24017; dialog muncul dengan teks yang benar.
- Kembali ke Kumpul membuka tab Menunggu Pilah dengan badge 2, SPL-24017 di atas SPL-24016, dan Snackbar muncul.
- Lanjut Pilah membuka layar Pilah (placeholder) untuk SPL-24017; Back kembali ke Kumpul.
- Menyimpan Umar dengan 081234567801 tidak menambah baris di tabel resident; nomor itu dengan nama Budi ditolak.

**Prompt Antigravity.**

```
Kerjakan HANYA fokus Q.3 (Antrian Baru: simpan, dialog, navigasi) dari docs/PRD-Tahap-2.md.
Buat DepositRepository.createQueue (satu transaksi: pakai ulang warga bila nomor dan nama
sama, Conflict bila nomor milik nama lain, kode SPL berurutan, status MENUNGGU_PILAH,
total 0), penjaga ketuk ganda, QueueSavedDialogFragment (tidak bisa ditutup di luar pilihan;
dua tombol: Kembali ke Kumpul dan Lanjut Pilah), navigasi sesuai PRD (popBackStack ke
Kumpul + tab Menunggu Pilah + Snackbar; atau ke Pilah dengan popUpTo AntrianBaru
inclusive), dan tes instrumented Room in-memory. Teks dialog persis seperti di PRD.
```

## 6. Modul 5: Pilah

**Direvisi dari screenshot 03 dan 04.** Bagian Rincian sampah, Total Biaya, dan tombol Tandai Selesai Pilah di layar Tambah Setoran kini menjadi layar tersendiri yang dibuka untuk **satu nota yang sudah ada** (status MENUNGGU\_PILAH). Perbedaan dari screenshot: warga sudah ditetapkan di tahap antrian, jadi kartu warga **tidak punya tautan Ganti**, dan tombol simpan memindahkan nota ke Menunggu Bayar.

Modul ini terdiri dari **3 fokus**: layar dan baris dinamis (L.1), kalkulasi dan validasi (L.2), simpan transaksional (L.3). Rute pilahFragment dengan argumen depositId; bottom nav tersembunyi. Pintu masuk: tombol **Lanjut Pilah** di kartu Menunggu Pilah (K.1) dan di dialog Antrian Tersimpan (Q.3).

### L.1 Layar, kartu warga, baris dinamis (M)

**Referensi visual.** Screenshot 03 (kondisi awal) dan 04 (dua baris).

**Tugas dan tata letak (fragment\_pilah.xml, PilahViewModel, item\_pilah\_row.xml, view\_total\_biaya.xml, view\_resident\_card.xml).**

1. **Pemuatan:** baca depositId dari argumen, muat header nota. Bila nota tidak ditemukan atau statusnya bukan MENUNGGU\_PILAH, tampilkan Snackbar **Nota sudah diproses** dan kembali (popBackStack).
2. **Header** varian tombol kembali: caption berisi kode nota (contoh **SPL-24016**), judul **Pilah Sampah**.
3. **Kartu warga** (view\_resident\_card): avatar 46dp (radius 14dp, sip\_primary, inisial dari Initials.of, contoh UM), nama (Bold 14sp), nomor tampilan 08xxxxxxxxxx (11sp, sip\_text\_secondary). Tanpa tautan Ganti.
4. **Baris judul seksi:** **Rincian sampah** (SectionTitle) di kiri dan **N baris** (11sp, sip\_text\_secondary) di kanan (contoh 1 baris, 2 baris).
5. **Baris sampah** (item\_pilah\_row, MaterialCardView): di atas label **Jenis sampah** dan badge nomor baris di kanan (kotak 22dp rounded, sip\_primary\_container, angka 10sp Bold); dropdown jenis sampah (teks Bold); dua kolom sama lebar dengan jarak 12dp: kiri label **Berat (kg)** dan field angka desimal (hint 0,0), kanan label **Nilai** dan field read-only (teks Rp0, latar sip\_readonly\_bg, tidak bisa difokus); di kanan bawah kartu tautan merah **Hapus baris** (Button.Text, sip\_error, 11sp), hanya terlihat bila baris lebih dari satu.
6. Tombol garis putus **+ Tambah Baris** (bg\_dashed\_primary dari 0.3).
7. **Kartu Total Biaya** (view\_total\_biaya): label **Total Biaya**, baris kecil **N jenis sampah**, nilai Rupiah di kanan (pada fokus ini Rp0).
8. Panel bawah menempel dengan tombol utama **Tandai Selesai Pilah** (lebar penuh), pada fokus ini nonaktif.

**Perilaku pada fokus ini.**

- Layar dibuka dengan satu baris yang jenis sampahnya adalah jenis aktif pertama (screenshot 03: Botol Plastik).
- Dropdown menampilkan semua jenis sampah aktif dari database (aturan keunikan di L.2).
- Tambah Baris menambahkan baris baru di bawah; Hapus baris menghapus baris itu; nomor badge dan teks N baris dan N jenis sampah diperbarui; baris terakhir tidak bisa dihapus.
- Field berat menerima ketikan (filter 3 desimal dari WeightInput di 3.5) tetapi Nilai dan Total masih Rp0 (dihitung di L.2).
- **Cara render yang disarankan:** baris disusun di LinearLayout (containerRows) dan dibuat dari item\_pilah\_row, bukan RecyclerView. Jumlah baris kecil (paling banyak sebanyak jenis sampah aktif) dan ini menghindari masalah fokus dan teks EditText yang didaur ulang. Render ulang hanya saat struktur berubah (tambah, hapus, ganti jenis) dan diidentifikasi dengan rowId yang stabil; ketikan berat hanya dikirim ke ViewModel tanpa membangun ulang view agar fokus tidak hilang. Keadaan baris (rowId, wasteTypeId, teks berat) disimpan di ViewModel dengan SavedStateHandle agar selamat dari rotasi.
- **Dirty:** ada teks berat yang tidak kosong, atau jumlah baris lebih dari satu. Bila dirty, tombol kembali di header dan Back sistem membuka ConfirmDialogFragment: judul **Buang perubahan?**, pesan **Rincian sampah yang diisi belum disimpan.**, tombol negatif **Batal**, tombol positif **Buang** (destruktif).

**Kriteria selesai.** Dari Lanjut Pilah pada SPL-24016: caption SPL-24016, kartu warga Umar 081234567801 dengan inisial UM, satu baris Botol Plastik, 1 baris, kartu Total Biaya Rp0 dan 1 jenis sampah, tombol simpan pudar (cocok dengan screenshot 03 tanpa bagian warga yang dipilih lewat pencarian). Menambah baris menampilkan 2 baris, badge 2, dan tautan Hapus baris di kedua kartu (cocok dengan screenshot 04). Rotasi mempertahankan baris dan isian.

**Prompt Antigravity.**

```
Kerjakan HANYA fokus L.1 (Pilah: layar, kartu warga, baris dinamis) dari docs/PRD-Tahap-2.md.
Referensi visual: docs/ui-reference/03-tambah-setoran-kosong.png dan
04-tambah-setoran-terisi.png. DIREVISI: layar ini membuka satu nota MENUNGGU_PILAH lewat
argumen depositId; kartu warga TANPA tautan Ganti; header: caption = kode nota, judul
Pilah Sampah. Ganti placeholder PilahFragment dengan fragment_pilah.xml,
item_pilah_row.xml, view_total_biaya.xml, view_resident_card.xml, PilahViewModel.
Render baris di LinearLayout (bukan RecyclerView), render ulang hanya saat struktur berubah,
ketikan berat tidak memicu render ulang. Nilai/Total belum dihitung (Rp0), tombol simpan
nonaktif (itu L.2 dan L.3). Dialog Buang perubahan? memakai ConfirmDialogFragment.
Nota yang bukan MENUNGGU_PILAH: Snackbar Nota sudah diproses lalu kembali.
```

### L.2 Kalkulasi, dropdown unik, validasi (M)

**Referensi visual.** Screenshot 04 (nilai dan total dengan dua baris).

**Aturan.**

- **Nilai baris** = MoneyCalculator.lineValue(berat, tarif jenis sampah saat ini), dihitung langsung saat mengetik dan ditampilkan dengan RupiahFormat di field Nilai; berat kosong atau tidak valid menampilkan Rp0. Tarif dibaca dari database lewat Flow sehingga ikut berubah bila tarif diedit.
- **Total Biaya** = jumlah nilai semua baris yang valid; teks kecil **N jenis sampah** menghitung jumlah baris (screenshot 04: 2 jenis sampah).
- **Dropdown unik:** satu jenis sampah hanya boleh dipakai satu baris. Pilihan di dropdown suatu baris adalah semua jenis aktif yang tidak dipakai baris lain ditambah pilihannya sendiri. Baris baru otomatis memakai jenis aktif pertama yang belum terpakai (urut id).
- **Tambah Baris** nonaktif (pudar, tidak merespons) bila semua jenis aktif sudah terpakai.
- **Validasi berat** (pesan di bawah field berat; muncul saat field kehilangan fokus dan setelah pernah diisi):

| Kondisi | Pesan |
| --- | --- |
| Kosong, nol, atau negatif | Berat harus lebih dari 0 |
| Format tidak valid (contoh titik saja, dua titik) | Format berat tidak valid |
| Lebih dari 99999 | Berat maksimal 99999 kg |

- **Tombol Tandai Selesai Pilah aktif** hanya jika ada minimal satu baris dan semua baris berat valid (lebih dari 0 dan paling banyak 99999, maksimal 3 desimal).
- Contoh dari seed: baris 1 Botol Plastik berat 1 menghasilkan Rp3.200; baris 2 Logam berat 1 menghasilkan Rp6.800; total Rp10.000 (sama dengan screenshot 04).

**Tes JVM.** MoneyCalculator (1 x 3200 = 3200; 1 x 6800 = 6800; 2.5 x 3200 = 8000; 0.333 x 1000 = 333; 0.5 x 1 = pembulatan HALF\_UP); WeightInput (titik, koma, 3 desimal, teks tidak valid); logika ViewModel (keunikan jenis, nonaktif Tambah Baris, total, aktifnya tombol).

**Kriteria selesai.** Mengetik 1 pada Botol Plastik dan 1 pada Logam menampilkan Rp3.200, Rp6.800, dan Total Rp10.000 serta tombol simpan aktif. Jenis yang sudah dipilih baris lain tidak muncul di dropdown baris lain. Dengan 4 jenis aktif dan 4 baris, Tambah Baris pudar. Berat 0 menampilkan Berat harus lebih dari 0 dan tombol nonaktif. Mengubah tarif di Pengaturan lalu kembali memperbarui nilai.

**Prompt Antigravity.**

```
Kerjakan HANYA fokus L.2 (Pilah: kalkulasi, dropdown unik, validasi) dari docs/PRD-Tahap-2.md.
Referensi visual: docs/ui-reference/04-tambah-setoran-terisi.png. Implementasikan
MoneyCalculator (BigDecimal, HALF_UP) dan WeightInput bila belum ada, Nilai per baris dan
Total Biaya yang diperbarui langsung (tarif dari Flow database), dropdown unik per baris,
Tambah Baris nonaktif saat semua jenis terpakai, validasi berat dengan tiga pesan di PRD, dan
kondisi aktif tombol Tandai Selesai Pilah. Belum menyimpan ke database (L.3). Tambahkan
tes JVM sesuai PRD.
```

### L.3 Simpan transaksional dan transisi status (M)

**Referensi visual.** Screenshot 04 (tombol dan total), 05 (hasil di tab Menunggu Bayar).

**Tugas.**

1. **Data:** DepositRepository.finishSorting(depositId, lines) dalam satu @Transaction: muat nota (tidak ada berarti NotFound; status bukan MENUNGGU\_PILAH berarti AlreadyProcessed); validasi baris (tidak kosong, jenis sampah unik, berat valid); untuk tiap baris baca tarif jenis sampah **saat ini**, hitung line\_value dengan MoneyCalculator, insert deposit\_item dengan weight\_kg, tariff\_snapshot, dan line\_value; total\_cost = jumlah line\_value; UPDATE deposit SET status MENUNGGU\_BAYAR, sorted\_at = sekarang, total\_cost = total WHERE id dan status MENUNGGU\_PILAH; bila jumlah baris yang berubah bukan 1, batalkan transaksi dan kembalikan AlreadyProcessed. Berhasil: Success(code, total). Satu transaksi menjamin rincian dan status tidak pernah setengah tersimpan.
2. **ViewModel:** submit() dengan penjaga isSaving (tombol nonaktif dan indikator kecil selama menyimpan). Setelah sukses, layar ditandai tersimpan sehingga Back tidak menanyakan Buang perubahan?.
3. **Navigasi setelah sukses:** popBackStack ke kumpulFragment, minta tab MENUNGGU\_BAYAR lewat NavigationRequestViewModel, Snackbar **Pilah selesai. Nota siap dibayar.** Untuk NotFound atau AlreadyProcessed: Snackbar **Nota sudah diproses** dan kembali ke Kumpul.
4. **Tes instrumented (Room in-memory):** finishSorting pada nota seed SPL-24016 dengan Botol Plastik 1 kg dan Logam 1 kg menghasilkan total 10000 (3200 + 6800), dua baris deposit\_item dengan tariff\_snapshot, status MENUNGGU\_BAYAR, sorted\_at terisi; pemanggilan kedua mengembalikan AlreadyProcessed tanpa menggandakan rincian; mengubah tarif setelahnya tidak mengubah line\_value yang tersimpan; nota SELESAI atau MENUNGGU\_BAYAR ditolak.

**Kriteria selesai (alur lengkap Tahap 2).**

- Dari SPL-24016, isi Botol Plastik 1 kg dan Logam 1 kg (Total Rp10.000 seperti screenshot 04), tekan Tandai Selesai Pilah.
- Kumpul terbuka di tab Menunggu Bayar dengan Snackbar; SPL-24016 berada di paling atas (tanggal 21 Mei 2025) dengan total berat 2 kg dan Rp10.000; badge Menunggu Pilah 0 dan Menunggu Bayar 3.
- Lihat Nota SPL-24016 menampilkan kedua baris dengan nilai Rp3.200 dan Rp6.800. Setelah tarif Botol Plastik diubah di Pengaturan, Lihat Nota SPL-24016 tetap menampilkan Rp3.200.
- Tandai Lunas SPL-24016 memindahkannya ke Selesai.

**Prompt Antigravity.**

```
Kerjakan HANYA fokus L.3 (Pilah: simpan transaksional dan transisi status) dari
docs/PRD-Tahap-2.md. Buat DepositRepository.finishSorting dalam satu @Transaction (cek
status MENUNGGU_PILAH, tarif saat ini sebagai tariff_snapshot, line_value pakai
MoneyCalculator, total_cost, status MENUNGGU_BAYAR, sorted_at; AlreadyProcessed bila update
tidak mengenai tepat satu baris), penjaga ketuk ganda, navigasi sukses (popBackStack ke
Kumpul + tab Menunggu Bayar + Snackbar Pilah selesai. Nota siap dibayar.), penanganan
NotFound/AlreadyProcessed, dan tes instrumented Room in-memory sesuai PRD.
```

## 7. Pengujian dan Penutup Tahap 2

**Skenario uji tahap 2 (di emulator, instalasi baru).**

1. Kumpul: badge 1 / 2 / 2; isi tiap tab sesuai data seed (K.1); urutan terbaru di atas.
2. Antrian Baru: ketuk Tambah; coba nama kosong, nomor kosong, nomor tidak valid; coba nomor 081234567801 dengan nama Budi (error atas nama Umar, tombol Gunakan data ini).
3. Simpan Siti Aminah 081234567890: dialog Antrian Tersimpan muncul; pilih Kembali ke Kumpul: tab Menunggu Pilah dengan badge 2 dan SPL-24017 di atas.
4. Tambah lagi Umar 081234567801: tidak menambah baris di tabel resident; pilih Lanjut Pilah: layar Pilah terbuka; Back kembali ke Kumpul (bukan ke Antrian Baru).
5. Pilah SPL-24017: isi Botol Plastik 2 kg dan Kertas 1.5 kg; periksa nilai Rp6.400 dan Rp3.600, total Rp10.000; coba berat 0 dan jenis ganda; Tandai Selesai Pilah.
6. Menunggu Bayar: SPL-24017 muncul di atas; Lihat Nota menampilkan rincian; Tandai Lunas memindahkannya ke Selesai.
7. Batalkan Antrian pada SPL-24016: dialog konfirmasi; Kembali tidak mengubah apa pun; Batalkan Antrian menghapus nota dan warga Umar tetap ada.
8. Pagination: dengan pembantu debug 25 nota, tab Semua menampilkan 10, 20, lalu semua; keadaan kosong tiap tab.
9. Rotasi pada Kumpul, Antrian Baru, dan Pilah: tab, isian, dan baris tidak hilang.
10. Database Inspector: deposit\_item memiliki tariff\_snapshot dan line\_value; stok material siap olah bertambah sesuai berat nota yang sudah dipilah (periksa lewat query stok PRD Induk 7.3; dipakai di Tahap 3).

**Tes otomatis yang harus lulus.** AntrianFormValidator, MoneyCalculator, WeightInput, ViewModel Antrian Baru (matriks saran dan bentrok), ViewModel Pilah (keunikan, total, tombol), DepositDao (urutan, filter, limit, hitungan), DepositRepository (createQueue, cancelQueue, markPaid, finishSorting, kode berurutan).

**Checklist kecocokan UI** (emulator 360x800dp dibanding screenshot 02, 03, 04, 05, 06): urutan elemen kartu nota; warna dan teks chip; tombol kecil di kartu (tinggi, radius, warna); tab pill dan badge; FAB Tambah; header dengan tombol kembali; baris sampah (label, badge, dropdown, dua kolom, Hapus baris merah); tombol garis putus; kartu Total Biaya; tombol Tandai Selesai Pilah pudar dan aktif; format tanggal (21 Mei 2025, 03 Nov 2026), berat, dan Rupiah; tidak ada teks terpotong pada 360dp dan 411dp. Bagian bertanda Direvisi (kartu Menunggu Pilah, Antrian Baru, kartu warga tanpa Ganti) mengikuti PRD, bukan screenshot.

**Definisi selesai tahap 2.** Seluruh 10 fokus lulus kriteria masing-masing; skenario uji di atas lulus; tes otomatis lulus; build debug dapat dipasang; satu commit per fokus.

**Tahap berikutnya.** Tahap 3: modul Olah (5 fokus: tab dan kartu stok, sheet Buat Batch, Tandai Selesai, Riwayat Olah, Catat Hasil dan Publikasikan). Tahap 3 memakai stok yang dihitung dari nota yang sudah dipilah, sehingga alur nota dari tahap ini harus stabil lebih dulu.
