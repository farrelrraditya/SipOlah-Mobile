# PRD Tahap 4: Beranda dan Finalisasi (PRD Terakhir)

SipOlah Mobile · Android XML + Kotlin · Dokumen modul tahap 4 (terakhir), mode **sekali jalan**, mengacu ke PRD Induk v3 dan PRD Tahap 1 sampai 3 · 3 November 2026

## 1. Cara Memakai Dokumen Ini

Tahap 4 menutup seluruh pengembangan. Isinya dua modul: **Beranda** (layar ringkasan yang membaca data semua modul) dan **Finalisasi** (penyempurnaan lintas aplikasi, pengujian menyeluruh, dan pembuatan APK). Total **6 fokus**: B.1 sampai B.4 untuk Beranda, Z.1 dan Z.2 untuk Finalisasi. Seperti Tahap 3, tahap ini dikerjakan **sekali jalan** dengan satu prompt (bagian 2); fokus menjadi urutan internal dan titik periksa (build, tes, dan satu commit lokal per fokus).

**Gerbang masuk (Tahap 1 sampai 3 harus lulus).** Periksa sebelum mengirim prompt.

1. Build debug berhasil; seluruh skenario uji Tahap 1, 2, dan 3 lulus; tes otomatis hijau.
2. Alur data nyata sudah bisa dihasilkan lewat aplikasi: antrian, pilah, bayar, batch, selesai, catat hasil, publikasi.
3. Tersedia dari tahap sebelumnya: SettingRepository (observeIsOpen), AuthRepository atau AdminUserDao (display\_name), NavigationRequestViewModel (tabSelectRequest, kumpulTabRequest, olahTabRequest, snackbarMessage), enum KumpulTab dan OlahTab, drawable bg\_status\_card dan bg\_status\_card\_closed, bg\_icon\_tint (varian hijau muda, amber, biru abu), warna sip\_badge\_bg, gaya chip filter, WeightFormat, RupiahFormat, Initials, ConfirmDialogFragment.
4. Git bersih dan setiap fokus Tahap 1 sampai 3 sudah di-commit.

**Taruh dokumen ini** di docs/PRD-Tahap-4.md. Screenshot yang dipakai: **01** dan **17** (Beranda). Untuk Finalisasi, seluruh screenshot 01 sampai 17 dipakai sebagai acuan pencocokan akhir.

**Mode sekali jalan.** Spesifikasi dibuat lengkap dengan angka, teks, dan aturan karena tidak ada pemeriksaan manual di antara fokus. Bila ada ambiguitas, Antigravity memilih opsi PRD yang paling konservatif dan mencatatnya di laporan akhir. Kamu memeriksa hasil sekali di akhir memakai skenario uji di bagian 7.

## 2. Prompt Tunggal untuk Antigravity

Kirim prompt ini **sekali**, setelah dokumen ini tersimpan di docs/PRD-Tahap-4.md.

```
PERAN DAN MODE KERJA
Kamu menyelesaikan proyek Android SipOlah Mobile (Kotlin, XML + ViewBinding, BUKAN
Compose; Single Activity + Fragment, MVVM + Repository, Room, Navigation Component,
SharedPreferences untuk sesi). Tahap 1, 2, dan 3 sudah selesai dan berjalan.
Sekarang kerjakan TAHAP 4 (PRD terakhir) SEKALI JALAN: enam fokus berurutan dalam satu
sesi, tanpa berhenti menunggu persetujuan di antara fokus.

PENGGANTI ATURAN SEBELUMNYA (khusus sesi ini)
- Aturan 'berhenti setelah tiap fokus' dan 'saya yang commit' diganti: setelah tiap
  fokus, jalankan build dan tes yang relevan; jika gagal, perbaiki sampai lulus SEBELUM
  lanjut; lalu buat satu commit lokal per fokus dengan pesan 'B.1: ...', 'B.2: ...',
  'B.3: ...', 'B.4: ...', 'Z.1: ...', 'Z.2: ...' sebagai titik periksa.
- Aturan lain tetap berlaku: UI XML + ViewBinding, semua teks Indonesia di strings.xml,
  tanpa hex atau dimensi langsung di layout, data dari Room lewat repository, tanpa
  java.time, tampilan sama dengan screenshot (abaikan bingkai telepon dan notch).

LANGKAH 0: BACA DAN PERIKSA (sebelum menulis kode)
1. Baca docs/PRD-Tahap-4.md sampai habis (dokumen utama). Baca juga docs/PRD-Induk.md
   bagian 7.3 (rumus angka Beranda), 8.3, 9, dan 10.5. Lihat docs/ui-reference/01 dan 17
   (Beranda). Untuk Z.1 dan Z.2, lihat juga seluruh screenshot 01 sampai 17.
2. Periksa 'gerbang masuk' di bagian 1 dokumen terhadap proyek sekarang. Jika ada item
   yang tidak ada atau penamaannya berbeda, sesuaikan dengan yang ada di proyek (jangan
   membuat duplikat) dan catat di laporan akhir. Jika build baseline gagal, perbaiki dulu.

LANGKAH 1 SAMPAI 6: KERJAKAN BERURUTAN
B.1 Beranda: header, kartu status operasional, filter periode (bagian 5.1)
B.2 Beranda: kartu statistik 2x2 (bagian 5.2)
B.3 Beranda: kartu Perlu Ditindaklanjuti (bagian 5.3)
B.4 Beranda: saklar simulasi luring dan banner (bagian 5.4)
Z.1 Finalisasi: penyempurnaan lintas aplikasi (bagian 6.1)
Z.2 Finalisasi: uji end-to-end, dokumentasi, dan APK (bagian 6.2)
Implementasikan perilaku AKHIR langsung; jangan membuat placeholder. Ikuti teks, angka,
ukuran, dan aturan persis seperti di dokumen.

BATASAN
- Jangan menambah fitur di luar PRD.
- Pada B.1 sampai B.4, jangan mengubah perilaku modul lain. Perubahan yang diizinkan
  hanya: DashboardDao dan DashboardRepository baru, Clock, fungsi pembantu di
  NavigationRequestViewModel, dan string atau warna baru.
- Pada Z.1, perubahan pada modul lain HANYA yang tercantum di bagian 6.1 (audit lintas
  aplikasi). Setiap perubahan harus kecil, bertujuan jelas, dan dicatat di laporan akhir
  beserta alasannya.
- Pada Z.2, jangan mengubah kode kecuali memperbaiki bug yang ditemukan saat pengujian;
  catat setiap perbaikan.
- Jangan menebak perilaku yang tidak ada di PRD; pilih opsi PRD yang paling konservatif
  dan catat di laporan sebagai 'Keputusan otomatis'.

VERIFIKASI AKHIR
Jalankan seluruh tes JVM dan instrumented, Android Lint, dan assembleDebug. Telusuri
skenario uji akhir bagian 7 terhadap kode (dan di emulator bila tersedia). Bandingkan
tampilan dengan screenshot 01 dan 17 untuk Beranda.

FORMAT LAPORAN AKHIR
A. Ringkasan per fokus (B.1 sampai Z.2): apa yang dibuat, file baru dan yang diubah, hash
   commit.
B. Hasil build, Lint, dan tes (jumlah lulus dan gagal; jelaskan yang gagal).
C. Daftar perubahan pada modul lain selama Z.1 beserta alasannya.
D. Keputusan otomatis dan penyesuaian terhadap proyek.
E. Perbedaan yang tersisa antara tampilan dan screenshot.
F. Lokasi APK, isi README.md dan docs/TEST-REPORT.md, dan hal yang tidak bisa
   diverifikasi beserta cara saya memverifikasinya.
```

## 3. Peta Fokus Tahap 4

| Kode | Fokus | Ukuran | Prasyarat | Lampiran UI |
| --- | --- | --- | --- | --- |
| B.1 | Header, kartu Status Operasional, filter periode | M | Tahap 3 | 01 |
| B.2 | Kartu statistik 2x2 | M | B.1 | 01 |
| B.3 | Kartu Perlu Ditindaklanjuti dan navigasi ke tab terkait | S | B.1 | 01, 17 |
| B.4 | Saklar simulasi luring dan banner | S | B.1 | 17 |
| Z.1 | Penyempurnaan lintas aplikasi | M | B.1 sampai B.4 | 01 sampai 17 |
| Z.2 | Uji end-to-end, dokumentasi, dan APK | M | Z.1 | 01 sampai 17 |

Setelah B.1 sampai B.4, Beranda lengkap dan semua angkanya hidup. Z.1 dan Z.2 tidak menambah fitur; keduanya memastikan seluruh aplikasi konsisten, stabil, dan siap diserahkan.

## 4. Keputusan Teknis Bersama

### 4.1 Navigasi lintas tab

Tidak ada tujuan navigasi baru: berandaFragment sudah menjadi tab bottom nav. Beranda membuka tab lain lewat NavigationRequestViewModel (activity-scoped). Tambahkan dua fungsi pembantu bila belum ada:

- openKumpul(tab: KumpulTab): mengirim kumpulTabRequest lalu tabSelectRequest dengan id item Kumpul.
- openOlah(tab: OlahTab): mengirim olahTabRequest lalu tabSelectRequest dengan id item Olah.
- openPengaturan(): mengirim tabSelectRequest dengan id item Pengaturan.

**Urutan penting:** permintaan tab dikirim lebih dulu, baru pemilihan item bottom nav. Karena memakai pembungkus Event, permintaan tetap menunggu sampai fragment tujuan mengamatinya (termasuk saat fragment tujuan baru pertama kali dibuat).

### 4.2 Lapisan data

Buat **DashboardDao**, **DashboardRepository**, dan antarmuka **Clock** (fungsi now(): Long, implementasi SystemClock disediakan oleh AppContainer; tes memakai Clock palsu dengan waktu tetap). Semua query adalah Flow sehingga Beranda otomatis berubah saat data berubah di layar lain. Rentang waktu hanya memakai batas awal (>=).

| Angka | Query |
| --- | --- |
| Sampah terkumpul (kg) | SELECT COALESCE(SUM(i.weight\_kg), 0) FROM deposit\_item i JOIN deposit d ON d.id = i.deposit\_id WHERE d.sorted\_at IS NOT NULL AND d.sorted\_at >= :start |
| Nilai sampah (Rp) | SELECT COALESCE(SUM(total\_cost), 0) FROM deposit WHERE sorted\_at IS NOT NULL AND sorted\_at >= :start |
| Hasil olahan (kg) | SELECT COALESCE(SUM(result\_weight\_kg), 0) FROM batch WHERE result\_recorded\_at IS NOT NULL AND result\_recorded\_at >= :start |
| Batch diolah | SELECT COUNT(\*) FROM batch WHERE status = 'DIOLAH' (snapshot, **tidak** mengikuti filter periode) |
| Setoran menunggu pilah | SELECT COUNT(\*) FROM deposit WHERE status = 'MENUNGGU\_PILAH' |
| Setoran menunggu bayar | SELECT COUNT(\*) FROM deposit WHERE status = 'MENUNGGU\_BAYAR' |
| Batch siap dicatat | SELECT COUNT(\*) FROM batch WHERE status = 'SELESAI' AND result\_state = 'BELUM\_DICATAT' |

Model: Period (HARI, MINGGU, BULAN), DashboardStats(collectedKg, valueRp, resultKg, activeBatches), PendingCounts(sort, pay, record) dengan properti total = sort + pay + record. Repository menyediakan observeStats(period) dan observePending() dengan menggabungkan Flow (combine).

### 4.3 Perhitungan awal periode (PeriodRange)

Fungsi startOf(period, nowMillis) memakai Calendar dengan zona waktu perangkat; semua jam, menit, detik, dan milidetik diset 0.

| Period | Awal periode |
| --- | --- |
| HARI | Pukul 00:00 hari ini |
| MINGGU | Pukul 00:00 hari **Senin** pada minggu berjalan (hari Minggu termasuk minggu yang dimulai Senin sebelumnya) |
| BULAN | Pukul 00:00 tanggal 1 pada bulan berjalan |

Kasus tepi yang harus benar: Minggu 23:59 versus Senin 00:00; tanggal 1 pukul 00:00 versus akhir bulan sebelumnya; pergantian tahun. Karena aplikasi bisa terbuka melewati tengah malam, ViewModel menghitung ulang awal periode setiap Fragment kembali aktif (onResume) dan memakai Clock.

### 4.4 Format tampilan

- Berat memakai WeightFormat: satu desimal bila perlu, titik sebagai pemisah (7.4 kg, 4 kg, 0 kg). Jumlah dari banyak nota dibulatkan ke 1 desimal agar tidak muncul 3.5000000000000004.
- Uang memakai RupiahFormat (Rp18.576, Rp0).
- Jumlah batch dan hitungan tindak lanjut berupa bilangan bulat.
- Sebelum emisi data pertama, nilai statistik menampilkan tanda hubung (-) agar tidak berkedip dari 0 ke nilai sebenarnya.

### 4.5 Teks Beranda (strings.xml)

| Konteks | Teks |
| --- | --- |
| Caption header | Selamat Datang, |
| Judul header | Admin (kata pertama display\_name; cadangan Admin) |
| Kartu status | STATUS OPERASIONAL; Buka / Tutup; Bank sampah buka / Bank sampah tutup; Siap menerima setoran warga / Setoran warga belum diterima; Atur |
| Ringkasan | Ringkasan; Hari; Minggu; Bulan |
| Label statistik | Sampah terkumpul; Nilai sampah; Hasil olahan; Batch diolah |
| Kartu tindak lanjut | Perlu Ditindaklanjuti; Setoran menunggu pilah; Setoran menunggu bayar; Batch siap dicatat |
| Simulasi luring | Simulasi mode luring; Tampilkan peringatan koneksi; Data mungkin belum terbaru |
