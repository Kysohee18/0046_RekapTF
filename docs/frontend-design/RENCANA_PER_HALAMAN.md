# Rencana Perubahan per Halaman — Target 300 Commit Reviewable

Status: **PLAN ONLY. Belum ada perubahan source, build, commit, atau push.**
Tanggal: 5 Desember 2026.
Worktree: `D:\KULIAH\semester-5\pam\TUBES\rekap-utama`.
Branch: `develop-rekaptf`.
HEAD: `da4aa375ea7c3db53ad3809d24e349fe1eb2c8fc`.

Dokumen ini menjawab permintaan Lead: rencana per halaman sebelum mulai, setiap commit berisi satu perubahan nyata yang bisa direview, halaman boleh selesai dengan 18 commit dan dilaporkan alasannya, sisa kuota dipakai halaman yang lebih kompleks, perubahan bersama dihitung sekali, dan total minimum 300 commit.

## 0. Batas dan gate

- 300 commit berlaku untuk pekerjaan halaman I3–I7 dan irisan fungsional Dompet. Tema I2 dan koreksi audit I2 **tidak** dihitung; keduanya diserahkan sesuai lingkupnya.
- Setiap commit harus lulus `git diff --check`, memiliki satu alasan review yang jelas, dan memuat test bila perubahan menyentuh perilaku.
- Commit kosong, commit format-only, commit komentar-only, commit pecahan artifisial, dan commit yang mengulang perubahan bersama **tidak dibuat**.
- Perubahan bersama (`RekapTheme`, `Components.kt`, `DesignComponents.kt`, `WorkComponents.kt`, `WorkViewModel.kt`, `DatePickerField.kt`) dihitung **sekali** di bagian Shared, bukan diulang per halaman.
- Jika satu halaman selesai dengan 18 commit yang jelas, catat 18 dan alasannya; sisa kuota pindah ke reserve atau halaman kompleks (Dompet, Unggah bukti, Tinjau draf, Rekap).
- Jika total nyata tetap di bawah 300 karena tidak ada perubahan yang layak, **berhenti dan minta keputusan Lead**; jangan membuat commit palsu.
- Commit hanya setelah Lead mengizinkan. Gaya pesan mengikuti repo: campuran Indonesia/Inggris yang natural, imperative, tanpa trailer.
- Preview Masuk dan Beranda adalah gate sebelum commit tema. **Status 5 Des 2026:** build `assembleDebug` dijalankan atas izin Lead; APK I2 terpasang di `Pixel_8a` API 33; screenshot Masuk/Beranda diambil; border kartu `Hairline` diganti `Outline` hanya pada dua kartu terdampak. Bukti: `VERIFIKASI_IRISAN2.md` dan `qa-preview/i2-*.png`. APK 4 Desember sebelumnya tidak memuat token I2; Android Studio/IntelliJ tidak terpasang.

## 1. Alokasi 300 commit

| Halaman / area | Commit | Catatan |
|---|---:|---|
| Shared components dan token | 32 | Dihitung sekali; dipakai lintas halaman |
| Navigasi I3 (`+`, menu, back, state) | 30 | Shell navigasi, bukan halaman konten |
| Masuk | 12 | Auth dan state Google |
| Beranda | 22 | Ringkasan, draf, komposisi, transaksi terbaru |
| Draf | 14 | Daftar draf dan filter |
| Transaksi | 22 | Daftar, pencarian, periode, ringkasan |
| Rekap | 26 | Periode, ekspor PDF, rekap tersimpan, snapshot |
| Unggah bukti | 20 | Tunggal, batch, status, error |
| Tinjau draf | 18 | Form draf, konfirmasi, hapus |
| Catat manual | 14 | Form manual, validasi, simpan |
| Detail transaksi | 10 | Detail, edit, hapus |
| Kategori/Pembayar | 16 | Daftar dan editor |
| Data dan akun | 10 | Identitas, grup, keluar akun |
| Dompet Usaha | 54 | Irisan fungsional terpisah; backend tidak diubah |
| **Total** | **300** | Belum termasuk reserve 20 |

Reserve 20 unit hanya dipakai bila ada halaman yang selesai di bawah alokasi. Reserve tidak boleh dipakai untuk commit kosong.

## 2. Shared components dan token — 32 commit

Berlaku untuk banyak halaman; dihitung sekali.

1. Tambah token `RekapShape.Hero` 32 dp dan terapkan ke `HeroSummary` sesuai Stitch `expressive 32`.
2. Terapkan `TransactionCard`/`DraftCard` 16 dp pada permukaan kartu yang masih memakai `Panel`/`Square`; audit tiap pemakaian.
3. Ganti target 48 dp lepas di `ScreenBar` dengan `RekapSize.Touch` agar konsisten.
4. `ScreenBar`: ganti tombol teks kembali menjadi ikon dengan `contentDescription` "Kembali"; target tetap 48 dp.
5. `ScreenBar`: tambah slot judul/heading dan semantik `heading()` untuk dipakai layar non-tab.
6. `SectionHeader`: pastikan aksi kanan punya target 48 dp dan `Role.Button`.
7. `SectionHeader`: tambah slot pendukung/jumlah untuk konteks daftar.
8. `InfoPanel`: gabungkan semantik varian clickable dan tambah `onClickLabel`.
9. `StatusBadge`: tambah `stateDescription`/content description agar status terbaca TalkBack.
10. `HeroSummary`: gabungkan caption, nominal, dan supporting dalam satu semantik; nominal dibaca sebagai mata uang.
11. `HeroSummary`: pastikan tombol aksi minimum 48 dp dan `Role.Button`.
12. `CompositionTile`: putuskan border `Hairline` vs `Outline` berdasarkan preview; terapkan token yang lolos kontras.
13. `CompositionTile`: tambah semantik label, nominal, dan persentase; jangan hanya warna.
14. `EmptyState`: tambah semantik heading dan target aksi minimum 48 dp.
15. `ChipSelector`: ubah bentuk ke pill (`RekapShape.Badge`) sesuai Stitch; tambah state selected untuk TalkBack.
16. `ChipSelector`: pakai `FlowRow`/horizontal scroll agar label panjang tidak terpotong di 412 dp.
17. `MetaRow`: gabungkan label/nilai dalam satu semantik dan buat nilai dapat diseleksi.
18. `StepRow`: tambah content description "Langkah n selesai/aktif" dan sembunyikan glyph dekoratif.
19. Tambah preview pembanding `Hairline` vs `Outline` pada kartu Masuk dan Beranda untuk keputusan border.
20. Tambah unit test kontras token (`Hairline`, `Outline`, `Ink`, `Accent`, `MutedText`) agar regresi warna terdeteksi.
21. `Amount`: tambah ellipsis/auto-size agar nominal panjang tidak terpotong; tambah semantik mata uang.
22. `LedgerRow`: gabungkan descendants, tambah `onClickLabel`, dan bacakan status.
23. `ActionRow`: tambah semantik disabled, batasi detail, dan sembunyikan glyph dekoratif dari TalkBack.
24. `FormPage`: samakan padding/IME dan `consumeWindowInsets` agar form tidak tertutup keyboard di semua host.
25. `LabeledInput`: kaitkan supporting/error text, hapus duplikasi content description, dan tambah semantik error.
26. `PrimaryAction`: tambah state loading (progress + klik tertahan) untuk simpan/konfirmasi.
27. `SecondaryAction`: tambah state loading untuk hapus/ekspor tanpa mengubah kontrak callback.
28. `DatePickerField`: tambah state error, content description, dan semantik aksi clear.
29. `WorkFeedback`: satukan error + retry dalam live region; tambah label loading; hindari pesan ganda.
30. `DeleteConfirmation`: tambah semantik aksi destruktif, fokus awal ke batal, dan `onDismissRequest`.
31. `ChoiceField`: perbaiki semantik dialog, state terpilih, dan urutan fokus.
32. Tambah preview Compose untuk kelompok shared: aksi/input, ledger/list, hero/info, dan dialog.

## 3. Navigasi I3 — 30 commit

1. Tambah `AddAction` enum/state untuk menu `+`.
2. Tambah item tengah `+` pada `NavigationBar` tanpa menjadikannya destination.
3. Tambah composable `AddIncomeMenu` (overlay/sheet) dengan dua aksi.
4. Tambah scrim dan tutup menu saat scrim diketuk.
5. Tambah item "Unggah bukti" di menu.
6. Tambah item "Catat manual" di menu.
7. Tutup menu saat tombol Back.
8. Pertahankan tab aktif, filter, pencarian, dan scroll saat menu dibuka/ditutup.
9. Guard ketukan cepat agar menu hanya membuka satu tujuan.
10. Navigasi ke `EvidencePath` dengan `launchSingleTop`.
11. Navigasi ke `transactions/manual` dengan `launchSingleTop`.
12. Sembunyikan `+`/bottom bar di layar auth dan non-root.
13. Pastikan bottom bar tetap tersembunyi saat keyboard terbuka.
14. Tambah content description/semantik untuk `+` ("Tambah pencatatan").
15. Tambah state selected pada tab untuk TalkBack.
16. Tambah content description pada `TabGlyph` atau gabungkan dengan label tab.
17. Pastikan label tab selalu terbaca dan tidak hanya ikon.
18. Pakai token warna bar/indicator, bukan warna lepas.
19. Tambah animasi buka/tutup menu yang menghormati reduced motion.
20. Kembalikan fokus ke `+` setelah menu ditutup.
21. Atur urutan TalkBack: empat tab, lalu `+`, lalu konten.
22. Test: `+` bukan destination dan tidak masuk back stack.
23. Test: menu tertutup via scrim dan Back.
24. Test: ketukan cepat hanya membuka satu tujuan.
25. Test: tab/filter/scroll dipertahankan setelah menu.
26. Test: `openRoot` memakai `saveState`/`restoreState` tanpa duplikasi.
27. Tambah helper rute menu agar tidak ada string rute ganda.
28. Tambah preview NavigationBar + menu terbuka.
29. Tambah focus trap/urutan fokus di menu.
30. Test UI label dan content description menu.

## 4. Masuk — 12 commit

1. Preview default Masuk.
2. Preview loading dan error.
3. Preview link prompt/password.
4. Preview password terlihat.
5. Google button: state loading dan semantik sibuk.
6. Error: fokus/live region dan tidak hilang saat input.
7. Password: autofill content type dan IME Done.
8. Password visibility: state description yang berubah.
9. Link prompt: batal mereset password dan fokus.
10. Kartu Masuk: terapkan border `Outline` bila preview memutuskan demikian.
11. Test ketukan ganda Google hanya membuka satu pemilih.
12. Test batal/gagal tetap di layar dan bisa coba lagi.

## 5. Beranda — 22 commit

1. Preview default.
2. Preview loading.
3. Preview error.
4. Preview empty.
5. Preview panel draf.
6. Skeleton/placeholder hero saat loading, bukan progress bar generik.
7. Error panel: semantik retry dan fokus.
8. Pluralisasi "1 draf" / "n draf".
9. Semantik nominal hero sebagai mata uang.
10. Semantik tile komposisi.
11. Empty state komposisi kategori.
12. Tangani tie-break dua kategori teratas dan tampilkan share 0% dengan benar.
13. Empty state transaksi terbaru dengan aksi.
14. Hapus CTA "Tambah bukti" duplikat setelah jalur `+` berfungsi.
15. Semantik aksi "Data dan akun".
16. Heading nama usaha.
17. Semantik heading tiap section.
18. Tampilkan status menyegarkan tanpa mengosongkan data lama.
19. Tangani error saat data lama masih ada (jangan tampilkan kosong).
20. Test `loadHome` untuk grouping kategori dan share.
21. Test `loadHome` untuk hitungan draf belum dikonfirmasi.
22. Test UI CTA/retry/open income.

## 6. Draf — 14 commit

1. Preview default.
2. Preview loading.
3. Preview error.
4. Preview empty.
5. Preview pencarian kosong.
6. Preview filter "Perlu ditinjau".
7. Tambah empty state khusus filter "Perlu ditinjau" agar tidak memakai pesan "belum ada draf".
8. Aksi clear search yang mengembalikan hasil.
9. Semantik retry pada error.
10. Empty state dengan aksi unggah bukti.
11. Skeleton daftar saat loading.
12. Semantik header grup tanggal.
13. Semantik status kartu draf.
14. Hapus CTA "Tambah bukti" duplikat setelah `+`.

## 7. Transaksi — 22 commit

1. Preview default.
2. Preview loading.
3. Preview error.
4. Preview empty.
5. Preview filter periode.
6. Preview pencarian kosong.
7. Preview ringkasan filter.
8. Validasi rentang tanggal saat apply.
9. Pesan error rentang tidak valid.
10. Semantik clear filter.
11. Bentuk chip periode pill sesuai Stitch.
12. Semantik total/jumlah pada ringkasan filter.
13. Skeleton daftar saat loading.
14. Semantik retry.
15. Hapus CTA "Catat manual" duplikat setelah `+`.
16. Empty state dengan aksi catat manual.
17. Pull-to-refresh yang mempertahankan filter.
18. Content description item daftar.
19. Semantik header grup tanggal.
20. Test UI apply/clear filter.
21. Test UI pencarian.
22. Test unit `appliedRange`.

## 8. Rekap — 26 commit

1. Preview default.
2. Preview loading.
3. Preview error.
4. Preview empty.
5. Preview rekap tersimpan.
6. Preview ekspor menyimpan.
7. Preview ekspor sukses/gagal.
8. Ganti padding 24 dp dan max width 600 dp dengan token.
9. Validasi rentang: fokus/live region.
10. Semantik status refresh pending.
11. Tombol ekspor: state loading dan disable ganda.
12. Sukses ekspor: live region.
13. Error ekspor: aksi coba lagi.
14. Preview daftar rekap tersimpan.
15. Preview editor rekap tersimpan.
16. Preview snapshot.
17. Error PDF snapshot: semantik dan aksi.
18. Search rekap tersimpan: IME action.
19. Empty state rekap tersimpan memakai komponen bersama.
20. Skeleton daftar rekap tersimpan.
21. Semantik retry daftar rekap.
22. Test dirty guard editor rekap.
23. Fokus validasi editor rekap.
24. Test batal pemilih snapshot.
25. Test batal pemilih PDF.
26. Test ekspor basi/stale.

## 9. Unggah bukti — 20 commit

1. Preview empty.
2. Preview satu gambar terpilih.
3. Preview batch terpilih.
4. Preview processing.
5. Preview hasil batch.
6. Preview unsupported/unreadable.
7. Error terlalu banyak gambar: live region.
8. Test batal picker tidak mengubah state.
9. Content description preview gambar + nama file.
10. Label file: ellipsis, bukan terpotong.
11. Semantik status per gambar.
12. Semantik tombol stop.
13. Tombol proses: loading/disable ganda.
14. Semantik tombol pilih ulang.
15. Semantik tombol buka draf.
16. Semantik notice demo.
17. Semantik panel disclosure OCR.
18. Test BackHandler saat busy.
19. Test batas maksimum gambar.
20. Test indeks preview batch.

## 10. Tinjau draf — 18 commit

1. Preview default.
2. Preview loading.
3. Preview error.
4. Preview converted/read-only.
5. Preview dirty.
6. Preview dialog buang perubahan.
7. Preview dialog hapus.
8. Fokus error nominal.
9. Fokus error tanggal.
10. Empty state pembayar/kategori.
11. Semantik pilihan "tidak ada" pada linked choice.
12. Semantik indikator dirty.
13. Loading state simpan draf.
14. Loading state konfirmasi.
15. Loading state hapus.
16. Semantik dialog buang.
17. Semantik dialog hapus.
18. Test BackHandler dan ketukan ganda konfirmasi.

## 11. Catat manual — 14 commit

1. Preview empty.
2. Preview terisi.
3. Preview validation error.
4. Preview saving.
5. Preview dialog buang.
6. Format nominal input dengan pemisah ribuan.
7. Validasi nominal dan fokus error.
8. Tanggal default hari ini.
9. Validasi tanggal.
10. Pastikan pilihan pembayar/kategori mempertahankan nilai saat daftar kosong atau gagal dimuat.
11. Tambah aksi keyboard Next/Done dan perpindahan fokus antar field nama/referensi/catatan.
12. Loading state simpan.
13. Guard ketukan ganda.
14. Test dirty guard + `manualRequestId`.

## 12. Detail transaksi — 10 commit

1. Preview confirmed.
2. Preview loading.
3. Preview error.
4. Hapus duplikasi ID transaksi.
5. Semantik badge status.
6. Semantik nominal.
7. Rapikan layout/semantik MetaRow.
8. Semantik panel sumber.
9. Loading state edit/hapus.
10. Test konfirmasi hapus dan kembali ke asal.

## 13. Kategori/Pembayar — 16 commit

1. Preview daftar.
2. Preview empty.
3. Preview loading.
4. Preview error.
5. Preview pencarian kosong.
6. Preview editor create.
7. Preview editor edit.
8. Preview dialog buang.
9. Preview dialog hapus.
10. Aksi clear search.
11. Skeleton daftar.
12. Empty state komponen bersama.
13. Semantik retry.
14. Fokus validasi editor.
15. Indikator dirty + loading save/delete.
16. Test BackHandler/search/discard/delete rejection.

## 14. Data dan akun — 10 commit

1. Preview default.
2. Preview busy/error.
3. Dialog konfirmasi keluar akun.
4. Semantik aksi keluar.
5. Semantik kartu identitas usaha.
6. Semantik heading section.
7. Semantik action row disabled.
8. Loading state.
9. Test konfirmasi keluar.
10. Test navigasi ke kategori/pembayar/rekap/snapshot.

## 15. Dompet Usaha — 54 commit

Irisan fungsional terpisah; backend tidak diubah. Unit yang bergantung pada kontrak backend hanya dikerjakan bila kontrak existing mendukung.

1. Tambah model `Wallet`.
2. Tambah mapping DTO/API dompet.
3. Tambah `walletId` ke model `Income`.
4. Tambah serialisasi `walletId` pada transaksi.
5. Repository: daftar dompet.
6. Repository: tambah dompet.
7. Repository: ubah dompet.
8. Repository: tetapkan dompet utama.
9. Repository: arsipkan dompet.
10. Repository: ambil dompet bawaan.
11. Route daftar dompet.
12. Layar daftar dompet.
13. State loading daftar dompet.
14. State error/retry daftar dompet.
15. State empty daftar dompet.
16. Kartu dompet.
17. Filter aktif/arsip.
18. Badge dompet utama.
19. Aksi tambah dompet.
20. Aksi ubah dompet.
21. Aksi tetapkan utama.
22. Dialog konfirmasi arsip.
23. Error arsip dompet.
24. Layar form dompet.
25. Field nama + validasi.
26. Pilihan jenis dompet.
27. Field saldo awal bila didukung SRS.
28. Loading state simpan dompet.
29. Dirty guard form dompet.
30. Aksi arsip/hapus dompet.
31. Komponen `WalletPicker`.
32. Picker dompet di form manual.
33. Picker dompet di tinjau draf.
34. Picker dompet di filter transaksi.
35. Filter dompet di rekap.
36. Pertahankan state filter dompet.
37. Empty state filter dompet.
38. Entri dompet dari Data dan akun.
39. Entri dompet dari Beranda.
40. Wiring route dompet.
41. Pemilihan dompet bawaan.
42. UI penolakan dompet arsip.
43. UI penolakan dompet akun lain.
44. Tampilkan dompet pada daftar transaksi.
45. Tampilkan dompet pada detail transaksi.
46. Tampilkan dompet pada ringkasan rekap bila SRS mewajibkan.
47. Test unit daftar dompet.
48. Test unit tambah dompet.
49. Test unit ubah dompet.
50. Test unit tetapkan utama.
51. Test unit arsip.
52. Test picker dompet.
53. Preview seluruh state dompet.
54. Aksesibilitas dan string dompet.

## 16. Reserve 20 unit

Dipakai hanya jika ada halaman yang selesai di bawah alokasi dan masih ada perubahan nyata.

- Dompet: detail dompet, riwayat per dompet, aksi massal, laporan per dompet, empty state lanjutan.
- Unggah bukti: progress per tahap OCR, retry per gambar, urutkan ulang gambar, pilih jenis bukti (hanya bila SRS disetujui).
- Rekap: preview PDF penuh (tetap SYSTEM sampai Lead memutuskan), duplikasi rekap, nama file ekspor, filter dompet pada ekspor.
- Income: format nominal, scroll ke error, aksi IME, test validasi tambahan.
- Shared: screenshot test, uji kontras token, preview landscape, audit TalkBack.

## 17. Urutan kerja dan gerbang

1. **Gate 0 — preview Masuk/Beranda. Selesai 5 Des 2026.** Build `assembleDebug` exit 0; screenshot 1080×2340 di `Pixel_8a`; border kartu diputuskan `Outline` (3,75:1), `Hairline` tetap untuk `LedgerRule`. Bukti: `VERIFIKASI_IRISAN2.md`.
2. **I2 theme commit** setelah gate 0; tidak dihitung dalam 300.
3. **Shared 32** — fondasi token/komponen; dikerjakan bertahap, dihitung sekali.
4. **I3 navigasi 30** — `+`, menu, back, state.
5. **I4 halaman utama 84** — Beranda 22, Draf 14, Transaksi 22, Rekap 26.
6. **I5 pencatatan 62** — Unggah 20, Tinjau draf 18, Catat manual 14, Detail 10.
7. **I6 Dompet 54** — irisan fungsional terpisah.
8. **I7 auth/data/master 38** — Masuk 12, Kategori/Pembayar 16, Data dan akun 10.
9. **I8 QA visual/runtime** — screenshot compare, TalkBack, keyboard, rotasi, staging; preview I2 Masuk/Beranda sudah, sisanya belum.

## 18. Format laporan per halaman

Setiap halaman selesai, laporkan:

- Rencana vs aktual commit.
- Daftar commit dan satu alasan review per commit.
- Jika aktual lebih sedikit: jumlah, alasan, dan ke mana sisa kuota dipindahkan.
- Perubahan bersama yang dipakai (tanpa menghitung ulang).
- Perintah dan hasil: `git diff --check`, test unit/UI yang benar-benar dijalankan.
- QA yang tertunda: build, APK, emulator, TalkBack, keyboard, rotasi, staging.
- Path file yang berubah dan apakah ada hunk pengguna yang tersentuh.

## 19. Konflik dan keputusan yang diperlukan

1. **300 vs `rules.md` 40–70 per fitur.** `rules.md` baris 35 menetapkan 40–70 commit bermakna per fitur; arahan baru meminta minimum 300 total. Apakah 300 menggantikan target per fitur, atau 300 adalah total kumulatif? Rencana ini memakai 300 total.
2. **Lokasi commit.** `rules.md` baris 31 menetapkan commit baru hanya di `rekap-repo` saat pengumpulan; worktree aktif `rekap-utama`. Apakah 300 commit dibuat di `rekap-repo` setelah pemindahan, atau di `rekap-utama`?
3. **Preview APK — diputuskan.** Lead mengizinkan Builder menjalankan `assembleDebug` + ADB; build dan screenshot sudah dilakukan. `rules.md` tetap berlaku untuk build/rilis berikutnya.
4. **Dompet dalam kuota.** Apakah 54 commit Dompet dihitung dalam 300, atau 300 khusus halaman visual dan Dompet menjadi tambahan? Rencana ini menghitung Dompet di dalam 300.
5. **Border kartu — diputuskan.** `Outline` 3,75:1 pada dua kartu yang memakai `surface` sama dengan latar (`AccountScreen.kt:94`, `DesignComponents.kt:200`); `Hairline` tetap untuk `LedgerRule` dan border non-kartu.
6. **Font/ikon.** Roboto Flex dan Material Symbols tetap ditunda sampai sumber/lisensi disetujui; tidak dihitung dalam 300.
7. **Dark theme.** Tetap HOLD; tidak dihitung.
8. **Target 50 per halaman sebelumnya.** Arahan baru membolehkan 18 commit per halaman. Rencana ini memakai 300 total dengan alokasi per halaman di atas.

## 20. Preview gate — hasil

Status: **selesai 5 Desember 2026, dengan batas.**

| Item | Hasil |
|---|---|
| Build | `.\gradlew.bat :app:assembleDebug --console=plain`, exit 0; build Hairline 42 detik, build Outline 5 detik |
| APK | `app/build/outputs/apk/debug/app-debug.apk`, 5 Des 2026 21:23:05, 59.303.468 byte, SHA-256 `40699139055EFB8F7632940F3D38FD611CB5B05025791A338DAEE080C7E168D0` |
| Perangkat | `Pixel_8a` API 33, 1080×2340, density 440 |
| Screenshot | `qa-preview/i2-masuk-hairline.png`, `i2-masuk-outline.png`, `i2-beranda-hairline.png`, `i2-beranda-outline.png` |
| Border | `Hairline` 1,53:1 dan surface = latar; `Outline` 3,75:1 dipilih pada dua kartu |
| Beranda | Akun sintetis "Usaha Uji", empty state; `CompositionTile` belum tampil |
| Belum diuji | Loading, disabled, TalkBack, keyboard, rotasi, `CompositionTile` dengan data |
| Temuan | Working tree menghapus `businessName` dari `signInWithGoogle`; backend masih mewajibkannya untuk akun Google baru. Proxy uji dipakai hanya untuk screenshot |

Bukti lengkap: `docs/frontend-design/VERIFIKASI_IRISAN2.md`.

## 21. Pernyataan status

Dokumen ini adalah rencana. **Pembaruan 5 Des 2026:** build dan screenshot preview I2 sudah dijalankan; border kartu diputuskan `Outline`; tidak ada commit/push. SRS tetap terkunci. Implementasi 300 unit menunggu izin Lead dan urutan §17.
