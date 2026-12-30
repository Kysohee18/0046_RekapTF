# Review Migrasi Resource UI — RTF-D13

**Status:** ☐ READY FOR REVIEW (diff) — **kompilasi dan QA visual tertunda**
**Tanggal:** 14 Desember 2026
**Sprint:** RTF-D13 (Desember 1)
**Worktree:** `D:\KULIAH\semester-5\pam\TUBES\rekap-utama`
**Basis:** HEAD `da4aa375ea7c3db53ad3809d24e349fe1eb2c8fc` + perubahan I6/I7/RTF-D12 yang belum dikomit.

Patch dibuat dari snapshot worktree sebelum migrasi, bukan dari `HEAD`, karena worktree memuat perubahan I6/I7/RTF-D12 yang belum dikomit. Patch disusun berurutan A → B → C dan sudah diuji dapat diterapkan pada snapshot tersebut.

## 1. Lingkup dan batas

- Memindahkan teks UI, warna hex statis, dan ukuran statis ke `app/src/main/res/values/`.
- Tidak mengubah tampilan Stitch, alur login, navigasi, state error/disabled, atau perilaku layar.
- Teks memakai `stringResource`; warna memakai `colorResource`; ukuran memakai token `dimensionResource`.
- `AccountScreen.kt` dan `GoogleAccess.kt` **tidak disentuh** karena masih menjadi dasar delta/footer RTF-D12 dan APK baru belum tersedia.
- Logging, key JSON/API, nama route, MIME, status API, dan nilai runtime tidak dijadikan resource.
- `0.dp` untuk `tonalElevation` dan divider `1.dp` tetap literal sesuai pengecualian tugas.
- Ikon dekoratif tetap `contentDescription = null`.

## 2. Irisan A — konsolidasi string

| Item | Hasil |
|---|---|
| Berkas string | 12 berkas (11 berkas lama + `strings.xml`) → 1 `strings.xml` |
| Jumlah string | 355 |
| ID ganda | 0 |
| Nilai berubah | 0 (dibandingkan per `InnerText` terhadap snapshot) |
| Referensi `R.string` | 295, tidak ada yang hilang |
| ID belum direferensikan langsung | 60; dipertahankan karena lingkup hanya konsolidasi dan untuk menjaga ID |

Berkas yang digabung dan dihapus: `batch_evidence_strings.xml`, `data_errors.xml`, `design_shell_strings.xml`, `design_v2_strings.xml`, `design_work_strings.xml`, `draf_strings.xml`, `google_strings.xml`, `manual_income_strings.xml`, `recap_pdf_strings.xml`, `transaksi_strings.xml`, `work_strings.xml`.

Berkas hasil: `app/src/main/res/values/strings.xml`.

## 3. Irisan B — warna per peran

| Item | Hasil |
|---|---|
| Warna di `colors.xml` | 19 |
| Referensi `R.color` | 19, tidak ada yang hilang atau tidak terpakai |
| Hex di luar `colors.xml` | 0 |
| Nilai palet | Identik dengan 18 nilai unik lama (selisih hanya prefix alpha `FF`) |
| Alpha/state | `DangerSurface`, `SuccessSurface`, `Danger`, `Success`, dan varian outline dipertahankan |
| Pemuat | `RekapTheme.kt` memakai `colorResource`; layar memakai peran `RekapColor` |

Warna yang dipindahkan: `brand_primary`, `brand_accent`, `surface_page`, `surface_card`, `surface_panel`, `surface_info`, `surface_variant`, `surface_low`, `surface_highest`, `text_secondary`, `outline_default`, `outline_hairline`, `status_danger`, `status_danger_container`, `status_success`, `status_success_container`, `status_review`, `text_on_dark`, `on_error_container`.

Sisa konstanta bernama yang bukan hex: `Color.Transparent` (2, sentinel transparan) dan `Color.Unspecified` (1, ikon Google resmi yang tidak boleh ditintai). Tidak ada `Color.White`/`Color.Black` di UI.

## 4. Irisan C — dimensi dan tipografi

| Item | Hasil |
|---|---|
| Dimensi di `dimens.xml` | 82 |
| Referensi `R.dimen` | 82, tidak ada yang hilang atau tidak terpakai |
| Jarak/ikon/radius/target sentuh | `dp` |
| Ukuran huruf/line height | `sp` di XML, dibaca `dimensionResource` lalu `with(LocalDensity.current) { nilai.toSp() }` |
| Tipografi bersama | `RekapTextSize` di `RekapTheme.kt`; layar memakai token tersebut |
| Literal `dp`/`sp` di luar Masuk | `0.dp` tonalElevation dan dua divider `1.dp` (pengecualian) |
| Literal `dp`/`sp` di Masuk | 9 di `AccountScreen.kt`, 3 di `GoogleAccess.kt` — **ditunda** bersama RTF-D12 |

Token baru yang menampung nilai layar: `text_size_amount` 16/24, `text_size_empty_title` 22/28, `text_size_counter` 28/36, `text_size_caption_compact` 12/16, `text_size_body_compact` 14/20, `size_indicator` 20, `size_compact_touch` 40, `stroke_hairline` 1, `stroke_glyph_regular` 2, `stroke_glyph_thin` 1.7.

## 5. Patch per irisan

| Patch | Berkas | Baris | SHA-256 |
|---|---|---|---|
| `docs/frontend-design/patches/RESOURCE_A_STRINGS.patch` | 12 | +339 / −354 | `31B34627D9E3D60138E95A21FF88EE02A23E20990DCFEE33F6E470FA53F94FC2` |
| `docs/frontend-design/patches/RESOURCE_B_COLORS.patch` | 2 | +102 / −49 | `0D54C2D9C1B850B8CA2BF4F1D64A313193DCC683E36422FCE177930584581A82` |
| `docs/frontend-design/patches/RESOURCE_C_DIMENS.patch` | 13 | +525 / −219 | `B1A2625964940B45678319D466AA6C638E81A3B0324866DDBCAA5078B90546C8` |

Urutan penerapan: A → B → C. Patch B memuat `colors.xml` dan perubahan warna `RekapTheme.kt`; patch C memuat `dimens.xml`, token tema, dan ukuran layar.

### Berkas irisan C

- `app/src/main/java/id/ac/rekaptf/navigation/AppNavigation.kt`
- `app/src/main/java/id/ac/rekaptf/ui/components/Components.kt`
- `app/src/main/java/id/ac/rekaptf/ui/components/DesignComponents.kt`
- `app/src/main/java/id/ac/rekaptf/ui/components/WorkComponents.kt`
- `app/src/main/java/id/ac/rekaptf/ui/components/theme/RekapTheme.kt`
- `app/src/main/java/id/ac/rekaptf/ui/directory/DirectoryScreens.kt`
- `app/src/main/java/id/ac/rekaptf/ui/evidence/BatchEvidenceContent.kt`
- `app/src/main/java/id/ac/rekaptf/ui/evidence/EvidenceScreen.kt`
- `app/src/main/java/id/ac/rekaptf/ui/home/HomeScreen.kt`
- `app/src/main/java/id/ac/rekaptf/ui/income/DraftListScreen.kt`
- `app/src/main/java/id/ac/rekaptf/ui/income/TransactionListScreen.kt`
- `app/src/main/java/id/ac/rekaptf/ui/recap/RecapScreens.kt`
- `app/src/main/res/values/dimens.xml`

## 6. Hasil pemeriksaan

| Pemeriksaan | Hasil |
|---|---|
| Parse XML `strings.xml`, `colors.xml`, `dimens.xml`, `themes.xml` | Lulus 4/4 |
| ID ganda string/warna/dimensi | 0/0/0 |
| Nama resource `snake_case` | 0 pelanggaran |
| Referensi resource hilang | 0 string, 0 warna, 0 dimensi |
| Resource tidak terpakai | 0 warna, 0 dimensi |
| Nilai string sebelum/sesudah | 0 selisih |
| Himpunan nilai warna sebelum/sesudah | Identik (18 nilai unik) |
| Keseimbangan kurung 12 berkas Kotlin irisan C | Seimbang |
| `git diff --check` | exit 0 (hanya peringatan LF/CRLF Git) |
| Patch A pada snapshot pra-migrasi | `--check` 0, apply 0, hasil = snapshot A |
| Patch B pada snapshot A | `--check` 0, apply 0, hasil = snapshot B |
| Patch C pada snapshot B | `--check` 0, apply 0, hasil = snapshot C |
| A → B → C pada snapshot pra-migrasi | exit 0, hasil identik dengan snapshot C |
| `AccountScreen.kt` / `GoogleAccess.kt` | Tidak berubah; hash sama dengan snapshot |
| Delta RTF-D12 | `MASUK_WIDTH_600.patch` tetap `D94B2C78…7E86C55A`; tidak tersentuh |

Hash berkas Masuk yang dibekukan:

- `AccountScreen.kt`: `E4B011E55E78B27215E34D09DDDE1A9939169F3A26171F24438EA1C884DF7DE8`
- `GoogleAccess.kt`: `5CE0363FA6DC56DF40EC91BEF5E56197F4141B9FB1B85B584DF54BBFD0312F47`

## 7. Pekerjaan tertunda

1. **Kompilasi Gradle belum dijalankan.** Build dan APK dijalankan pengguna.
2. **QA visual belum ada.** Setelah APK tersedia, bandingkan Masuk, Beranda, Draf, Transaksi, dan Rekap; minimal satu state gagal/kosong; font 1,3; 360 dp, 412 dp, dan 600 dp; serta lanskap.
3. **Masuk belum dimigrasikan.** 9 literal di `AccountScreen.kt` dan 3 di `GoogleAccess.kt` menunggu APK delta RTF-D12 stabil. Setelah itu buat irisan D tanpa mengubah geometri footer.
4. **Commit/push belum diarahkan.** Status tetap ☐ sampai perubahan masuk `rekap-repo` dengan hash yang dapat diperiksa.

## 8. Cara review

1. Terapkan patch pada snapshot pra-migrasi secara berurutan:
   `git apply RESOURCE_A_STRINGS.patch`, lalu `RESOURCE_B_COLORS.patch`, lalu `RESOURCE_C_DIMENS.patch`.
2. Periksa `strings.xml` (355 ID), `colors.xml` (19 warna), dan `dimens.xml` (82 dimensi).
3. Jalankan build pengguna dan bandingkan lima layar pada ukuran/font yang disebut di §7.
4. Setelah APK tersedia, lampirkan bukti visual dan hasil build ke dokumen ini sebelum status dinaikkan.
