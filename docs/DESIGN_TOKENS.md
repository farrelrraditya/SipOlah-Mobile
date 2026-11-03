# Design Tokens SipOlah Mobile

Dokumen ini merupakan salinan dan rujukan resmi dari token desain SipOlah Mobile sesuai PRD Tahap 1 Fokus 0.2.

---

## 1. Warna (`colors.xml`)

| Token | Hex | Keterangan & Penggunaan |
|---|---|---|
| `sip_bg_top` | `#F4FAF6` | Titik awal (atas) gradient latar belakang layar |
| `sip_bg_bottom` | `#5F9C78` | Titik akhir (bawah) gradient latar belakang layar |
| `sip_primary` | `#1F6B3F` | Warna utama tombol, avatar, status bar, ikon aktif |
| `sip_primary_light` | `#2A7F4D` | Aksen terang gradient kartu Status Operasional |
| `sip_primary_container` | `#E3F1E8` | Latar pill nav aktif, tab aktif, chip tonal |
| `sip_text_primary` | `#14301F` | Warna teks judul, nilai statistik, teks utama |
| `sip_text_secondary` | `#5B6B61` | Caption, label kecil, subtitle |
| `sip_surface` | `#FFFFFF` | Latar putih untuk kartu, dialog, dan sheet |
| `sip_strip_bg` | `#EEF5F0` | Latar strip informasi di dalam kartu |
| `sip_closed_card` | `#4A5A50` | Latar kartu status saat operasional Tutup |
| `sip_input_bg` | `#FAFDFB` | Latar input form |
| `sip_input_border` | `#CFE0D5` | Border/stroke outline input form |
| `sip_readonly_bg` | `#EAEFEB` | Latar field form read-only |
| `sip_error` | `#D94B4B` | Teks error dan tombol destruktif (Keluar) |
| `sip_error_container` | `#FDF1F1` | Latar container peringatan/error |
| `sip_error_border` | `#F0C4C4` | Border tombol destruktif |
| `sip_warning` | `#E8A317` | Warna aksen amber |
| `sip_warning_container` | `#FBEFC9` | Latar chip Menunggu Bayar |
| `sip_warning_text` | `#7A5200` | Teks chip Menunggu Bayar |
| `sip_published_bg` | `#E4F0C8` | Latar chip status Dipublikasikan |
| `sip_published_text` | `#3E5A12` | Teks chip status Dipublikasikan |
| `sip_info_tint` | `#E1EAF3` | Tint ikon Batch Diolah |
| `sip_scrim` | `#66000000` | Scrim gelap di belakang sheet & dialog |

---

## 2. Dimensi & Jarak (`dimens.xml`)

| Token | Nilai | Penggunaan |
|---|---|---|
| `sip_space_4` / `8` / `12` / `16` / `20` / `24` / `28` / `32` | 4dp s/d 32dp | Jarak antar elemen layout |
| `sip_screen_padding` | 16dp | Padding horizontal tepi layar |
| `sip_card_padding` | 16dp | Padding internal kartu |
| `sip_radius_card` | 16dp | Sudut rounded MaterialCard |
| `sip_radius_field` | 12dp | Sudut rounded outline field form |
| `sip_radius_button` | 12dp | Sudut rounded tombol utama |
| `sip_radius_strip` | 12dp | Sudut rounded strip data |
| `sip_radius_dialog` | 24dp | Sudut rounded dialog popup |
| `sip_radius_sheet` | 28dp | Sudut rounded atas BottomSheet |
| `sip_field_height` | 48dp | Tinggi standar form input |
| `sip_button_height` | 48dp | Tinggi standar tombol |
| `sip_bottom_nav_height` | 64dp | Tinggi bottom navigation bar |
| `sip_avatar_size` | 40dp | Ukuran avatar di header |
| `sip_avatar_size_large` | 64dp | Ukuran avatar di profil akun |
| `sip_avatar_size_medium` | 46dp | Ukuran avatar di kartu warga |

---

## 3. Tipografi (`TextAppearance.SipOlah.*`)
Font Family: **Inter** (`inter_regular.ttf`, `inter_medium.ttf`, `inter_semibold.ttf`, `inter_bold.ttf`).

| Style | Ukuran / Bobot | Keterangan |
|---|---|---|
| `TextAppearance.SipOlah.Caption` | 12sp Regular | Caption di atas judul halaman |
| `TextAppearance.SipOlah.PageTitle` | 24sp Bold | Judul halaman utama |
| `TextAppearance.SipOlah.SectionTitle` | 16sp Regular | Judul subseksi |
| `TextAppearance.SipOlah.Overline` | 10sp Bold (Caps) | Overline seksi (letterSpacing 0.1) |
| `TextAppearance.SipOlah.CardTitle` | 16sp Bold | Nama warga / judul di kartu |
| `TextAppearance.SipOlah.StatusTitle` | 17sp Bold (Putih) | Judul kartu status operasional |
| `TextAppearance.SipOlah.StatValue` | 20sp Bold | Angka statistik kartu 2x2 |
| `TextAppearance.SipOlah.Body` | 13sp Regular | Teks isi / keterangan |
| `TextAppearance.SipOlah.Label` | 11sp Regular | ID nota, label kecil |
| `TextAppearance.SipOlah.FieldLabel` | 12sp Bold | Label di atas input field |
| `TextAppearance.SipOlah.Chip` | 10sp Bold | Teks pada status chip |
| `TextAppearance.SipOlah.Button` | 13sp Bold | Label teks tombol |
| `TextAppearance.SipOlah.Nav` | 11sp Regular/Bold | Label menu bottom nav |
