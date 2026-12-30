# Peta Perubahan Navigasi Irisan 3

Status: **I3 NAVIGASI + BUILD + QA RUNTIME SELESAI; CLEANUP CTA DAN KONVERSI MASUK LULUS REVIEW SUMBER `PASS WITH LIMITS`; QA APK GABUNGAN I3/I4 SELESAI DENGAN BATAS PADA 6-7 DESEMBER 2026; KONVERSI BERANDA LULUS REVIEW SUMBER `PASS WITH LIMITS`, QA RUNTIME BELUM DIJALANKAN. Tidak ada commit atau push.**
Tanggal: 5 Desember 2026; implementasi, build final, QA runtime, pembersihan CTA, peta konversi Stitch, dan konversi Masuk dicatat 6 Desember 2026; build dan QA APK gabungan dicatat 7 Desember 2026; konversi Beranda dicatat 8 Desember 2026.
Worktree: `D:\KULIAH\semester-5\pam\TUBES\rekap-utama`.
Branch: `develop-rekaptf`.
HEAD: `da4aa375ea7c3db53ad3809d24e349fe1eb2c8fc` (`da4aa37`).

Dokumen ini memetakan lokasi kode, perubahan yang diusulkan, dan skenario QA untuk Irisan 3. Bukti preview I2 sudah tersedia di `VERIFIKASI_IRISAN2.md`; `Hairline` untuk kartu diganti `Outline` setelah perbandingan APK. Implementasi navigasi diterapkan pada 6 Desember 2026 dan diserahkan sebagai diff terpisah di `I3_NAVIGATION.patch`. APK final telah dibangun, dipasang di `Pixel_8a` API 33, dan diuji runtime; hasilnya ada di §7.6. Pembersihan CTA utama diterapkan sebagai patch terpisah `I3_CTA_CLEANUP.patch` (§8); cleanup dan konversi Masuk kemudian dibangun bersama pada satu APK dan diuji pada 6-7 Desember 2026. Peta konversi Stitch Masuk/Beranda ada di §9–§10. Konversi Masuk diterapkan sebagai diff terpisah `I4_MASUK_STITCH.patch` (§9.1) tanpa mengubah route, API, backend, layout Beranda, font, atau ikon baru; reviewer memberi `PASS WITH LIMITS`, koreksi catatan `google_not_configured` diterapkan, dan koreksi lulus review ulang. QA runtime APK untuk Masuk dan cleanup sudah dijalankan dengan batas yang dicatat di §8.6 dan §9.2. Verdict reviewer independen untuk runtime APK gabungan belum ada. Konversi Beranda diterapkan 8 Desember 2026 sebagai diff terpisah `I5_BERANDA_STITCH.patch` (§10.4); QA runtime Beranda belum dijalankan dan menunggu APK dari pengguna.

## 1. Kondisi navigasi sebelum I3

| Area | Lokasi | Perilaku saat ini |
|---|---|---|
| Empat tab | `AppNavigation.kt:78-83` | `RootTab`: Beranda, Draf, Transaksi, Rekap |
| Deteksi tab aktif | `AppNavigation.kt:134-136` | `active` dari `currentBackStackEntry`; bottom bar hanya jika `active != null && !keyboardOpen` |
| Scaffold dan bottom bar | `AppNavigation.kt:140-147` | `bottomBar` memanggil `RootTabs(active, nav::openRoot)` |
| Bilah navigasi | `AppNavigation.kt:263-288` | `NavigationBar` gelap (`inverseSurface`), empat `NavigationBarItem`; tidak ada `+` |
| Ikon tab | `AppNavigation.kt:290-334` | `TabGlyph` menggambar ikon dengan `Canvas`; label dari `RootTab` |
| Pindah tab | `AppNavigation.kt:254-261` | `openRoot`: return bila tab aktif; `popUpTo(Home) saveState`, `launchSingleTop`, `restoreState` |
| Transisi | `AppNavigation.kt:85-87`, `219-252` | Tab memakai fade; layar lain memakai slide/fade |
| Callback Beranda | `AppNavigation.kt:149-184` | `onEvidence` guard `currentDestination != EvidencePath`; `onOpenIncome` guard route + ID; `onManage` guard `DataAccount` |
| Rute kerja | `WorkNavigation.kt:28-164` | Evidence, daftar draf/transaksi, detail, rekap, rekap tersimpan, snapshot |
| Detail ganda | `WorkNavigation.kt:32-39`, `173-175` | `openIncome` memakai `isShowing("transactions/{id}", id)` |
| Batch dan draf | `WorkNavigation.kt:56-76` | `onDraft` memanggil `showDrafts()` lalu buka draf; `onOpenDraft` membuka draf tanpa menutup hasil batch |
| Daftar | `WorkNavigation.kt:77-102` | `onOpen` memakai `currentBackStackEntry == entry` + `isShowing` |
| Hapus/konfirmasi | `WorkNavigation.kt:103-134` | `onDeleted` hanya `popBackStack()`; konfirmasi draf pindah ke Transaksi lalu buka detail; manual kembali ke detail |
| Rekap/snapshot | `WorkNavigation.kt:136-163` | `RecapPath`, `SavedRecapResult`, `SavedPath`, `SavedPath/{id}`, `SnapshotPath` |
| State filter | `IncomeScreens.kt:97-105`, `RecapScreens.kt:180-185` | `rememberSaveable` untuk query, filter, periode, tanggal |
| CTA Beranda | `HomeScreen.kt` | Status cleanup 6 Des 2026: hanya empty state "Tambah bukti", CTA utama dihapus. Empty-state CTA kemudian dihapus pada konversi Beranda 8 Des 2026 (§10.3) |
| CTA Draf | `IncomeScreens.kt:223-228` | Hanya empty state "Pilih bukti dari galeri"; CTA utama dihapus 6 Des 2026 |
| CTA Transaksi | `IncomeScreens.kt:229-232` | Empty state tanpa CTA; CTA utama dihapus 6 Des 2026 |
| CTA Evidence | `EvidenceScreen.kt:202-209` | Empty state memilih bukti; ini destination, bukan duplikat |
| CTA Rekap | `RecapScreens.kt:489-492` | Menambah rekap tersimpan; berbeda dari tambah pemasukan |
| Proses batch | `BatchEvidenceContent.kt:147-153` | Memproses bukti; berbeda dari CTA tambah |

## 2. Peta perubahan per alur

### 2.1 Bilah navigasi

**Tujuan:** empat tab tetap; `+` di tengah membuka panel Tambah pemasukan.

| Perubahan yang diusulkan | Lokasi | Catatan |
|---|---|---|
| Tambah parameter `onAdd` pada `RootTabs` | `AppNavigation.kt:263-288` | `RootTabs(active, onSelect, onAdd)` |
| Tempatkan tombol `+` terpisah di tengah | `AppNavigation.kt:272-286` | Empat tab tetap: Beranda, Draf, `+`, Transaksi, Rekap; `+` bukan `RootTab` dan bukan `NavigationBarItem` biasa |
| `+` sebagai aksi, bukan destination | `AppNavigation.kt:273-285` | `onClick = onAdd`; tidak mengubah `openRoot`; tidak menambah entri back stack |
| Label/ikon `+` | `AppNavigation.kt:291-334` | **Keputusan Lead:** pertahankan `TabGlyph`; gunakan glyph `+` atau `Canvas`; Material Symbols masih ditunda |
| State panel | `AppNavigation.kt:127-206` | **Keputusan Lead:** `var addMenuOpen by remember { mutableStateOf(false) }` di `HomeNavigation` |
| Visibilitas | `AppNavigation.kt:136`, `143-145` | `+` hanya muncul saat bottom bar tampil; tetap tersembunyi saat keyboard terbuka |
| Warna | `AppNavigation.kt:265-287` | **Keputusan Lead:** bilah tetap gelap `inverseSurface` pada I3; jangan ubah ke bar terang Stitch |

**Risiko:** tombol `+` terpisah dapat memakan ruang label tab. Pastikan touch target minimal 48 dp, label tetap terbaca, dan TalkBack mengumumkan “Tambah pemasukan”. Jangan menambah tab kelima.

### 2.2 Pilihan `+`

**Tujuan:** dua pilihan memakai tujuan yang sudah ada.

| Perubahan yang diusulkan | Lokasi | Catatan |
|---|---|---|
| Tambah `ModalBottomSheet` `AddIncomeMenu` | File baru di `ui/components` atau `navigation` | **Keputusan Lead:** gunakan `ModalBottomSheet`; judul "Tambah pemasukan", scrim, dua pilihan |
| Pilihan "Unggah bukti" | `WorkNavigation.kt:16`, `AppNavigation.kt:163-168` | Navigasi ke `EvidencePath`; `launchSingleTop = true` |
| Pilihan "Catat manual" | `WorkNavigation.kt:25`, `103-134` | Navigasi ke `transactions/manual`; `launchSingleTop = true` |
| Guard bukti | `AppNavigation.kt:163-168` | Jangan navigasi bila `currentDestination?.route == EvidencePath` |
| Guard manual | `WorkNavigation.kt:95-100`, `173-175` | Gunakan pola `transactions/{id}` + argumen `manual`; jangan hanya membandingkan string route |
| Tutup panel sebelum navigasi | `AppNavigation.kt:127-206` | Set `addMenuOpen = false` segera; cegah ketukan ganda |
| Helper rute | `WorkNavigation.kt:166-178` | **Keputusan Lead:** pertahankan helper yang ada; pindahkan ke kode bersama hanya jika implementasi benar-benar membutuhkannya |

**Catatan:** `NewManualIncome` dan `isShowing` saat ini `private` di `WorkNavigation.kt`. Jangan menyalin string route ke `AppNavigation`; jika `+` membutuhkan helper yang sama, pindahkan satu helper ke file navigasi bersama, bukan menduplikasi logika.

### 2.3 Tutup panel

**Tujuan:** Back atau penutupan panel kembali ke tab yang sama, filter/state tetap.

| Perubahan yang diusulkan | Lokasi | Catatan |
|---|---|---|
| `BackHandler(enabled = addMenuOpen)` | `AppNavigation.kt:127-206` | Tutup panel; jangan pop tab. `ModalBottomSheet` menangani Back, tetapi state `addMenuOpen` tetap harus diselaraskan |
| Scrim click | `AddIncomeMenu` | Scrim menutup panel; `ModalBottomSheet` menangani ini |
| Tombol `+` menjadi toggle | `RootTabs` | Saat panel terbuka, `+` berputar 45° dan menutup panel |
| Fokus kembali | `AddIncomeMenu` | Kembalikan fokus ke `+` setelah panel ditutup |
| State tab/filter | `IncomeScreens.kt:97-105`, `RecapScreens.kt:180-185` | Panel adalah overlay, bukan destination; state di bawah tetap tersimpan |
| Keyboard | `AppNavigation.kt:135-136` | Jika keyboard terbuka, bottom bar/`+` tersembunyi; panel tidak boleh terbuka tanpa `+` |
| Rotasi/activity recreation | `HomeNavigation` | **Keputusan Lead:** gunakan `remember`; panel tertutup saat layar dibuat ulang setelah rotasi. Rekomposisi biasa mempertahankan state `remember`; jangan gunakan `rememberSaveable` |

**Catatan:** `ModalBottomSheet` menangani Back dan scrim, tetapi fokus, `addMenuOpen`, dan keselarasan state saat sheet ditutup tetap perlu diuji. Jangan memakai overlay kustom pada I3.

### 2.4 Navigasi berulang

**Tujuan:** ketukan cepat tidak membuat tujuan ganda; guard lama dipertahankan.

| Guard | Lokasi | Tindakan |
|---|---|---|
| Tab aktif | `AppNavigation.kt:254-261` | `openRoot` return lebih awal; `launchSingleTop`; `restoreState` |
| Bukti | `AppNavigation.kt:163-168` | Cek `currentDestination` sebelum navigasi |
| Detail | `WorkNavigation.kt:32-39`, `173-175` | Pertahankan `isShowing(pola, id)` |
| Daftar | `WorkNavigation.kt:77-102` | Pertahankan `currentBackStackEntry == entry` |
| Manual | `WorkNavigation.kt:95-100` | Pertahankan pola + ID `manual` |
| Async outcome | `WorkNavigation.kt:61-74`, `113-133` | Pertahankan `currentBackStackEntry == entry` sebelum navigasi |
| `+` | `AddIncomeMenu` | Guard yang sama; tutup panel segera; `launchSingleTop` |

**Keputusan Lead:** pertahankan seluruh penjagaan navigasi yang sudah ada. Jangan mengganti `openRoot`, `isShowing`, atau pengecekan `currentBackStackEntry == entry` dengan logika baru yang lebih longgar.

### 2.5 Hasil batch dan detail

**Tujuan:** Back dari draf yang dibuka lewat hasil batch kembali ke hasil batch; perilaku detail/konfirmasi/hapus tidak regresi.

| Skenario | Lokasi | Perilaku yang dipertahankan |
|---|---|---|
| Satu bukti → draf | `WorkNavigation.kt:61-66` | `showDrafts()` lalu buka `drafts/{id}`; Back ke Draf |
| Batch → buka draf | `WorkNavigation.kt:68-74` | Navigasi `drafts/{id}` tanpa `showDrafts`; Back ke hasil batch |
| Batch → semua draf | `WorkNavigation.kt:67` | `showDrafts()`; hasil batch ditutup |
| Konfirmasi draf | `WorkNavigation.kt:118-133` | Lepas editor, pindah ke Transaksi, buka detail |
| Simpan manual | `WorkNavigation.kt:120-123` | `popBackStack()` lalu buka detail transaksi |
| Hapus transaksi | `WorkNavigation.kt:113-117` | `popBackStack()` ke layar asal; jangan arahkan paksa ke Transaksi |
| Detail dari Beranda/Rekap | `WorkNavigation.kt:32-39`, `178` | `incomePath(id)` dan `isShowing` tetap |

## 3. Peta CTA duplikat dan status cleanup

Bagian ini merekam status cleanup 6 Desember 2026. Beranda kemudian dikonversi 8 Desember 2026: CTA empty-state Beranda sudah dihapus, sedangkan empty state Draf tetap dipertahankan (§10.3).

| Layar | Lokasi pra-cleanup | CTA utama | Status 6 Des 2026 | CTA yang dipertahankan |
|---|---|---|---|---|
| Beranda | `HomeScreen.kt:117-120` | `PrimaryAction` "Tambah bukti" | **Dihapus** | Empty state kontekstual `126-131` |
| Beranda | `HomeScreen.kt:132-137` (kini `126-131`) | Empty state "Tambah bukti" | **Dipertahankan** | Hanya saat daftar pemasukan kosong |
| Draf | `IncomeScreens.kt:145-150` | `PrimaryAction` "Pilih bukti dari galeri" | **Dihapus** | Empty state `223-228` |
| Draf | `IncomeScreens.kt:236-241` (kini `223-228`) | Empty state "Pilih bukti dari galeri" | **Dipertahankan** | Hanya saat daftar draf kosong |
| Transaksi | `IncomeScreens.kt:151-156` | `PrimaryAction` "Catat pemasukan" | **Dihapus** | Empty state `229-232` tanpa CTA |
| Evidence | `EvidenceScreen.kt:202-209` | "Pilih bukti" | Dipertahankan | Ini destination, bukan duplikat |
| Beranda | `HomeScreen.kt:193-204` | Panel draf | Dipertahankan | Shortcut ringkasan, bukan CTA tambah |
| Rekap | `RecapScreens.kt:489-492` | "Tambah rekap" | Dipertahankan | Rekap tersimpan, bukan pemasukan |
| Batch | `BatchEvidenceContent.kt:147-153` | "Proses bukti" | Dipertahankan | Aksi proses, bukan CTA tambah |
| Detail manual | `IncomeScreens.kt:423`, `614` | "Ubah"/"Simpan" | Dipertahankan | Aksi kontekstual form/detail |

**Status akhir:** ketiga CTA utama dihapus setelah N4/N5 lulus dari Beranda dan Transaksi pada §7.6. `onAddManual` dihapus dari `IncomeListRoute` dan `WorkNavigation`; `openManualIncome()` tetap karena dipakai opsi "Catat manual" pada sheet `+` di `AppNavigation`. Empty state Beranda dan Draf dipertahankan sesuai keputusan Lead, walaupun Stitch `transaksi_kosong`/`draf_kosong` tidak menampilkan tombol (§10.3). **Pembaruan 8 Desember 2026:** empty state Beranda kini tanpa CTA setelah konversi Stitch; empty state Draf tetap dipertahankan sampai irisan Draf.

**Gate:** perubahan cleanup tidak mengubah alur `+`, guard navigasi, `ModalBottomSheet`, empat tab, atau aturan Back. Yang berubah hanya tiga CTA utama dan parameter `onAddManual` yang tidak lagi dipakai. Detail patch ada di §8.

**Keputusan Lead 6 Desember 2026:** empty-state CTA Beranda dan Draf **dipertahankan pada irisan ini**; tinjau ulang saat masing-masing layout dikonversi ke Stitch. Transaksi tetap tanpa CTA tambahan. `REQUIREMENTS.md` yang menyatakan "No duplicate normal recording CTAs, including empty states" tetap dicatat sebagai acuan; jangan menghapus empty state tanpa keputusan baru.

## 4. Skenario QA

Semua status di bawah mengacu pada APK final 6 Desember 2026; hasil per skenario ada di §7.6. Implementasi sudah ada dan build Android dijalankan untuk QA I3.

| ID | Alur | Langkah | Hasil yang diharapkan |
|---|---|---|---|
| N1 | Bilah navigasi | Buka aplikasi sebagai pengguna masuk | Empat tab + `+` terlihat; Beranda aktif; label terbaca |
| N2 | Bilah navigasi | Ketuk tiap tab | Layar benar; tidak ada tujuan ganda; state tab sebelumnya tersimpan |
| N3 | `+` | Ketuk `+` | Panel "Tambah pemasukan" terbuka; scrim muncul; fokus masuk panel |
| N4 | `+` | Ketuk "Unggah bukti" | Layar Evidence terbuka; panel tertutup; Back kembali ke tab asal |
| N5 | `+` | Ketuk "Catat manual" | `transactions/manual` terbuka; panel tertutup; Back kembali ke tab asal |
| N6 | `+` | Ketuk cepat dua kali pada pilihan | Hanya satu tujuan terbuka |
| N7 | Tutup | Tekan Back saat panel terbuka | Panel tertutup; tab/filter/scroll tidak berubah |
| N8 | Tutup | Ketuk scrim | Panel tertutup; `+` kembali ke posisi semula; fokus kembali |
| N9 | Filter | Buka Draf, pasang filter/pencarian, buka/tutup `+` | Filter dan posisi scroll tetap |
| N10 | Filter | Buka Transaksi, pasang periode/pencarian, buka/tutup `+` | Periode, hasil, dan scroll tetap |
| N11 | Keyboard | Fokus pencarian sampai keyboard terbuka | Bottom bar/`+` tersembunyi; keyboard tertutup → kembali tampil |
| N12 | Batch | Proses dua bukti, buka draf dari hasil batch | Detail draf terbuka; Back kembali ke hasil batch, bukan Draf |
| N13 | Batch | Dari hasil batch, buka semua draf | Daftar Draf terbuka; Back sesuai kontrak |
| N14 | Konfirmasi | Konfirmasi draf | Pindah ke Transaksi dan detail transaksi; Back ke Transaksi |
| N15 | Manual | Dari Transaksi, buka `+` > Catat manual, simpan pemasukan | Detail transaksi terbuka di atas Transaksi; Back kembali ke Transaksi |
| N15b | Manual | Dari Beranda, buka `+` > Catat manual, simpan pemasukan | Detail transaksi terbuka di atas Beranda; Back kembali ke Beranda |
| N16 | Hapus | Hapus transaksi dari detail yang dibuka dari Beranda/Rekap | Kembali ke layar asal; data rekap/ledger diperbarui |
| N17 | Detail ganda | Ketuk cepat item daftar dua kali | Hanya satu detail terbuka |
| N18 | Aksesibilitas | TalkBack pada tab dan `+` | Tab terbaca; `+` terbaca "Tambah pemasukan"; panel punya judul dan dua aksi |
| N19 | Auth | Keluar akun / sesi berakhir | Bottom bar dan `+` tidak muncul di layar Masuk |
| N20 | Rotasi | Buka panel, rotasi, tutup | Tidak ada crash; state tab/filter tetap; panel tertutup setelah activity dibuat ulang |

## 5. Risiko dan keputusan

1. **Warna bilah navigasi — diputuskan.** Tetap gelap `inverseSurface` pada I3. Jangan mengubah ke bar terang Stitch pada irisan ini.
2. **Bentuk `+` — diputuskan.** Gunakan tombol `+` terpisah di tengah, bukan tab kelima. Empat tab dan `TabGlyph` dipertahankan.
3. **Panel — diputuskan.** Gunakan `ModalBottomSheet`; jangan membuat overlay kustom. Back/scrim ditangani sheet, state `addMenuOpen` tetap diselaraskan.
4. **Ikon — diputuskan.** Pertahankan `TabGlyph`; Material Symbols tetap ditunda.
5. **Helper `isShowing` — diputuskan saat implementasi.** Helper lama dipertahankan; ditambahkan `openManualIncome()` internal di `WorkNavigation.kt` yang memakai `isShowing("transactions/{id}", manual)`. `AppNavigation.kt` memanggil helper itu, jadi pola rute + ID tidak diduplikasi. `onAddManual` yang ada tetap memeriksa `currentBackStackEntry == entry` sebelum memanggil helper.
6. **State panel — diputuskan.** Gunakan `remember`; panel tertutup saat activity dibuat ulang setelah rotasi. Rekomposisi biasa mempertahankan state `remember`; jangan gunakan `rememberSaveable`.
7. **CTA — diputuskan.** Hapus CTA utama hanya setelah N4/N5 lulus dan Back kembali ke tab asal; empty state kontekstual dipertahankan.
8. **Batch/detail.** `onOpenDraft` tidak boleh memanggil `showDrafts()`; `onDeleted` tidak boleh diarahkan paksa ke Transaksi.
9. **Keyboard.** Bottom bar saat ini disembunyikan saat keyboard terbuka; pastikan `+` dan panel tidak muncul di kondisi itu.
10. **M3 Expressive.** Jangan memakai `FloatingToolbar` yang belum diverifikasi pada BOM `2026.09.00`; gunakan `NavigationBar` + `ModalBottomSheet` yang tersedia.
11. **Gate visual I2.** Ambil bukti APK I2 sebelum mengubah navigasi. Jangan mencampur perubahan border/tema dengan implementasi I3.

## 6. Batas

Dokumen ini mencatat peta, implementasi, build final, dan QA runtime. Perubahan source I3 ada di tiga berkas dan sebuah patch terpisah; tidak ada commit/push. SRS tetap terkunci. Perubahan border I2 (`Outline` pada dua kartu) tetap dipisahkan dari implementasi I3.

## 7. Implementasi 6 Desember 2026

Status: **IMPLEMENTASI FINAL — build dan QA runtime selesai; menunggu review independen.**

### 7.1 Berkas dan perubahan

| Berkas | Perubahan |
|---|---|
| `app/src/main/java/id/ac/rekaptf/navigation/AppNavigation.kt` | `RootTabs` menerima `onAdd`; tombol `+` 48 dp di antara Draf dan Transaksi memakai `FilledIconButton` Accent/Ink dan glyph `Canvas`; `AddIncomeButton` memakai `Modifier.weight(1f)` tanpa `fillMaxHeight()` agar `NavigationBar` tetap 80 dp; `openEvidence` diekstrak dari CTA Beranda; `AddIncomeSheet` memakai `ModalBottomSheet` dengan dua opsi; state panel `remember`; `ChevronGlyph` untuk affordance baris. Instrumentasi log `I3DEBUG` sudah dihapus dari build final. |
| `app/src/main/java/id/ac/rekaptf/navigation/WorkNavigation.kt` | Helper `openManualIncome()` memakai pola `transactions/{id}` + argumen `manual`; pada patch I3 `onAddManual` masih menjaga `currentBackStackEntry == entry` sebelum memanggil helper. Argumen `onAddManual` dihapus pada cleanup terpisah (§8). |
| `app/src/main/res/values/design_shell_strings.xml` | String `shell_add_income`, dua judul opsi, dan dua deskripsi opsi; deskripsi Unggah bukti menyebut struk/tangkapan layar dan Livin’. |
| `docs/frontend-design/I3_NAVIGATION.patch` | Diff I3-only terhadap kondisi kerja sebelum I3; tidak memuat perubahan pengguna lain (mis. penghapusan rute Register, guard `onOpenIncome`, `onOpenDraft`). Diregenerasi setelah perbaikan layout dan penghapusan debug. |

Patch I3 ini tidak menghapus CTA. Penghapusan tiga CTA utama dilakukan pada patch terpisah `I3_CTA_CLEANUP.patch` (§8); `+` bukan tab kelima dan tidak menambah `RootTab`.

### 7.2 Perilaku yang diharapkan

- Empat tab tetap: Beranda, Draf, `+`, Transaksi, Rekap; bilah tetap gelap `inverseSurface`.
- `+` membuka sheet "Tambah pemasukan"; "Unggah bukti" menuju `EvidencePath`; "Catat manual" menuju `transactions/manual`.
- Menutup sheet (Back/scrim) tidak mengubah tab, filter, atau scroll karena sheet adalah overlay, bukan destination.
- `openEvidence` dan `openManualIncome` memakai guard yang sama dengan jalur lama; pada patch I3 `onAddManual` memeriksa entri asal, lalu argumen itu dihapus pada cleanup §8.
- Back dari Evidence/manual kembali ke tab asal karena rute didorong di atas tab; alur batch/detail tidak diubah.

### 7.3 Pemeriksaan statis dan build

| Pemeriksaan | Hasil |
|---|---|
| `git diff --check` pada tiga berkas | **Lulus** — exit 0; hanya peringatan LF/CRLF Git |
| XML `design_shell_strings.xml` | **Lulus** — dapat diparse |
| Referensi `R.string.*` di dua berkas navigasi | **Lulus** — 11 referensi, 0 hilang |
| `git apply --check -R docs/frontend-design/I3_NAVIGATION.patch` | **Tidak lagi reverse-apply setelah cleanup** — exit 1 karena konteks `onAddManual` sudah dihapus. Patch tetap baseline historis I3, bukan regresi; verifikasi cleanup memakai `I3_CTA_CLEANUP.patch` (§8) |
| SHA-256 `I3_NAVIGATION.patch` | `2BC605F9C1761DCF0E110516FA0352B3624509036F63F06A68CA14B5F2419AA6` |
| Ukuran/waktu patch | 14.901 byte; 6 Desember 2026 20:30:20 |
| API Material3 1.4.0 | `Surface(onClick)`, `FilledIconButton`, `ModalBottomSheet`, `rememberModalBottomSheetState` tersedia; `Surface(onClick)` hanya membawa anotasi `@Composable` pada `javap`, bukan `ExperimentalMaterial3Api` |
| Build final | `.\gradlew.bat :app:assembleDebug` **sukses** 6 Desember 2026 20:28:25; hanya warning `annotation target` di `AppNavigation.kt:103:46`, bukan error |
| APK final | `app/build/outputs/apk/debug/app-debug.apk`, 59.305.632 byte; SHA-256 `E2ACDEB994BB10BB956590083CA0C94020D98E54CF8E9AF4DBE68A93E203C85C` |
| Instrumentasi debug | **0 baris** `I3DEBUG` setelah launch dan login; `onSizeChanged`, `SideEffect` debug, dan import sementaranya sudah dihapus |
| Layout runtime | `navhost=1080 x 1954`, `NavigationBar` 80 dp, konten Beranda tampil, bilah di bawah; regresi `fillMaxHeight()` sudah diperbaiki |
| N1–N20 | 16 **Lulus**, 1 **Terbatas** (N9), 4 **Belum** (N12–N14, N18); QA utama pada build perbaikan layout, APK final diuji ulang untuk login/Beranda/N2/N5; rincian §7.6 |
| HEAD | `da4aa37` — tidak berubah |
| Commit/push | Tidak dilakukan |

### 7.4 Fokus review dan QA

1. Reviewer memeriksa patch final `2BC605F9…2419AA6`; build final dan QA runtime sudah dijalankan (batas bukti di §7.5).
2. N12/N13/N14 masih memerlukan gambar bukti nyata dan draf hasil proses; belum dapat diuji pada toko demo tanpa gambar.
3. N18: **TalkBack belum diuji**. Targetnya `+` dibaca "Tambah pemasukan", tab terbaca, dan sheet punya judul serta dua aksi; jangan anggap lulus sebelum TalkBack diaktifkan.
4. N9: ulangi dengan daftar Draf berisi data untuk memastikan pencarian dan scroll bertahan.
5. Periksa layout lima slot pada 360 dp dan kepadatan layar lain; APK final diuji pada 1080×2340 density 440.
6. Gate cleanup: N4/N5 sudah lulus runtime dari Beranda dan Transaksi (§7.6), sehingga cleanup CTA diterapkan; Reviewer sudah memberi `PASS WITH LIMITS` pada patch/source cleanup. **Status ini mendahului build gabungan 6 Desember 2026:** runtime APK cleanup sudah diuji pada APK gabungan dan hasilnya ada di §8.6.

### 7.5 Batas

- APK final adalah build **debug**, bukan release; diuji di emulator `Pixel_8a` API 33 (1080×2340, density 440), bukan perangkat fisik. QA utama dilakukan pada build dengan perbaikan layout sebelum penghapusan log; APK final diuji ulang untuk login, Beranda, N2, dan N5. **Catatan:** ini QA baseline I3 lama; QA gabungan terbaru memakai perangkat fisik `M1906G7G` dan hasilnya ada di §8.6/§9.2.
- N9 baru diuji pada Draf kosong; filter tetap tersimpan, tetapi pencarian/scroll dengan draf nyata belum.
- N12/N13/N14 belum diuji karena toko demo belum memiliki gambar bukti/draf hasil proses.
- N18 **TalkBack belum diuji** karena TalkBack belum diaktifkan.
- N20 diuji satu kali rotasi portrait → landscape → portrait; sheet tertutup, filter tetap, tidak ada crash. Konfigurasi rotasi lain belum diuji.
- `CompositionTile` dengan data dan state loading/disabled/error I2 masih belum diuji visual.
- Alur akun Google baru ke Express staging tetap QA autentikasi terpisah; staging belum terverifikasi.
- Reviewer independen sudah memberi `PASS WITH LIMITS` untuk I3 final dan pembersihan CTA (patch + source). **Status ini mendahului build gabungan:** runtime APK cleanup sudah diuji Builder di §8.6; yang belum ada adalah review independen atas runtime APK gabungan itu.

### 7.6 Hasil QA runtime APK final

Tanggal 6 Desember 2026; emulator `Pixel_8a` API 33; akun uji `shahkyputra2@gmail.com`; backend demo `127.0.0.1:8081` dan proxy `127.0.0.1:8080`. **Ini QA baseline I3 lama; hasil gabungan terbaru ada di §8.6/§9.2 pada perangkat fisik `M1906G7G`.** QA utama dijalankan pada build I3 setelah perbaikan layout tetapi sebelum penghapusan log debug. APK final dibangun dari source yang sama tanpa log, lalu diuji ulang untuk login, Beranda, N2, dan N5; satu-satunya perbedaan build adalah penghapusan instrumentasi log. Bukti screenshot di `docs/frontend-design/qa-preview/`.

| ID | Status | Bukti/ringkasan |
|---|---|---|
| N1 | **Lulus** | Empat tab + `+` 48 dp; Beranda aktif; `i3-final-home.png` |
| N2 | **Lulus** | Beranda, Draf, Transaksi, Rekap dibuka berurutan; judul layar benar; tidak ada tujuan ganda |
| N3 | **Lulus** | Sheet "Tambah pemasukan" terbuka dengan "Unggah bukti" dan "Catat manual"; `i3-sheet-home.png` |
| N4 | **Lulus** | Dari Beranda: Evidence → Back ke Beranda (`i3-n4-evidence-home.png`, `i3-n4-back-beranda.png`); dari Transaksi: Evidence → Back ke Transaksi (`i3-n4tx-back.png`) |
| N5 | **Lulus** | Dari Beranda: manual → Back ke Beranda (`i3-n5-manual-beranda.png`); dari Transaksi: manual → Back ke Transaksi (`i3-n5-back-transaksi.png`) |
| N6 | **Lulus** | Ketukan ganda pada "Catat manual"/"Unggah bukti" hanya membuka satu tujuan; satu Back kembali ke tab asal |
| N7 | **Lulus** | Back menutup sheet; Transaksi/filter tetap; `i3-n7-back-sheet.png` |
| N8 | **Lulus** | Ketuk scrim menutup sheet; `i3-n8-scrim-sheet.png` |
| N9 | **Terbatas** | Draf kosong; pilihan "Semua"/"Perlu diperiksa" tetap setelah sheet (`i3-draf-filter.png`, `i3-draf-filter-after-sheet.png`); pencarian/scroll dengan draf nyata belum diuji |
| N10 | **Lulus** | Transaksi dengan "Bulanan" dan pencarian "uji" tetap setelah sheet; `i3-n10-filter-after-sheet.png` |
| N11 | **Lulus** | Keyboard terbuka menyembunyikan bilah dan `+`; `i3-n11-keyboard.png` |
| N12 | **Belum** | Butuh dua gambar bukti untuk batch; toko demo belum punya gambar |
| N13 | **Belum** | Butuh hasil batch untuk "semua draf" |
| N14 | **Belum** | Konfirmasi draf memerlukan draf hasil proses bukti |
| N15 | **Lulus** | Dari Transaksi simpan Rp150.000 → detail → Back ke Transaksi; `i3-n15-detail-from-transaksi.png`, `i3-n15-back-transaksi.png` |
| N15b | **Lulus** | Dari Beranda simpan Rp250.000 → detail → Back ke Beranda; Beranda menunjukkan Rp400.000/2 transaksi; `i3-n15b-detail-from-beranda.png`, `i3-n15b-back-beranda.png` |
| N16 | **Lulus** | Hapus transaksi dari detail yang dibuka dari Beranda → kembali ke Beranda; total turun ke Rp150.000/1 transaksi; `i3-n16-delete-back-beranda.png` |
| N17 | **Lulus** | Ketukan ganda kartu transaksi hanya membuka satu detail; satu Back kembali ke Transaksi |
| N18 | **Belum** | **TalkBack belum diuji**; TalkBack belum diaktifkan |
| N19 | **Lulus** | Keluar akun menyembunyikan bilah dan `+`; layar Masuk tampil; `i3-n19-signed-out.png` |
| N20 | **Lulus** | Sheet dibuka, rotasi ke landscape: activity dibuat ulang, sheet tertutup, filter "Bulanan" tetap, tanpa crash; kembali portrait (`i3-n20-rotated.png`, `i3-n20-back-portrait.png`) |

**Rekap baseline I3 sebelum cleanup: 16 lulus, 1 terbatas, 4 belum diuji.** Enam belas lulus termasuk N15b; satu terbatas adalah N9; empat belum diuji adalah N12, N13, N14, dan N18 (**TalkBack belum diuji**). Rekap ini adalah baseline I3, bukan hasil cleanup.

## 8. Pembersihan CTA 6 Desember 2026

Status: **SELESAI DI SUMBER; REVIEWER `PASS WITH LIMITS`; QA APK TERTUNDA.** Pembersihan hanya menghapus tiga CTA utama yang fungsinya sudah tersedia dari `+`; tidak ada build APK setelah cleanup, sehingga hasil runtime §7.6 adalah bukti I3 **sebelum** cleanup dan tidak boleh dipakai sebagai bukti layout akhir.

### 8.1 Patch dan cakupan

| Item | Nilai |
|---|---|
| Patch | `docs/frontend-design/I3_CTA_CLEANUP.patch` |
| Ukuran / waktu | 3.999 byte; 6 Desember 2026 22:00:33 |
| SHA-256 | `9BE1AAC479AAC8CC60E72D3192A40B02D50156E991E2D3E133B1983249259BD7` |
| Uji reverse | `git apply --check -R docs/frontend-design/I3_CTA_CLEANUP.patch` **exit 0** |
| Uji forward | Tidak berlaku pada kondisi kerja saat ini karena patch sudah diterapkan; jangan gunakan kegagalan forward sebagai regresi |
| Berkas | 3 berkas; **23 baris dihapus, 0 baris ditambah** |
| Cakupan | Hanya tiga CTA utama + parameter `onAddManual`; tidak memuat perubahan pengguna lain |

| Berkas | Perubahan |
|---|---|
| `HomeScreen.kt` | Hapus `PrimaryAction` "Tambah bukti" setelah ringkasan bulanan; hapus import `PrimaryAction` dan `clearAndSetSemantics` yang tidak lagi dipakai. Empty state `126-131` tetap pada cleanup; konversi Beranda 8 Desember kemudian menghapus CTA empty-state tersebut (§10.3). |
| `IncomeScreens.kt` | Hapus parameter `onAddManual`; hapus `PrimaryAction` "Pilih bukti dari galeri" (Draf) dan "Catat pemasukan" (Transaksi). Empty state Draf `223-228` tetap; empty state Transaksi `229-232` tetap tanpa CTA. |
| `WorkNavigation.kt` | Hapus argumen `onAddManual` pada pemanggilan `IncomeListRoute`; `openManualIncome()` tetap dipakai sheet `+`. |

### 8.2 Pemeriksaan statis

| Pemeriksaan | Hasil |
|---|---|
| `rg -n "onAddManual" app/src/main/java` | **0 referensi** |
| `rg -n "clearAndSetSemantics" HomeScreen.kt` | **0 referensi**; import dihapus |
| `PrimaryAction` | Masih dipakai untuk aksi kontekstual di `IncomeScreens.kt` (Ubah/Simpan), `DirectoryScreens.kt`, `AccountScreen.kt`, `GoogleAccess.kt`, `BatchEvidenceContent.kt`, `RecapScreens.kt`, `EvidenceScreen.kt`; komponen tidak dihapus |
| String | `home_add_evidence` masih dipakai empty state Beranda **pada saat cleanup I3**; string ini dihapus pada konversi Beranda 8 Desember 2026 (§10.3–§10.4). `design_evidence_select` masih dipakai empty state Draf dan `EvidenceScreen`; `manual_income_title` masih dipakai judul form manual. Tidak ada string yatim |
| `ForwardGlyph` | Masih dipakai di `IncomeScreens.kt` (form/detail); tidak dihapus |
| `git diff --check` | **Exit 0**; hanya peringatan LF/CRLF |
| Patch hanya tiga berkas | **Lulus**; tidak ada hunk di luar tiga berkas |
| Snapshot pre/post | Pre `%TEMP%\cta-cleanup-pre`, post `%TEMP%\cta-cleanup-post`; hash berkas kerja sama dengan snapshot post |
| Hash berkas kerja | Home `12E35A95EC5BAC7BCDE82E89337BD386C87F7CE616BCB78612631058DAD54504`; Income `5D87C023C5481BD9E53B5F3F9918A9C8F43E6E2A76619391D86633C657DF8720`; WorkNavigation `5168E0F416617DA57AF88987E2B616A0C121EEC7C1E8434C86D44F30C9E627D1` |

### 8.3 Matriks QA cleanup

| Pemeriksaan | Status | Catatan |
|---|---|---|
| Inspeksi kode dan patch | **Lulus** | Patch reverse-apply, 0 referensi `onAddManual`, string masih dipakai |
| Build APK setelah cleanup | **Lulus** | `.\gradlew.bat :app:assembleDebug` sukses 6 Desember 2026 23:25:00; APK 59.309.248 byte, SHA-256 `F0BD69DC…4574703`; terpasang 23:25:13 di `M1906G7G` (Android 13/API 33, 1080×2340, 440 dpi). APK yang sama memuat cleanup dan I4 Masuk. |
| Runtime cleanup di emulator | **Lulus dengan batas** | Tiga halaman diperiksa pada APK `F0BD…`; rincian di §8.6. Batas: TalkBack, N9, dan N12–N14 belum diuji. |
| Regresi `+` dan Back | **Lulus** | Dari Beranda dan Transaksi, kedua pilihan `+` membuka Evidence/`transactions/manual`; Back kembali ke tab asal. Ketukan ganda pada pilihan hanya membuka satu tujuan. |
| Tab dan filter setelah panel ditutup | **Lulus** | Empat tab tetap dapat dipilih; pencarian/filter Draf (`draf`, Perlu diperiksa) dan Transaksi (`uji`, Mingguan) bertahan setelah sheet ditutup. |
| Layout 360 dp | **Lulus** | Density 480 pada layar 1080×2340 (lebar 360 dp): lima slot tidak terpotong, `+` tetap dapat diketuk, sheet terbuka. |
| Empty-state CTA Beranda/Draf | **Lulus** | "Tambah bukti" dan "Pilih bukti dari galeri" membuka Evidence; Back kembali ke halaman asal. Transaksi tetap tanpa CTA tambahan. |
| Baseline I3 | **16 lulus, 1 terbatas, 4 belum diuji** | 16 lulus termasuk N15b; N9 terbatas; N12, N13, N14, N18 belum; lihat §7.6; bukan bukti layout akhir |
| N9 | **Terbatas** | Draf kosong; pencarian dan filter kosong bertahan, tetapi pencarian/scroll dengan draf berisi data belum diuji. |
| N12-N14 | **Belum** | Butuh gambar bukti/draf hasil proses; tidak tersedia pada QA ini. |
| N18 | **TalkBack belum diuji** | TalkBack sempat diaktifkan dan service ter-bind, tetapi wizard penyiapan menutup aplikasi sehingga fokus bukan pada layar RekapTF; TalkBack kemudian dinonaktifkan. Label runtime `+` = "Tambah pemasukan" dan label tab tersedia di pohon aksesibilitas, tetapi keluaran suara tidak diverifikasi. |
| Reviewer independen | **PASS WITH LIMITS (sumber)** | Memeriksa patch cleanup/source dan koreksi I4; runtime APK gabungan belum diperiksa reviewer independen. |

**Cleanup sudah diuji pada APK baru dan tidak lagi hanya inspeksi statis.** Yang belum terbukti adalah TalkBack, pencarian/scroll dengan data, proses draf nyata, dan review independen atas runtime APK gabungan; karena itu status cleanup tetap **lulus dengan batas**, bukan lulus penuh.

### 8.4 Risiko

1. **APK uji memuat cleanup dan I4 sekaligus.** QA cleanup memakai APK gabungan atas arahan pengguna; perubahan I4 hanya menyentuh layar Masuk, string, dan token `Hero`, bukan Beranda/Draf/Transaksi. Tidak ada APK cleanup murni tanpa I4 pada QA ini.
2. **Empty state masih memakai CTA - diputuskan untuk irisan ini.** Beranda "Tambah bukti" dan Draf "Pilih bukti dari galeri" dipertahankan sesuai keputusan Lead; tinjau ulang saat layout masing-masing dikonversi ke Stitch. Persyaratan "no duplicate normal recording CTAs, including empty states" tetap perlu diselaraskan pada konversi itu.
3. **`onAddManual` dihapus dari API internal.** Tidak ada pemanggil lain yang ditemukan; build APK baru sukses, sehingga tidak ada pemanggil tersisa yang gagal kompilasi.
4. **Batas QA.** TalkBack tidak teruji penuh karena wizard penyiapan menutup aplikasi; N9 masih terbatas karena tidak ada draf berisi data; N12–N14 membutuhkan gambar bukti/draf hasil proses. QA memakai backend demo Go (memory) dan proxy uji lokal, bukan backend produksi.

### 8.5 Pembekuan untuk QA APK cleanup

Pada 6 Desember 2026, diff cleanup dibekukan untuk QA. APK gabungan dibangun dari source beku dan diperiksa pada 6-7 Desember 2026; tidak ada perubahan source selama QA. Identitas yang dicocokkan:

| Item | Nilai |
|---|---|
| Patch cleanup | `I3_CTA_CLEANUP.patch`; SHA-256 `9BE1AAC4…259BD7`; 3 berkas; 23 baris dihapus, 0 ditambah |
| Source `HomeScreen.kt` | `12E35A95…D54504` |
| Source `IncomeScreens.kt` | `5D87C023…DF8720` |
| Source `WorkNavigation.kt` | `5168E0F4…E627D1` |
| APK yang tersedia | `app-debug.apk`, 59.305.632 byte, 6 Desember 2026 20:28:25, SHA-256 `E2ACDEB9…203C85C`; terpasang 20:28:33. **Ini APK I3 sebelum cleanup.** |
| APK yang diuji | `app-debug.apk` gabungan cleanup + I4, 59.309.248 byte, 6 Desember 2026 23:25:00, SHA-256 `F0BD69DC09500F2DC3A7C2E6C65B5D7A32927C876A4AA06261DE710524574703`; terpasang 23:25:13. Hash APK yang di-pull ulang dari perangkat sama. |
| Verdict reviewer | `PASS WITH LIMITS` untuk patch/source; runtime APK gabungan diperiksa Builder, belum direview independen. |

**Checklist QA yang dijalankan pada APK cleanup:**

1. Beranda, Draf, dan Transaksi: CTA utama tidak ada; jarak kosong wajar; tidak ada tombol menggantung.
2. Empty state Beranda "Tambah bukti" dan Draf "Pilih bukti dari galeri" masih berfungsi; Transaksi tidak menambah CTA.
3. Dari Beranda, `+` > "Unggah bukti" membuka Evidence dan Back kembali ke Beranda.
4. Dari Beranda, `+` > "Catat manual" membuka `transactions/manual` dan Back kembali ke Beranda.
5. Dari Transaksi, kedua pilihan `+` membuka tujuan yang sama dan Back kembali ke Transaksi.
6. Ketukan cepat dua kali pada pilihan hanya membuka satu tujuan.
7. Setelah panel ditutup: keempat tab tetap dapat dipilih; filter/pencarian Draf dan Transaksi serta posisi scroll tidak berubah.
8. TalkBack: tab terbaca, `+` terbaca "Tambah pemasukan", sheet punya judul dan dua aksi.
9. Layout 360 dp (jika perangkat/emulator tersedia): bilah lima slot tidak terpotong dan `+` tetap dapat diketuk.
10. Catat hash APK, waktu pasang, perangkat/API, dan hasil aktual per skenario; screenshot baru hanya dari APK cleanup.

### 8.6 Hasil QA APK cleanup (6-7 Desember 2026)

**Lingkungan:** `M1906G7G` (perangkat fisik, bukan emulator `Pixel_8a`), Android 13/API 33, 1080×2340, density 440. APK gabungan cleanup + I4: 59.309.248 byte, SHA-256 `F0BD69DC…4574703`, terpasang 6 Desember 2026 23:25:13. Backend demo Go di `127.0.0.1:8081` melalui proxy uji `127.0.0.1:8080` dan `adb reverse`; akun Google uji `shahkyputra2@gmail.com`.

| # | Skenario | Hasil | Bukti / catatan |
|---|---|---|---|
| 1 | Beranda, Draf, Transaksi tanpa CTA utama | **Lulus** | Tidak ada tombol perekaman utama; hanya CTA empty-state yang dipertahankan. `qa-preview/i3-qa-afterlogin.png`, `i3-qa-draf.png`, `i3-qa-transaksi.png` |
| 2 | Empty-state Beranda dan Draf berfungsi | **Lulus** | "Tambah bukti" dan "Pilih bukti dari galeri" membuka layar Bukti transfer; Back kembali ke Beranda/Draf. Transaksi tanpa CTA tambahan. |
| 3 | Beranda `+` > Unggah bukti | **Lulus** | Membuka Evidence; Back kembali ke Beranda. `i3-qa-plus-sheet.png`, `i3-qa-evidence.png` |
| 4 | Beranda `+` > Catat manual | **Lulus** | Membuka `transactions/manual`; Back kembali ke Beranda. `i3-qa-manual.png` |
| 5 | Transaksi `+` > kedua pilihan | **Lulus** | Keduanya membuka tujuan yang sama; Back kembali ke Transaksi. |
| 6 | Ketukan cepat dua kali pada pilihan | **Lulus** | Hanya satu layar Evidence yang terbuka; satu Back langsung kembali ke Beranda. |
| 7 | Tab dan filter setelah sheet ditutup | **Lulus** | Empat tab tetap dapat dipilih. Draf mempertahankan pencarian "draf" dan filter "Perlu diperiksa"; Transaksi mempertahankan "uji" dan periode "Mingguan". Dump UI sebelum/sesudah identik; hash screenshot berbeda hanya karena jam status bar. `i3-qa-draf-filter*.png`, `i3-qa-transaksi-filter*.png` |
| 8 | TalkBack | **Tidak diuji penuh** | Service TalkBack sempat aktif dan ter-bind, tetapi wizard penyiapan menutup aplikasi sebelum fokus diuji; TalkBack kemudian dinonaktifkan. Pohon aksesibilitas memuat label tab dan `+` = "Tambah pemasukan", tetapi keluaran suara tidak direkam. |
| 9 | Layout 360 dp | **Lulus** | Density diubah ke 480 pada layar 1080×2340 (lebar 360 dp): lima slot tidak terpotong, `+` dapat diketuk, sheet terbuka. `i3-qa-360dp.png`, `i3-qa-360dp-sheet.png` |
| 10 | Identitas APK dan perangkat | **Lulus** | Hash APK build dan hasil pull ulang dari perangkat sama; waktu pasang, API, dan resolusi dicatat. |

**Batas cleanup:** N9 tetap terbatas karena tidak ada draf berisi data; N12–N14 belum diuji karena tidak ada gambar bukti/draf hasil proses; N18 TalkBack belum diuji penuh. APK yang diuji memuat cleanup dan I4 sekaligus, bukan APK cleanup murni. Status cleanup: **lulus dengan batas**.

**Gate diperbarui:** QA APK cleanup sudah dijalankan pada APK gabungan dan tidak lagi tertunda. Tidak ada APK cleanup murni tanpa I4; pemisahan diff tetap dijaga lewat patch, bukan lewat APK terpisah.

## 9. Peta konversi Stitch: Masuk

Frame acuan: `design/stitch/masuk_utama`, `masuk_memproses`, `masuk_gagal_masuk`, `masuk_pilih_akun_google`, `sesi_berakhir`; implementasi aktual: `AccountScreen.kt:57-412`, `GoogleAccess.kt:44-117`, `AppNavigation.kt:114-149` dan `AccountViewModel.kt:162-166` (keduanya tidak diubah). Konversi diterapkan 6 Desember 2026 sebagai diff terpisah `I4_MASUK_STITCH.patch` (5 berkas, 373 baris ditambah, 102 dihapus; SHA-256 `B267ECCD…EA00FDB6`), tanpa route, API, backend, layout Beranda, font, atau ikon baru. Koreksi review memastikan catatan `google_not_configured` tetap tampil di state sesi berakhir.

| Frame Stitch | Isi utama | Aktual | Peta konversi / keputusan |
|---|---|---|---|
| `masuk_utama` | Panel hero gelap `midnight-purple`, ikon `receipt_long` lime, label RekapTF, headline "Catat pemasukan usaha lebih rapi", body penyimpanan catatan, dua baris keunggulan, CTA "Lanjutkan dengan Google", footnote privasi | Hero `Ink` radius 32 dp dengan garis lime, label RekapTF lime, headline, dan body; panel keunggulan `InfoSurface`; CTA pill **Masuk dengan Google** dengan catatan akun baru. Tidak ada ikon baru atau footnote privasi. | **Diterapkan.** Label CTA wajib "Masuk dengan Google", bukan "Lanjutkan dengan Google"; satu aksi masuk saja. Baris keunggulan menjadi konten pendukung; **link Kebijakan privasi tidak menjadi halaman baru** (`REQUIREMENTS.md`). |
| `masuk_memproses` | Layar penuh spinner, "Menyiapkan sesi Anda…", "Mohon tunggu sebentar…", tombol "Lanjut ke Beranda" | State loading penuh: spinner dalam lingkaran, "Menyiapkan sesi Anda…", body verifikasi; tanpa tombol advance. Hanya tampil saat `busy` dan tidak ada `linkPrompt`. | **State, bukan route.** Tidak ada tombol "Lanjut ke Beranda": `DESIGN_CONFLICTS.md` melarang advance manual; navigasi ditentukan hasil autentikasi aktual. Penautan akun lama tetap memakai panel tautan dengan progress dan kontrol nonaktif. |
| `masuk_gagal_masuk` | Header "Masuk akun" + Back, ikon error, "Gagal masuk dengan Google", body, "Coba lagi", "Kembali" | Hero + keunggulan + panel error `DangerSurface` berjudul "Gagal masuk dengan Google"; CTA Google yang sama menjadi jalur coba lagi. Pembatalan tidak menampilkan error; error penautan tetap di panel tautan. | **State error, bukan layar baru.** Tidak ada Back karena Masuk adalah root. Judul error tidak dipakai untuk peringatan keluar akun. Jangan menampilkan error untuk pembatalan. |
| `masuk_pilih_akun_google` | Layar kustom "Pilih akun" dengan daftar akun, "Gunakan akun lain", "Batal" | Pemilih akun Google sistem via `GoogleSignIn.requestIdToken`; tidak diubah. | **System reference, bukan UI kustom.** Tidak ada route/layar Compose untuk picker; `DESIGN_CONFLICTS.md` menetapkan picker Google sebagai kontrak sistem. |
| `sesi_berakhir` | Ikon `lock_clock`, "Sesi Anda telah berakhir", body keamanan, "Masuk kembali dengan Google" | State khusus di layar Masuk: panel `InfoSurface` dengan garis lime, "Sesi Anda telah berakhir", body keamanan, dan satu CTA Google. `sessionExpired()` dan `error_session_expired` tidak diubah; tidak ada route khusus. Bila Google belum dikonfigurasi, catatan `google_not_configured` tetap tampil meskipun catatan akun biasa disembunyikan. | **State sesi berakhir di layar Masuk**, bukan route baru. Ikon tidak ditambahkan; satu CTA Google dipertahankan. Tombol tetap nonaktif bila Google belum dikonfigurasi, dengan alasan yang terlihat. |

**Batas Masuk:** tidak ada onboarding, tidak ada halaman privasi, tidak ada pemilih akun kustom, dan tidak ada advance manual. `masuk_utama`/`masuk_memproses`/`masuk_gagal_masuk`/`sesi_berakhir` adalah state dari alur yang sama; hanya `masuk_pilih_akun_google` yang merupakan layar sistem.

### 9.1 Implementasi dan verifikasi diff Masuk

- **Patch:** `docs/frontend-design/I4_MASUK_STITCH.patch`, 28.915 byte, SHA-256 `B267ECCD53D0707CEC851A9999B9A8D1770AD9641277585B0537C7AFEA00FDB6`; 5 berkas, 373 baris ditambah dan 102 dihapus. `git apply --check -R` exit 0; forward apply ke snapshot pre menghasilkan 5/5 berkas byte-identik dengan worktree.
- **Koreksi review:** parameter `showNote` diganti `showAccountNote`; catatan `google_not_configured` selalu tampil bila Google belum dikonfigurasi, termasuk pada state sesi berakhir dengan `showAccountNote = false`. Tombol tetap `enabled && configured`, sehingga tetap nonaktif pada kondisi tersebut; catatan akun biasa tetap boleh disembunyikan.
- **Berkas:** `AccountScreen.kt` (hero, keunggulan, loading, error, sesi berakhir, panel tautan dengan guard `busy`), `GoogleAccess.kt` (CTA pill dan catatan tengah; alasan tombol nonaktif; pemetaan galat tak terduga), `RekapTheme.kt` (token `RekapShape.Hero` 32 dp), `google_strings.xml` (11 string Masuk baru; dua string lama dihapus), dan `design_v2_strings.xml` (string `auth_brand_note` yang tidak lagi dipakai dihapus).
- **Perilaku:** state normal menampilkan hero, keunggulan, error inline bila ada, dan satu CTA Google; state loading hanya saat `busy` tanpa `linkPrompt`; penautan akun lama tetap memakai panel tautan dengan progress dan kontrol nonaktif; state error memakai CTA yang sama untuk coba lagi; state sesi berakhir memakai `error_session_expired` yang sudah ada, bukan route baru, dan tetap menampilkan alasan bila Google belum dikonfigurasi. Pemilih akun tetap sistem, pembatalan tidak menjadi error, ketukan ganda dijaga `googleRequesting`/`busy`, dan navigasi ke Beranda tetap mengikuti `businessName` hasil autentikasi.
- **Pemeriksaan statis:** 11 berkas `values/*.xml` parse, 298 nama string tanpa duplikat; 23 referensi `R.string` di `AccountScreen.kt` dan 6 di `GoogleAccess.kt` semuanya ada; 0 referensi ke `account_continue_title`, `account_continue_note`, `auth_brand_note`, atau `showNote`; 0 copy terlarang (`Lanjutkan dengan Google`, `Lanjut ke Beranda`, `Kebijakan privasi`); `git diff --check` exit 0. Tidak ada perubahan route, kontrak API, backend, layout Beranda, font, atau ikon baru.
- **QA runtime:** APK gabungan (SHA-256 `F0BD69DC…4574703`) dipasang di `M1906G7G` dan diuji 6-7 Desember 2026. Normal, loading, gagal, sesi berakhir, penautan (kata sandi salah dan benar), pembatalan picker, dan ketukan ganda diuji; rincian di §9.2.
- **Belum diuji:** catatan `google_not_configured` pada runtime (butuh build tanpa client ID Google; baru diperiksa statis), TalkBack, keyboard/rotasi, backend produksi, serta review independen atas runtime APK. Bukti visual tersedia di `qa-preview/i4-qa-*.png`.

### 9.2 Hasil QA APK Masuk (6-7 Desember 2026)

Lingkungan sama dengan §8.6: `M1906G7G`, Android 13/API 33, APK gabungan `F0BD69DC…4574703`, backend demo Go + proxy uji lokal, akun Google `shahkyputra2@gmail.com`.

| Skenario | Hasil | Bukti / catatan |
|---|---|---|
| Normal | **Lulus** | CTA "Masuk dengan Google" membuka pemilih akun Google sistem; memilih akun membuka Beranda "Usaha Uji". Tidak ada pemilih akun Compose kustom. `i4-qa-normal.png`, `i4-qa-picker.png`, `i4-qa-afterlogin.png` |
| Loading | **Lulus** | Proxy uji menunda `/v1/auth/google` 8 detik; tampil "Menyiapkan sesi Anda…", spinner, tanpa tombol "Lanjut ke Beranda"; sesudah respons masuk Beranda. `i4-qa-loading.png` |
| Gagal | **Lulus** | Proxy dihentikan sebelum percobaan; panel "Gagal masuk dengan Google" + pesan koneksi API tampil, CTA Google yang sama dipakai untuk coba lagi. `i4-qa-failed.png` |
| Sesi berakhir | **Lulus** | Backend demo di-restart sehingga token lama ditolak; membuka Transaksi memicu 401 dan state "Sesi Anda telah berakhir" dengan satu CTA Google, bukan route baru. `i4-qa-session-expired.png` |
| Penautan akun | **Lulus** | Akun email/password lama didaftarkan di backend demo; Google memunculkan "Tautkan akun Google". Kata sandi salah menampilkan "Kata sandi RekapTF salah…"; kata sandi benar menautkan dan membuka Beranda "Usaha Lama". `i4-qa-link-wrong.png` (panel + error), `i4-qa-link-success.png` |
| Pembatalan picker | **Lulus** | Back dari pemilih Google kembali ke Masuk; CTA tetap aktif dan tidak ada pesan error. |
| Ketukan ganda | **Lulus** | Dua ketukan cepat pada CTA hanya membuka satu activity pemilih; Back kembali ke Masuk. `i4-qa-doubletap.png` |
| `google_not_configured` | **Tidak diuji runtime** | Jalur catatan dan tombol nonaktif sudah diperiksa statis dan lulus review; membuktikannya di perangkat membutuhkan build tanpa client ID Google, yang tidak dipakai pada APK QA ini. |
| TalkBack | **Tidak diuji** | Belum ada uji fokus/suara pada layar Masuk. |

**Catatan harness:** proxy uji hanya menambahkan `businessName` untuk identitas Google baru dan menunda respons saat menangkap loading; tidak ada perubahan aplikasi. Backend adalah demo Go berbasis memori, sehingga akun dan sesi hilang saat restart. Penautan memakai akun email/password lama yang dibuat langsung di backend demo. Pemilih Google dan pertukaran token nyata berjalan, tetapi backend produksi, JWKS produksi, keyboard/rotasi, serta review independen runtime belum diuji.

**Status Masuk:** **lulus dengan batas** untuk state normal, loading, gagal, sesi berakhir, penautan, pembatalan picker, dan ketukan ganda; belum lulus penuh karena `google_not_configured`, TalkBack, keyboard/rotasi, backend produksi, dan review runtime independen masih terbuka.

## 10. Peta konversi Stitch: Beranda

Frame acuan: `beranda_default`, `transaksi_kosong`, `draf_kosong`, `tambah_pemasukan_floating_menu`; implementasi aktual sebelum konversi: `HomeScreen.kt` fungsi `HomeScreen`/`MonthlySummary`/`DraftsPanel`, `DesignComponents.kt` `HeroSummary`/`CompositionTile`, dan wiring `AppNavigation.kt`. Konversi Beranda diterapkan 8 Desember 2026 sebagai diff terpisah `I5_BERANDA_STITCH.patch` (6 berkas, 166 baris ditambah, 65 dihapus). Perubahan dibatasi pada Beranda dan komponen visual yang diperlukan; route, API, backend, Data dan akun, Draf, Transaksi, Rekap, dan SRS tidak diubah.

### 10.1 Struktur Beranda

| Bagian Stitch `beranda_default` | Aktual | Peta konversi / status |
|---|---|---|
| Header: logo, RekapTF, nama usaha "Toko Nusa", ikon akun | `HomeHeader` di `HomeScreen.kt`: "RekapTF" kecil, nama usaha sebagai judul, tombol teks "Data dan akun" | **Diterapkan.** Nama usaha menjadi heading; tombol "Data dan akun" tetap satu tujuan. Tidak ada logo/ikon baru; deviasi visual dicatat di §10.4. |
| Hero "Pemasukan bulan ini", rentang tanggal, Rp1.250.000, "5 transaksi terkonfirmasi", info "Draf belum dihitung", "Lihat rekap" | `MonthlySummary` + `HeroSummary`: caption "Pemasukan bulan ini", chip rentang dari `Recap.range`, nominal, "N transaksi terkonfirmasi", footnote "Draf belum dihitung", aksi pill "Lihat rekap" | **Diterapkan.** Total dan jumlah dari `Recap` akun aktif; nominal putih; kartu memakai `RekapShape.Hero` 32 dp. Aksi tetap ke tab Rekap. |
| "Dompet usaha": tiga kartu horizontal Kas Tunai/Rekening Usaha/E-wallet + "Kelola dompet" | Tidak ada di Beranda; `HomeData` hanya berisi rekap, kategori, draf, dan transaksi terbaru. `CompositionTile` (maks. 2) tetap ditampilkan | **Tidak termasuk irisan ini.** Dompet Usaha masuk irisan UC-10 dan menunggu integrasi nyata; jangan menambahkan data/komponen dompet di Beranda. |
| "Draf perlu ditinjau": dua baris draf + "Buka draf" | `DraftsPanel`: `SectionHeader` "Draf perlu ditinjau" + aksi "Buka draf", lalu `InfoPanel` jumlah "N draf belum masuk rekap" + "Draf belum dihitung", hanya bila `pending > 0` | **Diterapkan ringkas.** Ringkasan jumlah + tautan ke tab Draf; daftar rinci per draf belum ditampilkan. Empty state Draf tetap dipertahankan sampai halaman Draf mendapat irisan sendiri. |
| "Transaksi terbaru": tiga baris + "Lihat semua" | `RecentTransactions`: `SectionHeader` "Transaksi terbaru" + "Lihat semua"; maks. 3 `IncomeCard` dari `recap.items` akun aktif | **Diterapkan secara semantik.** Baris tetap memakai `IncomeCard`/`LedgerRow` datar, bukan kartu kontainer Stitch; detail memakai route yang sudah ada. |
| Bottom bar terang, pil aktif, `+` lime | Bottom bar gelap `inverseSurface`, empat `NavigationBarItem`, `+` 48 dp lime di tengah | **Keputusan Lead dipertahankan:** bar gelap tidak diubah pada konversi Beranda. |
| Floating menu "Tambah pemasukan" 2 kolom + `+` berputar 45° | `AddIncomeSheet` berupa `ModalBottomSheet`, judul + dua opsi; `+` tetap glyph, belum berputar | **Keputusan Lead dipertahankan:** `ModalBottomSheet` tidak diubah; overlay anchored dan rotasi `+` di luar irisan Beranda. |

### 10.2 Overlay `tambah_pemasukan_floating_menu`

Stitch memakai kartu melayang ber-radius 28 dp di atas bottom nav, dengan dua pilihan berikon `document_scanner`/`edit_note`, judul "Tambah pemasukan", dan scrim. Aktual memakai `ModalBottomSheet` dengan judul dan dua opsi. **Tidak diubah pada irisan Beranda.** Jika nanti disetujui, ikon/deskripsi dua opsi dapat ditambahkan tanpa mengubah rute atau guard. Scrim/Back sudah ditangani sheet.

### 10.3 Empty state dan konflik CTA

| Frame | Copy Stitch | Aktual | Status |
|---|---|---|---|
| `transaksi_kosong` | "Belum ada transaksi" / "Gunakan tombol + untuk mencatat pemasukan." / tanpa CTA | `IncomeScreens.kt`: "Belum ada pemasukan terkonfirmasi." / "Belum ada transaksi pada filter ini" / tanpa CTA | **Tidak diubah pada irisan Beranda.** Arah sama: tanpa CTA. |
| `draf_kosong` | "Belum ada draf" / "Gunakan tombol + untuk mengunggah bukti pemasukan." / tanpa CTA | `IncomeScreens.kt`: "Belum ada draf bukti." / "Draf dibuat dari satu bukti transfer yang diproses." + CTA "Pilih bukti dari galeri" | **Dipertahankan** sampai halaman Draf mendapat irisan konversi sendiri. |
| Beranda kosong (tidak ada frame khusus; `beranda_default` berisi data) | Tidak ada CTA di frame | `RecentTransactions`: "Belum ada pemasukan bulan ini" / "Gunakan tombol + untuk mencatat pemasukan." / tanpa CTA | **Diterapkan.** CTA unggah duplikat dihapus; petunjuk mengarah ke tombol `+` global. `home_add_evidence` dihapus karena tidak lagi dipakai. |

**Kesimpulan Beranda:** konversi visual dan state Beranda diterapkan pada irisan ini. Gap yang tersisa: kartu Dompet Usaha (UC-10), daftar draf rinci, bar bawah terang/overlay anchored Stitch, dan baris transaksi berbentuk kartu. QA runtime APK belum dijalankan; checklist ada di §10.5.

### 10.4 Implementasi dan verifikasi diff Beranda

- **Patch:** `docs/frontend-design/I5_BERANDA_STITCH.patch`, 17.609 byte, SHA-256 `7014E58D54A88E049E221D1E7E0AE1CFEBD917C7D937D56AD044EC9F7FE42601`; 6 berkas, 166 baris ditambah dan 65 dihapus. `git apply --check -R` exit 0; forward apply ke worktree baseline `1c5ab2a` (stash create pre-edit) dengan `core.autocrlf=false` menghasilkan 6/6 berkas byte-identik dengan worktree. **Patch dibekukan 8 Desember 2026 atas instruksi Lead; jangan regenerasi patch atau mengubah 6 berkas sampai QA Beranda selesai.**
- **Berkas:** `HomeScreen.kt` (header, urutan ringkasan → komposisi → draf → transaksi, chip rentang, footnote, ringkasan draf, empty state tanpa CTA, hapus parameter `onEvidence`), `DesignComponents.kt` (`HeroSummary` menerima `meta`/`amountColor`/`shape`, footer footnote + pill aksi; komentar `EmptyState`), `AppNavigation.kt` (hapus argumen `onEvidence` pada `HomeScreen`), `design_v2_strings.xml` (copy Beranda baru; `home_add_evidence` dihapus), `design_shell_strings.xml` (caption ringkasan), dan `strings.xml` (label "Lihat rekap"/"Draf perlu ditinjau").
- **Perilaku:** `loadHome` tidak berubah; total/jumlah tetap dari `repository.recap(Period.MONTH.range())`, `CompositionTile` dan draf dari data akun aktif. `onDrafts`, `onRecap`, `onTransactions`, `onOpenIncome`, dan `onManage` tetap memakai tujuan lama. `openEvidence` tetap dipakai sheet `+`; tidak ada route/API/backend baru. Empty state Beranda tidak lagi memuat CTA unggah.
- **Pemeriksaan statis:** `git diff --check` exit 0; 11 berkas `values/*.xml` parse, 301 nama string tanpa duplikat; seluruh referensi `R.string` baru ada; 0 referensi `home_add_evidence`; 0 parameter `onEvidence` pada `HomeScreen`; patch hanya memuat 6 berkas. Tidak ada Gradle/APK yang dijalankan agent.
- **Deviasi dari Stitch:** (1) tidak ada logo/ikon akun dan Material Symbols; header memakai teks "Data dan akun" dan ikut menggulir, tidak sticky; (2) tidak ada kartu Dompet Usaha (UC-10), sehingga `CompositionTile` tetap mengisi slot setelah ringkasan; (3) draf hanya ringkasan jumlah, bukan dua baris rinci; (4) transaksi terbaru tetap baris buku besar datar; (5) bottom bar gelap dan `ModalBottomSheet` dipertahankan; (6) chip rentang memakai format `d MMM yyyy` dari data (`1 Des 2026 – 31 Des 2026`), bukan format ringkas Stitch; (7) teks sekunder hero (caption, supporting, footnote) memakai `inverseOnSurface` tema, bukan lavender `#D5CEE8` Stitch.
- **Review independen:** `PASS WITH LIMITS` untuk patch dan source Beranda (reviewer read-only). Catatan reviewer: judul "Transaksi terbaru" tidak tampil saat loading/error karena `RecentTransactions` kembali lebih awal; bukan regresi fungsional, amati pada QA visual. QA runtime tetap belum dijalankan.
- **Belum diuji:** build/APK, seluruh state runtime, TalkBack, 360 dp, dan pergantian akun pada APK baru. SRS v0.17 tetap terkunci.

### 10.5 Checklist QA Beranda

APK uji: `app/build/outputs/apk/debug/app-debug.apk`, 58.317.218 byte, SHA-256 `3EA3945F5D3E6955885F97F0B78C97D59F39F9FFCEC9F8EB4600C74AC55C6A3D` (hash hasil pull ulang dari perangkat identik), build 8 Desember 2026 21:48:23, terpasang 9 Desember 2026 12:53:30 pada `M1906G7G` (Android 13/API 33, 1080×2340, 440 dpi). Backend demo Go `127.0.0.1:8081` melalui proxy `127.0.0.1:8080` dan `adb reverse tcp:8080 tcp:8080`; akun Google `shahkyputra2@gmail.com`, usaha "Usaha Uji". Bukti yang memuat email pribadi (pemilih Google dan dialog penautan) dihapus dan tidak diserahkan.

**Resep data uji:** dua kategori (`Penjualan`, `Jasa`); tiga transaksi terkonfirmasi Desember 2026: 2 Des Rp150.000 (Penjualan), 5 Des Rp250.000 (Jasa), 8 Des Rp100.000 (Penjualan) — total Rp500.000. Dua draf masing-masing Rp125.000 bertanggal 22 November dan 9 Desember 2026; draf 9 Desember berada di dalam rentang sehingga total Rp500.000/3 transaksi membuktikan draf tidak dihitung.

**Catatan review:** saat loading/error, judul "Transaksi terbaru" tidak tampil karena `RecentTransactions` kembali lebih awal. Terkonfirmasi pada runtime; bukan regresi fungsional dan tidak menghalangi, tetapi ruang kosong di bawah indikator progres terasa cukup besar. Tidak ada perubahan source selama QA.

**Kelompok pelaporan Lead (8 Des 2026):** (1) Beranda kosong, loading, gagal, dan retry — termasuk apakah hilangnya judul "Transaksi terbaru" membingungkan; (2) Beranda berisi data — total, jumlah, rentang, komposisi, dan draf tidak menambah total; (3) pergantian dua akun; (4) navigasi/tautan, kedua jalur `+`, `HeroSummary` bersama di Rekap, dan 360 dp; (5) hasil per skenario dengan identitas/hash APK, perangkat, hasil aktual, dan screenshot `i5-qa-*`. Skenario yang belum dijalankan ditandai **belum diuji**.

| # | Skenario | Kriteria lulus | Status |
|---|---|---|---|
| 1 | Loading | Buka Beranda saat respons ringkasan ditunda; indikator progres tampil, tidak ada data lama/placeholder palsu | **Lulus** — `i5-qa-04-loading`: header + progres, tanpa data lama; judul "Transaksi terbaru" tidak tampil (catatan UX). |
| 2 | Error dan retry | Hentikan backend/proxy lalu buka Beranda; panel "Ringkasan pemasukan gagal dimuat." tampil; ketuk "Coba lagi" setelah layanan pulih memuat data | **Lulus** — `i5-qa-05-error` + `i5-qa-06-retry-ok`: panel dan "Coba lagi" tampil; data pulih setelah proxy hidup. |
| 3 | Kosong | Akun tanpa transaksi/draf; tampil "Belum ada pemasukan bulan ini" + "Gunakan tombol + untuk mencatat pemasukan.", tanpa CTA unggah | **Lulus** — `i5-qa-03-empty`: rentang, Rp 0, "0 transaksi terkonfirmasi", "Draf belum dihitung", tanpa CTA unggah. |
| 4 | Berisi data | Minimal 3 transaksi terkonfirmasi pada 2 kategori dan ≥1 draf; chip rentang, total, "N transaksi terkonfirmasi", `CompositionTile`, ringkasan draf, dan transaksi terbaru tampil | **Lulus** — `i5-qa-07-data`, `i5-qa-08-recent`, `i5-qa-23-draf-des-beranda`: 3 transaksi, 2 kategori (50%/50%), 2 draf. |
| 5 | Draf tidak masuk total | Total Beranda sama dengan jumlah transaksi terkonfirmasi; nominal draf hanya tampil sebagai ringkasan dan tidak menambah total/jumlah | **Lulus** — `i5-qa-23`: total tetap Rp 500.000/3 transaksi dengan draf 9 Des di dalam rentang; `i5-qa-24` menunjukkan draf 9 Des berstatus "Belum masuk rekap". |
| 6 | Ganti akun | Keluar, masuk dengan akun lain; nama usaha, total, transaksi, draf, dan kategori akun lama tidak tampil | **Belum diuji (sebagian)** — hanya satu akun Google di perangkat. Keluar (`i5-qa-20-signed-out`) lalu masuk akun yang sama (`i5-qa-21-signin-again`) memuat ulang data tanpa sisa; perpindahan ke akun berbeda belum dapat diuji. |
| 7 | Detail transaksi | Ketuk transaksi terbaru → detail; Back kembali ke Beranda dengan data yang benar | **Lulus** — `i5-qa-14-detail-from-beranda` (dan `i5-qa-13-detail` dari Transaksi); Back kembali ke layar asal. |
| 8 | Tombol `+` | Dari Beranda, `+` > Unggah bukti/Catat manual; Back kembali ke Beranda; ketukan ganda hanya membuka satu tujuan | **Lulus** — `i5-qa-15-plus-sheet`, `i5-qa-16-evidence`, `i5-qa-17-manual`; Back ke Beranda pada kedua jalur. Ketukan ganda pada `+` dan opsi Unggah bukti diuji ulang: satu sheet, satu layar Evidence. |
| 9 | Tautan | "Data dan akun", "Lihat rekap", "Buka draf", dan "Lihat semua" membuka tujuan yang benar; Back kembali ke Beranda | **Lulus** — `i5-qa-09-data-akun`, `i5-qa-10-rekap`, `i5-qa-11-draf`, `i5-qa-12-transaksi`; Back ke Beranda masing-masing. `i5-qa-24` memastikan tab Draf root juga terbuka. |
| 10 | Layout dan aksesibilitas | 360 dp tidak terpotong; TalkBack membaca nama usaha, nominal, jumlah, footnote, ringkasan draf, dan aksi | **Lulus sebagian** — 360 dp (`i5-qa-18-360dp`), font 1.3 (`i5-qa-19-fontscale`), dan Rekap 360 dp (`i5-qa-22-rekap-360dp`) tanpa terpotong; **TalkBack belum diuji** karena service terpasang tetapi tidak aktif. |

**Status Beranda:** QA runtime APK 8 Desember 2026 **selesai** — 8 skenario lulus penuh, 1 lulus sebagian (layout 360 dp/font lulus; TalkBack belum diuji), dan 1 **belum diuji** (ganti akun berbeda). Patch tetap beku dan tidak ada perubahan source selama QA. Bukti `i5-qa-03` sampai `i5-qa-24` di `docs/frontend-design/qa-preview/`; `i5-qa-20-signed-out` dan `i5-qa-21-signin-again` adalah bukti keluar/masuk akun yang sama, bukan pergantian akun.

**Temuan runtime (bukan blocker):**

- **T1 — Judul "Transaksi terbaru" hilang saat loading/error.** Reproduksi: buka Beranda saat `/v1/recap` ditunda 8 detik (proxy delay) atau saat proxy dimatikan. Expected: struktur Beranda tetap terbaca, setidaknya judul bagian atau skeleton muncul. Actual: hanya header + indikator progres (loading) atau panel error (gagal); judul "Transaksi terbaru" tidak tampil karena `RecentTransactions` kembali lebih awal. Dampak: kosmetik/UX, bukan regresi fungsional; tidak menghalangi QA. Bukti: `i5-qa-04-loading`, `i5-qa-05-error`.
- **T2 — Back pada tab Draf.** Reproduksi: dari Beranda ketuk tab Draf. Expected menurut frame Stitch: header tab tanpa Back, dengan logo/nama usaha/ikon akun. Actual: `ScreenBar` menampilkan "Kembali" karena `IncomeListRoute` dipakai sebagai rute yang di-push. Dampak: beda visual, bukan bug fungsional; keputusan ditunda ke §12.
- Tidak ada crash/ANR yang teramati selama sesi QA. Temuan yang membutuhkan akun Google kedua dan TalkBack dicatat sebagai **belum diuji**, bukan lulus.

## 11. Batas serah terima

- HEAD tetap `da4aa37`; tidak ada commit/push. Branch `develop-rekaptf`; worktree `rekap-utama`.
- Patch I3 `I3_NAVIGATION.patch` (`2BC605F9…2419AA6`) adalah baseline historis; patch cleanup `I3_CTA_CLEANUP.patch` (`9BE1AAC4…259BD7`) adalah diff cleanup yang dibekukan; patch Masuk `I4_MASUK_STITCH.patch` (`B267ECCD…EA00FDB6`) adalah diff konversi terpisah setelah koreksi catatan; patch Beranda `I5_BERANDA_STITCH.patch` (`7014E58D…42601`) adalah diff konversi Beranda terpisah.
- Reviewer independen memberi `PASS WITH LIMITS` untuk I3 final, patch/source cleanup, I4 Masuk sebelum koreksi, dan koreksi `google_not_configured` setelah review ulang. Reviewer read-only untuk Beranda juga memberi `PASS WITH LIMITS` pada patch/source `I5_BERANDA_STITCH.patch` (hash `7014E58D…42601`); verdict itu belum mencakup runtime APK.
- **APK QA Beranda:** 58.317.218 byte, SHA-256 `3EA3945F5D3E6955885F97F0B78C97D59F39F9FFCEC9F8EB4600C74AC55C6A3D`, build 8 Desember 2026 21:48:23, terpasang 9 Desember 2026 12:53:30 di `M1906G7G` (Android 13/API 33, 1080×2340, 440 dpi); hash hasil pull ulang dari perangkat identik. APK ini dipakai untuk seluruh bukti `i5-qa-*`.
- **Beranda: QA runtime selesai dengan batas.** Delapan skenario lulus penuh (loading, error/retry, kosong, data, draf tidak masuk total, detail, `+`, tautan); ganti akun **belum diuji** karena hanya satu akun Google; layout 360 dp/font lulus tetapi **TalkBack belum diuji** karena service tidak aktif. Catatan: judul "Transaksi terbaru" tidak tampil saat loading/error (bukan regresi). `git diff --check` exit 0 dan reverse apply patch Beranda exit 0 selama QA; patch tetap beku, tidak ada perubahan source.
- **Bukti:** `docs/frontend-design/qa-preview/i5-qa-03` sampai `i5-qa-24` (PNG + XML). Bukti berisi email pribadi dihapus. Bukti kunci: `i5-qa-03-empty`, `04-loading`, `05-error`, `06-retry-ok`, `07-data`, `08-recent`, `23-draf-des-beranda`, `24-draf-des-list`.
- **Draf: implementasi selesai, build pending.** Inspeksi frame dan peta gap ada di §12; implementasi Compose, patch terpisah, dan deviasi ada di §13. Patch `docs/frontend-design/I6_DRAF_STITCH.patch` (SHA-256 `04BE7F44…5BF729`) mencakup 4 berkas source/resource dan belum dibangun menjadi APK. Tidak ada commit/push.
- **I4 Masuk: lulus dengan batas** untuk normal, loading, gagal, sesi berakhir, penautan (salah dan benar), pembatalan picker, dan ketukan ganda. Terbuka: `google_not_configured` runtime, TalkBack, keyboard/rotasi, backend produksi, dan review independen runtime.
- **I3 cleanup: lulus dengan batas** untuk tiga halaman tanpa CTA utama, empty-state CTA, kedua jalur `+` dari Beranda/Transaksi, Back ke tab asal, ketukan ganda, tab/filter setelah sheet, dan 360 dp. Terbuka: N9 dengan data, N12–N14, N18 TalkBack, dan APK cleanup murni tanpa I4.
- Baseline I3 sebelum cleanup tetap dicatat: **16 lulus, 1 terbatas, 4 belum diuji** (N15b termasuk lulus; N9 terbatas; N12/N13/N14/N18 belum). APK historis I4/I3: 59.309.248 byte, SHA-256 `F0BD69DC…4574703`, build 6 Desember 2026 23:25:00; bukan APK Beranda.
- Bukti visual I3/I4 tetap di `docs/frontend-design/qa-preview/` dengan awalan `i3-qa-`/`i4-qa-`; screenshot I3 lama yang masih menampilkan CTA utama tidak dipakai sebagai bukti cleanup.
- Peta Masuk/Beranda mencatat implementasi Masuk, hasil QA Masuk/cleanup, konversi dan QA Beranda, serta rencana Draf. Keputusan empty-state Beranda tetap: Beranda tanpa CTA unggah; empty state Draf dipertahankan sampai irisan Draf dan akan ditinjau di §12. Gap dompet, daftar draf rinci, privasi, pergantian akun, dan TalkBack tetap dicatat.
- SRS v0.17 tetap terkunci; tidak ada commit/push sampai ada arahan.

## 12. Peta konversi Stitch: Draf (inspeksi)

Frame acuan di `jetpack-design/RekapTF_Builder_Handoff/design/stitch`: `draf_semua`, `draf_perlu_ditinjau`, `draf_kosong`, `draf_pencarian_kosong`, `draf_memuat`, dan `draf_gagal_memuat`. Implementasi sebelum perubahan: `IncomeScreens.kt` `IncomeListRoute(drafts = true)`, `IncomeCard`, dan `FilterSummary`; wiring `WorkNavigation.kt` (`DraftsPath`) dan tab `RootTab.EvidenceTab` di `AppNavigation.kt`. Inspeksi 9 Desember 2026. **Implementasi dikerjakan 9 Desember 2026** sebagai layar Compose terpisah; tabel gap di bawah dipertahankan sebagai catatan sebelum implementasi, sedangkan hasil, pemetaan frame, dan deviasinya ada di §13. Bukti runtime keadaan lama: `i5-qa-11-draf` (dibuka dari Beranda) dan `i5-qa-24-draf-des-list` (tab Draf).

### 12.1 Hierarki dan state

| Bagian frame Stitch | Aktual | Gap dan keputusan |
|---|---|---|
| Header: logo, "RekapTF", nama usaha "Toko Nusa", ikon akun; tanpa tombol Back | `ScreenBar` dengan "Kembali" + "RekapTF", lalu `PageTitle` "Draf bukti"; nama usaha/ikon akun tidak ada | **Gap.** Tab Draf root tetap menampilkan "Kembali" karena `IncomeListRoute` selalu memakai `ScreenBar`; frame Stitch tidak. Perlu keputusan Lead: pertahankan Back (konsisten dengan rute yang di-push) atau sembunyikan saat Draf menjadi tab root. Menambah nama usaha/ikon akun memperluas header bersama. |
| Judul halaman "Draf" | "Draf bukti" | **Gap copy.** Ubah ke "Draf" bila disetujui; Transaksi memakai `design_income_title` terpisah sehingga aman. |
| Pencarian berupa pill berikon, langsung memfilter | `LabeledInput` + tombol "Cari" dan "Hapus filter" di baris terpisah | **Gap visual/interaksi.** Stitch lebih ringkas; mempertahankan tombol Cari lebih eksplisit untuk TalkBack. Perubahan harus tetap mempertahankan aksi "Hapus filter" dan IME Search. |
| Chip "Perlu ditinjau (2)" lebih dulu, lalu "Semua (3)" | Chip "Semua" lalu "Perlu diperiksa"; tanpa jumlah | **Gap copy, urutan, dan hitungan.** `entries` sudah tersedia untuk menghitung jumlah; label "Perlu diperiksa" perlu diputuskan apakah diganti "Perlu ditinjau". Urutan default Stitch adalah Perlu ditinjau, sedangkan aktual default Semua. |
| Banner info di `draf_perlu_ditinjau`: "Draf belum dihitung dalam total pemasukan sampai Anda meninjau dan mengonfirmasinya." | Tidak ada banner di daftar; footnote hanya di Beranda | **Gap.** Banner dapat ditampilkan saat filter Perlu ditinjau (atau selalu) tanpa data baru. |
| Tanpa kartu ringkasan total | `FilterSummary` "Total hasil filter" + "Jumlah" di atas daftar; label jumlah memakai "%1$d transaksi" sehingga draf disebut "transaksi" | **Gap.** Stitch tidak memakai ringkasan. Keputusan: hapus untuk Draf atau pertahankan sebagai utilitas; bila dipertahankan, ganti label menjadi "draf". Jangan mengubah ringkasan Transaksi tanpa review. |
| Baris 80 dp: thumbnail bukti, badge kategori "Bukti Livin'", nama pembayar, tanggal, chip status "Perlu ditinjau"/"Terkonfirmasi", nominal, chevron | `IncomeCard`/`LedgerRow` datar: nama pembayar, nominal, tanggal, status "Belum masuk rekap"/"Terkonfirmasi"; tanpa thumbnail, badge kategori, atau chevron; tanggal tampil dua kali (header grup + meta baris) | **Gap terbesar.** Thumbnail membutuhkan path gambar yang tidak ada di `Income` (backend terkunci) — catat di luar irisan kecuali ada data baru. Badge kategori membutuhkan nama kategori; `categoryId` ada tetapi daftar Draf belum memuat kategori. Row dipakai bersama Transaksi, jadi varian Draf harus opt-in; hapus tanggal berulang hanya untuk Draf atau lewat parameter. |
| Status baris "Perlu ditinjau" | "Belum masuk rekap" | **Gap copy.** Stitch memakai status yang sama dengan filter; aktual menekankan "belum masuk rekap". Perlu konsistensi istilah. |
| Empty state: "Belum ada draf" / "Gunakan tombol + untuk mengunggah bukti pemasukan." / tanpa CTA | "Belum ada draf bukti." / "Draf dibuat dari satu bukti transfer yang diproses." + CTA "Pilih bukti dari galeri" | **Keputusan Lead.** Keputusan sebelumnya mempertahankan CTA sampai irisan Draf; §12 ini adalah tempat meninjaunya. Bila `+` tetap jalur utama unggah, samakan dengan Stitch dan hapus CTA; bila CTA dipertahankan, jelaskan sebagai jalan pintas. |
| Pencarian kosong: "Draf tidak ditemukan" / "Coba gunakan kata kunci lain." | "Pencarian tidak menemukan data yang cocok." / "Ubah kata kunci atau hapus pencarian." | **Gap copy.** String sekarang dipakai bersama Transaksi; ubah kondisional untuk Draf atau tambah string baru. |
| Memuat: skeleton tiga baris + "Memuat daftar draf..." | `WorkFeedback` hanya menampilkan progres linier | **Gap visual.** Skeleton opsional; bila ditambahkan, buat khusus Draf agar Transaksi tidak berubah. |
| Gagal: ikon, "Gagal memuat draf", body, tombol "Coba lagi" | Teks error inline + tombol "Coba lagi" | **Gap visual.** Pesan masih memakai fallback `work_error_load`; panel khusus Draf dapat ditambahkan tanpa mengubah alur retry. |
| Bottom bar terang, FAB lime, badge jumlah draf di tab Draf | Bottom bar gelap, `+` tengah, sheet `ModalBottomSheet`; tanpa badge | **Keputusan Lead dipertahankan** untuk bar dan sheet. Badge jumlah adalah tambahan opsional; tidak diperlukan untuk konversi layout dan menyentuh `RootTabs`. |
| Baris diketuk → detail draf; filter tetap; Back kembali | Sama; sudah diverifikasi `i5-qa-11`/`i5-qa-24` | **Dipertahankan.** Jangan mengubah rute, `openIncome`, atau alur konfirmasi. |

### 12.2 Dampak ke Transaksi

`IncomeListRoute` dan `IncomeCard` dipakai bersama oleh Draf dan Transaksi. Semua perubahan judul, pencarian, chip, ringkasan, empty state, loading/error, atau baris harus dibatasi `drafts` (atau menjadi parameter opt-in) agar Transaksi tetap mempertahankan filter periode (`Period`, `RangeFields`, "Terapkan periode"), copy empty/search sendiri, dan ringkasan totalnya bila dipertahankan. Perubahan `ScreenBar`/header juga akan terlihat di Transaksi karena keduanya rute root; keputusan menyembunyikan Back harus mempertimbangkan kedua tab. `IncomeCard` adalah jalur detail yang sama; varian visual Draf tidak boleh mengubah perilaku klik, status konfirmasi, atau data yang dikirim ke editor.

### 12.3 Urutan implementasi yang diusulkan

1. Putuskan empat hal: Back di tab root, empty-state CTA vs `+`, ringkasan total Draf, dan cakupan baris (thumbnail/kategori).
2. Terapkan copy/judul/header, pencarian, chip berhitung, dan banner "belum dihitung" secara kondisional `drafts`.
3. Tambahkan state kosong/pencarian kosong/loading/gagal khusus Draf tanpa mengubah Transaksi.
4. Tambahkan varian baris Draf (badge sumber/kategori, status, chevron) bila data tersedia; thumbnail ditunda sampai ada path gambar.
5. Verifikasi: buka draf dari daftar, filter, Back, `+` unggah, 360 dp, font besar, dan TalkBack; pastikan Transaksi tidak berubah.
6. Kemas sebagai patch terpisah setelah Lead meninjau bukti Beranda; build tetap dijalankan pengguna, tanpa commit/push.

## 13. Implementasi konversi Stitch: Draf

Status 9 Desember 2026: **READY FOR REVIEW (build pending)**. Build Android dijalankan pengguna; agent tidak menjalankan Gradle, tidak memasang APK, dan tidak commit/push. Cakupan hanya UI Compose dan resource tampilan Draf. SRS v0.17, backend, endpoint, payload, repository, model data, DB, OCR/AI, serta perilaku Transaksi tidak berubah. Lima dari enam berkas Beranda beku (`HomeScreen.kt`, `DesignComponents.kt`, `design_v2_strings.xml`, `design_shell_strings.xml`, `strings.xml`) tetap byte-identik. `AppNavigation.kt` disentuh hanya pada FIX1 untuk memakai kembali callback `openAccount` (tanpa perubahan visual); patch Beranda `7014E58D…42601` tetap menjadi artefak yang tidak diregenerasi.

### 13.1 Berkas dan perubahan

| Berkas | Jenis | Perubahan |
|---|---|---|
| `app/src/main/java/id/ac/rekaptf/ui/income/DraftListScreen.kt` | baru | Layar Draf Stitch: `DraftHeader` (logo, RekapTF, nama usaha, ikon akun), `DraftSearchBar`, `DraftFilterTabs`, `DraftPendingNotice`, `DraftRow`, empty/search-empty/review-empty, loading banner + 3 skeleton, error + retry. Tanggal tampil per baris; `×` hanya saat kolom fokus; hitungan chip memakai data/cache. Ikon digambar dengan `Canvas`; `DraftFilter` dipindah ke sini sebagai `internal`. |
| `app/src/main/res/values/draf_strings.xml` | baru | 24 string Draf: judul, pencarian, chip berhitung/plain, banner, loading, error, empty, search-empty, review-empty, status, sumber, catatan nominal/tanggal, dan hapus pencarian. Tidak mengubah XML beku. |
| `app/src/main/java/id/ac/rekaptf/ui/income/IncomeScreens.kt` | diubah | `IncomeListRoute` menerima `businessName` dan `onManage` (mengganti `onAddEvidence`), lalu melakukan early return ke `DraftListScreen` saat `drafts == true`. Cabang Draf mati di jalur Transaksi dihapus; jalur Transaksi tetap memakai filter periode, `FilterSummary`, `IncomeCard`, dan copy lamanya. |
| `app/src/main/java/id/ac/rekaptf/navigation/WorkNavigation.kt` | diubah | Rute Draf mengumpulkan `account.state`, meneruskan nama usaha dan callback `onManageAccount`; rute Transaksi tetap memanggil `IncomeListRoute` tanpa parameter Draf. Alur batch/detail/Back tidak berubah. |
| `app/src/main/java/id/ac/rekaptf/navigation/AppNavigation.kt` | diubah (FIX1) | `openAccount` di-hoist dari header Beranda dan diteruskan ke `workRoutes`; hapus duplikasi string rute `data-account`. Tidak ada perubahan visual/perilaku pada Beranda. |

Patch dasar: `docs/frontend-design/I6_DRAF_STITCH.patch`, 50.902 byte, SHA-256 `04BE7F441032AAEB568F94BB770D1DF50E666DB12FED24E63672C7BEE85BF729`; 4 berkas, 997 baris ditambah, 79 dihapus. Patch dibuat terhadap baseline worktree **sebelum** perubahan Draf (I5 Beranda sudah ada, HEAD `da4aa37`), bukan terhadap HEAD, karena `IncomeScreens.kt`/`WorkNavigation.kt` memang sudah membawa perubahan pengguna sebelum irisan ini. `git apply --check -R` exit 0; forward apply ke salinan baseline dengan `core.autocrlf=false` menghasilkan 4/4 berkas byte-identik.

Patch tindak lanjut review Lead: `docs/frontend-design/I6_DRAF_STITCH_FIX.patch`, 18.402 byte, SHA-256 `49A1BFD9FB9059FB58CAC8B793B972071814BBA6B7799E38D7DEF0A48DB983F3`; 4 berkas, 99 baris ditambah, 77 dihapus; diterapkan **di atas** I6. Patch memuat `AppNavigation.kt`, `WorkNavigation.kt`, `DraftListScreen.kt`, dan `draf_strings.xml`. `git apply --check` pada baseline I6 exit 0; `git apply --check -R` pada worktree hasil FIX exit 0. Patch Beranda I5 tidak diregenerasi dan tetap dapat di-reverse (`git apply --check -R` exit 0); `AppNavigation.kt` menerima wiring FIX di luar hunk I5.

Hash source setelah FIX: `DraftListScreen.kt` `EBF255EF…DACBADC`, `IncomeScreens.kt` `8E3E9353…4BAB62F`, `WorkNavigation.kt` `2D237FB1…F18C44AE`, `AppNavigation.kt` `03916369…12DFE904`, `draf_strings.xml` `F4BFE1E7…71402015`.

### 13.2 Pemetaan frame ke source

| Frame Stitch | State di Compose | Sumber utama |
|---|---|---|
| `draf_semua` | Daftar semua draf + riwayat terkonfirmasi; chip `Semua (N)` hanya saat filter Semua dan tanpa query; tanpa banner | `DraftListScreen` (`filter == All`), `DraftList`, `DraftRow`, `draf_filter_all` |
| `draf_perlu_ditinjau` | Hanya status belum dikonfirmasi; chip `Perlu ditinjau (N)` aktif, `Semua` tanpa angka; banner tanpa angka tampil bila `pending > 0` | `DraftListScreen` (`filter == NeedsReview`), `DraftPendingNotice`, `draf_pending_notice` |
| `draf_kosong` | Tidak ada draf dan pencarian kosong; ikon dokumen, "Belum ada draf", tanpa CTA | `DraftCenteredState` + `draf_empty_title`/`draf_empty_body` |
| `draf_pencarian_kosong` | Pencarian aktif tetapi hasil kosong; ikon search-off, "Draf tidak ditemukan"; hitungan chip memakai cache pemuatan global terakhir, tanpa request tambahan | `DraftCenteredState` + `draf_search_empty_title`/`draf_search_empty_body` |
| `draf_memuat` | Loading/permintaan pertama; pencarian dan chip disembunyikan; banner "Memuat daftar draf..." + 3 skeleton | `DraftLoadingBanner`, `DraftSkeletons`, `draf_loading` |
| `draf_gagal_memuat` | Error; ikon alert dalam `errorContainer`, judul/body, pill lime "Coba lagi" memanggil `load` yang sama | `DraftErrorState`, `DraftRetryAction`, `draf_error_title`/`draf_error_body` |

State tambahan tanpa frame: filter `Perlu ditinjau` tanpa draf tertunda tetapi masih ada draf terkonfirmasi menampilkan "Tidak ada draf perlu ditinjau" / "Semua draf sudah dikonfirmasi." (`draf_review_empty_*`) agar tidak salah menyatakan daftar kosong.

### 13.3 Perilaku yang dipertahankan dan keputusan UI

- **Data nyata.** Jumlah chip, nominal, status, dan baris berasal dari `entries` hasil `repository.listIncome(drafts = true, query, null)`. Saat query aktif, hitungan chip memakai cache hasil pemuatan tanpa query terakhir; tidak ada nominal, thumbnail, kategori, atau hitungan Stitch yang disalin dan tidak ada request tambahan.
- **Pencarian.** IME Search dan ikon kaca pembesar sama-sama mengirim `input.trim()`; query tetap server-side seperti sebelumnya. Tombol `×` hanya tampil saat kolom fokus dan berisi teks, lalu menghapus input/query serta memuat ulang hanya bila ada query aktif; keyboard backspace tetap cara hapus. Empty search memakai copy khusus Draf; copy Transaksi tidak berubah.
- **Filter.** Default `Semua`; urutan chip mengikuti Stitch (`Perlu ditinjau` lebih dulu). Filter tetap lokal pada status `converted`, tanpa endpoint baru. Banner hanya muncul saat `Perlu ditinjau` dan jumlah tertunda > 0.
- **Baris.** Judul dari `Income.source` (`Livin’ by Mandiri` → "Bukti Livin’", `Manual` → "Catatan manual", sumber lain apa adanya); meta tanggal dengan catatan/pembayar bila ada, dipisah `•` (mis. "Nominal perlu diisi • 5 Des 2026"); chip `Perlu ditinjau` (error container bila data belum lengkap) atau `Terkonfirmasi`; nominal hanya bila > 0; chevron; baris dapat dibuka.
- **Tanggal.** Tanggal tampil sekali per baris di meta, tanpa header grup, mengikuti `draf_semua`/`draf_perlu_ditinjau`.
- **Empty state.** CTA "Pilih bukti dari galeri" dihapus dari Draf sesuai frame; jalur unggah tetap tombol `+` global. Empty state Transaksi tidak berubah.
- **Navigasi.** Header Draf tidak menampilkan Back. Ikon akun memakai callback `openAccount` bersama dari `AppNavigation` (guard `currentDestination`), sehingga tidak ada duplikasi string rute. Detail draf, Back dari detail, alur batch → draf, dan system Back tetap seperti sebelumnya. Nama usaha diambil dari `AccountState.businessName`; bila belum termuat, header hanya menampilkan RekapTF.
- **Transaksi.** `IncomeListRoute(drafts = false)` tetap memakai `ScreenBar`, judul "Transaksi", pencarian, periode, `FilterSummary`, empty state, dan `IncomeCard` yang sama. Tidak ada perubahan visual/perilaku yang disengaja pada jalur ini.

### 13.4 Deviasi visual dan blok data

1. **Thumbnail bukti tidak tersedia.** `Income` tidak menyimpan path gambar dan backend terkunci. Baris memakai tile dokumen netral 48×56 dp; ini deviasi visual yang disengaja, bukan data palsu.
2. **Badge kategori tidak tersedia.** `categoryId` ada, tetapi daftar Draf tidak memuat nama kategori. Judul baris memakai pemetaan `source`; tidak ada permintaan kategori tambahan.
3. **Judul dokumen manual tidak tersedia.** Stitch menampilkan "Struk belanja", sedangkan model Draf hanya menyimpan `source` ("Manual") sehingga baris memakai "Catatan manual". Tidak ada field judul dokumen di UI saat ini.
4. **Font dan ikon resmi belum tersedia.** Paket handoff tidak memuat berkas Roboto Flex atau Material Symbols; proyek tidak punya `res/font`, dependency `material-icons`, atau aset simbol. Ikon tetap digambar `Canvas`; tipografi memakai `FontFamily.SansSerif` (Roboto sistem), bukan Roboto Flex.
5. **Hitungan chip saat cache kosong.** Saat query aktif, chip memakai cache pemuatan tanpa query terakhir. Jika cache belum ada (mis. proses dipulihkan langsung ke pencarian), label count dihilangkan menjadi plain agar angka hasil filter tidak disajikan sebagai global. Tidak ada request tambahan.

### 13.5 Pemeriksaan statis dan batas

- `git diff --check` untuk 5 berkas Draf/FIX: exit 0 (hanya peringatan LF/CRLF Git, bukan whitespace error).
- `I6_DRAF_STITCH_FIX.patch`: 18.402 byte, SHA-256 `49A1BFD9FB9059FB58CAC8B793B972071814BBA6B7799E38D7DEF0A48DB983F3`; 4 berkas, 99 baris ditambah, 77 dihapus; `git apply --check` pada baseline I6 exit 0; `git apply --check -R` pada worktree exit 0.
- 12 berkas `res/values/*.xml` berhasil di-parse; 325 nama string, 0 duplikat; 29 referensi `R.string` unik di `DraftListScreen.kt`, 0 hilang.
- Keseimbangan kurung/kurawal source: `DraftListScreen.kt` 124/124 dan 423/423; `IncomeScreens.kt` 167/167 dan 416/416; `WorkNavigation.kt` 65/65 dan 90/90; `AppNavigation.kt` 116/116 dan 242/242. Ini pemeriksaan struktural, bukan pengganti kompilasi.
- Lima dari enam berkas Beranda beku tetap byte-identik; `AppNavigation.kt` berubah hanya untuk callback `openAccount`; hash patch Beranda `7014E58D…42601` tidak berubah dan `git apply --check -R` I5 exit 0.
- **Belum dibuktikan:** kompilasi Kotlin/Gradle, APK, tampilan runtime, TalkBack, 360 dp/font 1.3, keyboard/rotasi, dan perilaku backend nyata. Karena itu statusnya `READY FOR REVIEW (build pending)`, bukan lulus QA.
- **Pembaruan 14 Desember 2026:** APK gabungan ber-endpoint Azure dipasang dan Draf diuji runtime. Lulus: daftar 3 item, filter Perlu ditinjau, pencarian, empty state, hapus filter, detail, dan Back. Lulus juga 360 dp dan font 1.3. Gagal: rotasi lanskap (tidak ada baris yang tampil dan tidak bisa digulir). Belum diuji: loading, ganti akun, alur batch, dan audio TalkBack. Bukti `qa-preview/i6-qa-*`; rincian di `QA_TRANSAKSI_I7.md` §3–§4.
- Blok yang tidak dapat diselesaikan tanpa perubahan kontrak/aset: thumbnail bukti dan nama kategori (butuh data baru), Roboto Flex/Material Symbols (butuh berkas font/ikon atau dependency), serta hitungan chip global saat cache kosong (butuh permintaan tambahan).

### 13.6 Checklist QA setelah build pengguna

1. Daftar `Semua` dan `Perlu ditinjau`: `Semua (N)` hanya saat filter Semua tanpa query, `Perlu ditinjau (N)` selalu berhitung, banner tanpa angka hanya di Perlu ditinjau, urutan baris, nominal, status, tanggal per baris, dan chevron.
2. Pencarian: kirim lewat IME dan ikon; `×` muncul hanya saat kolom fokus dan berisi teks; hasil kosong; ganti filter; pastikan query tidak hilang dan hitungan chip tetap dari cache.
3. Empty state tanpa CTA; `+` tetap membuka Unggah bukti dan Back kembali ke Draf.
4. Loading: banner + skeleton tanpa pencarian/chip. Error: matikan backend/proxy, buka Draf, tekan "Coba lagi" setelah backend hidup.
5. Buka draf dari daftar, Back ke daftar; buka dari hasil batch, Back ke batch; system Back dari daftar kembali ke layar asal.
6. Ikon akun → Data dan akun → Back ke Draf; nama usaha tampil setelah state akun termuat.
7. Regresi Transaksi: judul, pencarian, periode (Terapkan/Hapus), ringkasan total, empty state, dan baris tetap sama.
8. 360 dp, font 1.3, TalkBack (baris terbaca sebagai satu tombol dengan judul/meta/status/nominal), dan rotasi.

### 13.7 Tindak lanjut review Lead (9 Desember 2026)

| Permintaan Lead | Implementasi FIX1 | Status |
|---|---|---|
| Tanggal sesuai frame | Header grup dihapus; `DraftList` menjadi daftar datar dan `draftMeta` menampilkan tanggal sekali per baris dengan pemisah `•`. | Source selesai; APK belum diuji |
| Teks banner sesuai frame | `draf_pending_notice` tidak lagi memuat jumlah; `DraftPendingNotice()` tanpa parameter. | Source selesai; APK belum diuji |
| Chip `Semua` dengan/tanpa hitungan | `Semua (N)` hanya saat filter Semua, query kosong, dan total > 0; di state lain label plain. `Perlu ditinjau (N)` selalu berhitung. | Source selesai; APK belum diuji |
| Jumlah global saat pencarian tanpa request baru | `cachedTotal`/`cachedPending` menyimpan hasil pemuatan tanpa query; saat query aktif chip memakai cache. Jika cache kosong, count dihilangkan. | Source selesai; batas cache didokumentasikan |
| Hapus pencarian tetap berfungsi | `×` hanya tampil saat kolom fokus dan berisi teks; `onClearSearch` tetap menghapus input/query dan memuat ulang bila perlu. | Source selesai; APK belum diuji |
| Hindari duplikasi rute `data-account` | `openAccount` di-hoist di `AppNavigation`, dipakai Beranda dan diteruskan sebagai `onManageAccount` ke Draf; konstanta duplikat dihapus. | Source selesai |
| Aset resmi vs aset tambahan | Tidak ada berkas Roboto Flex/Material Symbols di handoff dan proyek belum punya font/dependency ikon; font sistem Roboto sudah dipakai. Roboto Flex dan Material Symbols memerlukan berkas/dependency tambahan; thumbnail dan badge kategori memerlukan data baru. | Dilaporkan; menunggu keputusan Lead |

Patch FIX1: `docs/frontend-design/I6_DRAF_STITCH_FIX.patch`, 18.402 byte, SHA-256 `49A1BFD9FB9059FB58CAC8B793B972071814BBA6B7799E38D7DEF0A48DB983F3`; diterapkan di atas I6. `git diff --check` exit 0; `git apply --check` baseline I6 exit 0; `git apply --check -R` worktree exit 0. Build Android, APK, TalkBack, 360 dp/font 1.3, keyboard/rotasi, dan retry backend tetap **belum diuji**; status keseluruhan tetap `READY FOR REVIEW (build pending)`.

### 13.8 Keputusan Lead 12 Desember 2026

I6 + FIX1 dibekukan untuk pengambilan bukti. Tidak ada perubahan source setelah FIX1; APK yang ada masih build Beranda 8 Desember 2026. Pengguna menjalankan `.\gradlew.bat :app:assembleDebug --console=plain` dari `rekap-utama`.

| Hal | Keputusan | Tindak lanjut |
|---|---|---|
| Roboto Flex dan Material Symbols Rounded | Pakai aset resmi sebagai resource UI lokal; catat sumber dan lisensi. Font sistem dan ikon Canvas boleh dipakai untuk build pembanding awal. | FIX2 setelah bukti awal; tipografi/ikon tetap target akhir. |
| Thumbnail, badge kategori, judul dokumen | Backend dan kontrak data tetap terkunci; pertahankan tile netral dan label dari `source`. | Catat sebagai selisih/terblokir pada frame terkait. |
| Nama pembayar di meta baris | Ikuti frame Stitch untuk meta daftar; informasi pembayar tetap di detail bila tersedia. | FIX2: hapus nama pembayar dari `draftMeta` daftar; detail tidak berubah. |
| Akses Data dan akun | Pemakaian ulang `openAccount` di `AppNavigation.kt` disetujui. | Uji Beranda dan Draf membuka tujuan yang sama; Back kembali ke asal masing-masing. |
| Hitungan chip | Gunakan hitungan dari pemuatan tanpa query untuk akun aktif; bila belum tersedia, chip tanpa angka. | Uji pemulihan dengan query aktif dan ganti akun; cache FIX1 belum berkunci akun, jadi verifikasi dan perbaiki di FIX2 bila terbukti terbawa. |
| Freeze bukti | I6 + FIX1 tidak diubah sampai APK dibangun dan hash dicatat. | Catat hash APK, lalu bandingkan enam state pada viewport/skala teks sebanding. |

Urutan kerja setelah APK tersedia: (1) catat hash dan pasang APK; (2) ambil bukti enam state; (3) uji pencarian, hapus filter, retry, `+`, Data dan akun, Back detail/batch, regresi Transaksi; (4) susun matriks **sesuai/berbeda/terblokir/belum diuji**; (5) baru kerjakan FIX2 visual (payer meta, font/ikon resmi, kunci cache akun) sebagai patch terpisah.

### 13.9 Perbaikan pemblokir kompilasi Draf (12 Desember 2026)

Kompilasi pertama setelah pembekuan (`.\gradlew.bat :app:compileDebugKotlin --console=plain`) gagal di `DraftListScreen.kt:716`: FIX1 mengubah `draftMeta` menjadi block body, tetapi ekspresi terakhir `parts.joinToString(" • ")` tidak memakai `return`, sehingga tidak ada APK yang dapat dibangun. Perbaikan satu baris: `return parts.joinToString(" • ")`.

- Patch terpisah: `docs/frontend-design/I6_DRAF_COMPILE_FIX.patch`, 606 byte, SHA-256 `209F3F56B8059887B4413B7A7996421C29DC85C603D8E5A62FCB076D852068D3`; 1 berkas, 1 baris ditambah/1 dihapus.
- Forward apply di atas I6 + FIX1 exit 0; reverse exit 0.
- Patch FIX1 **tidak diregenerasi**. Hash source `DraftListScreen.kt` berubah dari `EBF255EF…DACBADC` menjadi `6AA7AD3D…1077591`; hash `IncomeScreens.kt` dan `WorkNavigation.kt` tetap seperti FIX1.
- Urutan reverse yang benar: reverse `I6_DRAF_COMPILE_FIX.patch` lebih dulu, lalu `git apply --check -R I6_DRAF_STITCH_FIX.patch` (diverifikasi exit 0). Reverse FIX1 tanpa melepas perbaikan kompilasi akan gagal karena hunk FIX1 memuat baris tersebut; ini batas yang harus dicatat, bukan regresi Transaksi.
- Perbaikan ini bukan FIX2 desain dan tidak mengubah perilaku; FIX2 (payer meta, font/ikon resmi, cache per akun) tetap menunggu bukti APK.

## 14. Peta konversi Stitch: Transaksi (implementasi 12 Desember 2026)

Frame acuan: `transaksi_semua_dompet`, `transaksi_kosong`, `transaksi_pencarian`, `transaksi_pencarian_kosong`, `transaksi_filter_kosong`, `transaksi_memuat`, `transaksi_gagal_memuat`; varian `transaksi_pilih_periode`, `transaksi_rentang_tanggal`, `transaksi_pilih_dompet`, `transaksi_rekening_usaha`, `transaksi_setelah_pencatatan_manual`, `transaksi_setelah_penghapusan`. Implementasi memakai state di layar yang sama, tanpa rute baru; detail, form manual, picker periode, dan picker dompet tetap irisan terpisah.

### 14.1 Struktur dan pemetaan frame

| Bagian Stitch | Implementasi | Status |
|---|---|---|
| Header: tile receipt ungu, RekapTF, nama usaha, ikon akun | `TransactionHeader`: tile 40 dp, label RekapTF, `AccountState.businessName` dari `LocalWorkAccountHeader`, tombol Data dan akun | Diterapkan; nama usaha kosong sebelum state termuat |
| Judul "Transaksi" + ikon cari | `TransactionPageHeader`, 28/36 sp + target 48 dp | Diterapkan |
| Chip periode pil + chip dompet | `PeriodChip` dengan ikon kalender dan caret; hanya satu chip | Dompet terblokir; tidak ada chip/tombol mati |
| Ringkasan compact: label, jumlah, nominal | `TransactionSummary` dengan `InfoSurface`, label dari query/periode, `N transaksi`, total `entries.sumOf { amount }` | Diterapkan; nominal dari data akun aktif |
| Header grup tanggal | Label `displayDate(paidOn)` dengan semantik heading | Diterapkan |
| Baris 68 dp: tile 40 dp, judul, subtitle, nominal, chevron | `TransactionRow`: judul `note` → `payerName` → "Pemasukan"; subtitle `payerName` bila judul memakai catatan, selain itu label `source`; nominal bila > 0 | Diterapkan dengan selisih data (lihat 14.3) |
| Empty, search-empty, filter-empty | `TransactionState` dengan ikon receipt/search-off/filter-off dan aksi konteks | Diterapkan |
| Loading banner + empat skeleton | `TransactionLoading` dengan live region | Diterapkan |
| Error cloud-off + "Coba lagi" | `TransactionState` merah + `onRetry` | Diterapkan |
| Sheet "Pilih periode" | `TransactionPeriodSheet`: Semua waktu, Hari ini, Minggu ini, Bulan ini, Rentang khusus, tombol Terapkan | Diterapkan dengan deviasi kontrol |
| Rentang khusus | Dua `DatePickerField` di dalam sheet | Diterapkan; dialog tanggal Material, bukan kalender inline |

| Frame | State | Kondisi | Selisih / blokir |
|---|---|---|---|
| `transaksi_semua_dompet` | Daftar + ringkasan | Tanpa query, tanpa periode | Chip default "Semua waktu" (Stitch "Bulan ini"); chip dompet tidak ada |
| `transaksi_kosong` | Kosong + ringkasan Rp0 | `entries` kosong, tanpa query/filter | Ringkasan tetap tampil seperti frame; chip default berbeda |
| `transaksi_pencarian` | Hasil pencarian | Query tidak kosong + ada hasil | Sesuai struktur; subtitle memakai `payerName`/`source`, bukan dompet |
| `transaksi_pencarian_kosong` | Pencarian kosong | Query tidak kosong + kosong | Sesuai; aksi "Hapus pencarian" |
| `transaksi_filter_kosong` | Filter kosong | Periode diterapkan + kosong, tanpa query | Sesuai; tanpa ringkasan; chip dompet tidak ada |
| `transaksi_memuat` | Loading | Pemuatan pertama/ulang | Banner + empat skeleton sesuai |
| `transaksi_gagal_memuat` | Error | `state.error != null` | Copy dan retry sesuai |
| `transaksi_pilih_periode` | Sheet periode | Ketuk chip | Opsi "Semua waktu" ditambahkan; tombol Terapkan tetap ada |
| `transaksi_rentang_tanggal` | Rentang khusus | Pilih "Rentang khusus" | Dua dialog tanggal, bukan kalender inline |
| `transaksi_pilih_dompet` | Sheet dompet | — | **Terblokir**: `Income` tidak menyimpan wallet dan backend terkunci |
| `transaksi_rekening_usaha` | Daftar per dompet | — | **Terblokir** karena alasan yang sama |
| `transaksi_setelah_pencatatan_manual` | Daftar dimuat ulang | Kembali dari form manual | Memakai `ON_RESUME`/Back yang sudah ada |
| `transaksi_setelah_penghapusan` | Daftar dimuat ulang | Kembali dari detail setelah hapus | Memakai `onDeleted` + `ON_RESUME` yang sudah ada |

### 14.2 Perilaku yang dipertahankan

- Pencarian tetap server-side: IME Search dan ikon mengirim `input.trim()`; `x` membersihkan input/query dan memuat ulang hanya bila query aktif; Back saat pencarian menutup pencarian lebih dulu.
- Periode: pilihan di sheet bersifat sementara; "Terapkan periode" menyalin pilihan ke filter aktif dan memuat ulang. "Semua waktu" dan aksi reset membersihkan filter aktif lalu memuat ulang. Label chip dan ringkasan hanya membaca filter aktif, sehingga menutup sheet tanpa menerapkan tidak mengubah label maupun daftar. Rentang tidak valid tidak dapat diterapkan.
- Ringkasan, empty state, filter-empty, jumlah, dan total dihitung dari `entries` hasil `repository.listIncome(drafts = false, query, appliedRange)`; tidak ada nominal, tanggal, kategori, atau jumlah contoh yang di-hardcode.
- Baris membuka detail lewat `onOpen` yang sama; Back dari detail tetap kembali ke daftar; kedua jalur `+` (unggah bukti dan catatan manual) tidak diubah.
- Header memakai `LocalWorkAccountHeader` yang dipasok dari `WorkNavigation` untuk Draf dan Transaksi; `onManageAccount` adalah callback `openAccount` bersama. Pemanggilan `IncomeListRoute` cabang Transaksi tidak diubah agar konteks hunk FIX1 tetap utuh; blok `if/else` sengaja tidak diindentasi ulang.

### 14.3 Deviasi dan data yang belum tersedia

1. **Dompet tidak ada di model.** `Income` tidak menyimpan wallet; `Directory` hanya Categories/Payers. Chip, sheet, subtitle, dan frame `transaksi_pilih_dompet`/`transaksi_rekening_usaha` tidak dibuat agar tidak ada kontrol mati.
2. **Nama kategori dan judul dokumen tidak dimuat.** Payload daftar hanya berisi `source`, `note`, `payerName`; judul baris memakai fallback tersebut. Ikon kategori diganti ikon receipt/payment dari `Canvas`.
3. **Default periode.** Stitch menampilkan "Bulan ini" sebagai chip aktif; aplikasi mempertahankan daftar penuh "Semua waktu" agar transaksi lama tidak tersembunyi. Memilih "Bulan ini" menghasilkan state frame.
4. **Tipografi/ikon.** Roboto Flex dan Material Symbols Rounded belum menjadi aset lokal; layar memakai tipografi tema dan glyph `Canvas` (keputusan Lead: build pembanding awal boleh).
5. **Format nominal.** `money()` memakai "Rp 1.250.000" (spasi), sedangkan Stitch "Rp1.250.000"; formatter bersama tidak diubah.
6. **Bentuk baris.** Baris memakai sudut tersambung 12/4 dp per grup seperti Draf; Stitch memakai kombinasi radius per baris. Perbedaan visual halus, bukan perilaku.
7. **Header bersama.** Provider `CompositionLocalProvider` ditambahkan di `WorkNavigation` tanpa mengubah baris context FIX1; konsekuensinya blok `if (drafts)` tidak diindentasi ulang. Ini disengaja untuk menjaga reverse-apply FIX1.

### 14.4 Berkas, patch, dan verifikasi

| Berkas | Perubahan |
|---|---|
| `ui/income/TransactionListScreen.kt` | Baru: header, judul/cari, chip periode, ringkasan, daftar 68 dp, empty/search/filter/loading/error, sheet periode, glyph Canvas |
| `res/values/transaksi_strings.xml` | Baru: 30 string Transaksi (pencarian, periode, ringkasan, state, sumber) |
| `ui/income/IncomeScreens.kt` | Cabang `drafts = false` memanggil `TransactionListScreen`; `FilterSummary` lama dan import yang hanya dipakai cabang lama dihapus; jalur Draf tidak berubah |
| `navigation/WorkNavigation.kt` | Provider `LocalWorkAccountHeader` dari `account.state` + `onManageAccount`; import baru; pemanggilan `IncomeListRoute` tidak berubah |

- Patch Transaksi: `docs/frontend-design/I7_TRANSAKSI_STITCH.patch`, 60.678 byte, SHA-256 `8C4EF5FB46A5211DD24D01B28EE08439815B63C351F3160A9CA43EB042704ACD`; 4 berkas, 1.181 baris ditambah, 156 dihapus.
- Delta koreksi filter: `docs/frontend-design/I7_TRANSAKSI_FILTER_FIX.patch`, 8.491 byte, SHA-256 `D535CBEF89D411604B452871C7CB8B5604B39EA264C71C5CB215608AB5FF2F49`; 2 berkas, 46 baris ditambah, 53 dihapus; diterapkan di atas I7 tanpa mengubah I7.
- Patch kompilasi Draf: `I6_DRAF_COMPILE_FIX.patch`, 606 byte, SHA-256 `209F3F56B8059887B4413B7A7996421C29DC85C603D8E5A62FCB076D852068D3`.
- Forward apply I7 pada salinan I6 + FIX1 (dengan compile fix) menghasilkan 5/5 berkas byte-identik; forward apply delta pada state I7 menghasilkan 2/2 berkas byte-identik dengan worktree.
- Urutan reverse: delta → I7 → compile fix. Reverse delta exit 0; reverse I7 setelah delta exit 0; reverse compile fix exit 0 dan mengembalikan ketiga hash source Draf ke nilai FIX1. `git apply --check -R` delta pada worktree exit 0; `-R` I7 pada state I7 exit 0; `-R` FIX1 exit 0 setelah compile fix dilepas; `git diff --check` exit 0.
- `.\gradlew.bat :app:compileDebugKotlin --console=plain` **BUILD SUCCESSFUL**; `.\gradlew.bat :app:testDebugUnitTest --console=plain` **BUILD SUCCESSFUL** (artefak pengguna mencatat 22 unit test tanpa kegagalan). Ini verifikasi kompilasi/unit, bukan bukti runtime.
- Hash source Transaksi: `WorkNavigation.kt` `314FEF523985A9655CC00201242D6DF3F6C0ED933C6454295B095A3F8635ACFA`, `IncomeScreens.kt` `ECF9BA2A42E2EE073121042C1140580CB8C07F2DDE7B31DC3C90BBB16D37DC30`, `TransactionListScreen.kt` `7455FBE9EE5F08CF33AB572092337C76D970DBF4FF96B4EA98081E4E5AA016A2`, `transaksi_strings.xml` `E56CE857E93EAA9C43235A4EC86D951C4E500DA9AE83E778442BD02A0DCF8083`, `DraftListScreen.kt` `6AA7AD3D7681DC531F299DDB2CF53499342113EE22CB1106B45F35DED1077591`.

### 14.5 Koreksi filter periode (review 12 Desember 2026)

Reviewer menemukan dua masalah state:

1. Saat tidak ada filter aktif, "Semua waktu" dan "Rentang khusus" dapat sama-sama terpilih karena keduanya memakai `Period.CUSTOM`.
2. Pilihan sementara dipakai juga oleh label chip/ringkasan, sehingga memilih "Minggu ini" lalu menutup sheet tanpa menerapkan dapat mengubah label padahal daftar masih memakai "Bulan ini".

Perbaikan:

- Filter aktif dipisahkan di route: `appliedPeriodKey`, `appliedFrom`, `appliedTo`. Hanya state ini yang dipakai chip, ringkasan, dan `load()`.
- Pilihan sementara hidup di dalam `TransactionPeriodSheet` (`all`, `periodKey`, `from`, `to`) dan disemai dari filter aktif setiap sheet dibuka. Menutup tanpa menerapkan membuang pilihan; membuka lagi menampilkan filter aktif.
- "Semua waktu" memakai boolean `all` dan eksklusif terhadap keempat opsi periode; hanya satu baris terpilih.
- Waktu request tidak berubah: "Terapkan periode" dan "Semua waktu"/reset memanggil `load()` satu kali; memilih opsi tidak memanggil request.

Delta: `docs/frontend-design/I7_TRANSAKSI_FILTER_FIX.patch`, 8.491 byte, SHA-256 `D535CBEF89D411604B452871C7CB8B5604B39EA264C71C5CB215608AB5FF2F49`; 2 berkas, 46 baris ditambah, 53 dihapus. Verifikasi: forward apply pada state I7 exit 0 dan 2/2 berkas identik; reverse delta exit 0; reverse I7 setelah delta exit 0; kompilasi dan unit test **BUILD SUCCESSFUL**.

### 14.6 Batas dan checklist QA

Runtime 14 Desember 2026 pada APK gabungan ber-endpoint Azure: **5 dari 7 skenario wajib lulus**, **1 gagal** (rentang periode relatif berjangkar pada tanggal lama), **1 lulus terbatas** (Draf tanpa alur batch). Regresi: 360 dp dan font 1.3 lulus; rotasi lanskap **gagal** (konten terpotong, Draf tidak menampilkan baris); error/retry, empty/search-empty/filter-empty, `+`, dan hapus lulus. Belum diuji: loading, ganti akun, batch Draf, dan audio TalkBack. Bukti di `qa-preview/`, rincian dan temuan di `docs/frontend-design/QA_TRANSAKSI_I7.md` §3–§4.

Checklist asli (dipertahankan untuk sisa pengujian):

1. Default: header usaha/akun, chip "Semua waktu", ringkasan, grup tanggal, baris 68 dp, nominal/tanggal/jumlah dari data akun aktif.
2. Pilih Hari ini/Minggu ini/Bulan ini/Rentang khusus lalu Terapkan; pastikan ringkasan berubah dan "Semua waktu"/reset mengembalikan daftar penuh.
3. Cari lewat IME dan ikon; `x`, Back, tutup pencarian; hasil kosong; filter + pencarian bersamaan.
4. Loading, error/retry, empty, filter-empty; tombol `+` tetap membuka dua jalur dan Back ke tab asal.
5. Buka detail, Back; catat manual lalu kembali; hapus lalu kembali; pastikan daftar dimuat ulang.
6. 360 dp, font 1.3, TalkBack (header, chip, ringkasan, heading tanggal, baris sebagai satu tombol), rotasi.
7. Regresi Draf: enam state dan pencarian/filter/Data dan akun tetap sama; regresi Beranda.

Matriks QA terperinci, identitas patch/APK, urutan forward/reverse, dan tempat mencatat bukti ada di `docs/frontend-design/QA_TRANSAKSI_I7.md`. Peta kerja Rekap ada di `docs/frontend-design/PETA_REKAP.md`; keduanya adalah dokumen inspeksi, bukan bukti runtime.

## 15. Peta kerja Stitch: Rekap

Inspeksi 14 Desember 2026; **belum ada implementasi**. Peta frame → state, komponen bersama, data yang belum tersedia, dan urutan irisan ada di `docs/frontend-design/PETA_REKAP.md`. Ringkasnya: Rekap memakai `RecapRoute`/`RangeFields`/`HeroSummary`/`IncomeCard`; dompet, nama kategori, dan judul dokumen belum tersedia sehingga chip/breakdown/rekap per dompet ditahan. Baseline bukti Draf tetap I6 + FIX1 + hotfix kompilasi tanpa I7.

