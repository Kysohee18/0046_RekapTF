# Irisan 1 — Audit frontend dan referensi desain Stitch

Status I1: **READ-ONLY. Tidak mengubah source code Android. Tidak mengubah dependency. Tidak membuat commit/push.**
Lead: `PASS WITH LIMITS` untuk dua irisan QA sebelumnya; **APK terbaru belum dibuat/diuji** (status historis; lihat pembaruan preview di bawah). Handoff Electric Midnight **bukan** persetujuan untuk implementasi.

**Pembaruan Irisan 2 (5 Des 2026):** C3/dompet dikoreksi dengan UC-10, FR-WAL-01, dan AT-11; token Electric Midnight diterapkan di `RekapTheme.kt`. **Koreksi lanjutan:** B4 dan rencana I2 diselaraskan dengan penundaan font/ikon; keterlihatan border `Hairline` dicatat sebagai **QA visual tertunda**. Bagian audit I1 lain dipertahankan sebagai catatan historis.

**Pembaruan preview I2 (5 Des 2026):** APK I2 dibangun (`assembleDebug`, exit 0), dipasang di `Pixel_8a` API 33, dan screenshot Masuk/Beranda diambil. `Hairline #CDC8D9` vs latar `#F8F7FC` terukur **1,53:1** dan permukaan kartu sama dengan latar; `Outline #827C93` **3,75:1** dipilih hanya untuk dua kartu terdampak (`AccountScreen.kt:94`, `DesignComponents.kt:200`). I2 tetap **`PASS WITH LIMITS`** karena preview terbatas pada Masuk/Beranda, Beranda memakai akun sintetis/empty state, dan alur Google akun baru belum mengirim `businessName` (regresi working tree vs `HEAD`). Bukti: `docs/frontend-design/VERIFIKASI_IRISAN2.md` dan `docs/frontend-design/qa-preview/i2-*.png`.

## 1. Worktree dan perubahan pengguna (baseline)

- Folder: `D:\KULIAH\semester-5\pam\TUBES\rekap-utama`. Root Git cocok. Branch `develop-rekaptf`, HEAD `da4aa375ea7c3db53ad3809d24e349fe1eb2c8fc` (diverifikasi `git rev-parse HEAD`).
- `git status --short --branch`: 32 file modified + untracked (`docs/audit-ux-routing.md`, `docs/fixtures/`, `docs/reports/`, `docs/review-slices/`, `docs/scanner-debug-plan.md`, `docs/sprint-desember-2026.md`, `gradle/gradle-daemon-jvm.properties`). Builder membuat file audit ini dan patch di `docs/review-slices/`. File yang tidak diubah pada I1: seluruh `app/src/**`, Gradle, `jetpack-design`.
- Perbaikan yang dipertahankan: `WorkNavigation.onDeleted = popBackStack()`; `AccountScreen` tanpa `return@onSignIn`; `GoogleSignInAction` `PrimaryAction`; `isShowing` pola+ID; tab `drafts`=`Draf`. Dua patch di `docs/review-slices/` lulus `git apply --reverse --check`, `git diff --check` exit 0 pada sesi QA sebelumnya.
- `rekap-repo` tidak disentuh I1 (inspeksi saja bila diperlukan).

## 2. Referensi yang dibaca (bukti)

- Handoff root aktual: `D:\KULIAH\semester-5\pam\TUBES\jetpack-design\RekapTF_Builder_Handoff` (folder `RekapTF_Builder_Handoff` + zip), **bukan** `jetpack-design/AGENTS.md` langsung. Struktur: `{AGENTS.md, START_HERE.md}`, `design/{stitch(154), screenshots(6), ORIGINAL_BRIEF.txt, REQUIREMENTS.md, SCREEN_MAPPING.md, DESIGN_CONFLICTS.md, Panduan_RekapTF_v0.5.docx}`.
- Dibaca: `RekapTF_Builder_Handoff/AGENTS.md` (instruksi kit; **tidak menimpa** `AGENTS.md` Android), `START_HERE.md`, `design/REQUIREMENTS.md`, `design/DESIGN_CONFLICTS.md`, `design/SCREEN_MAPPING.md` (154 baris), `design/ORIGINAL_BRIEF.txt` lengkap, `Panduan_RekapTF_v0.5.docx` (prarilis; 20 panduan; label final bukan otoritas), 6 PNG screenshots (`masuk_*`, `sesi_berakhir`, `akun_konfirmasi_keluar`), contoh HTML: `beranda_default`, `masuk_utama`, `tambah_pemasukan_floating_menu`, `draf_semua`, `transaksi_semua_dompet`, `rekap_bulanan`, `data_dan_akun_utama`, `dompet_usaha_daftar_aktif`, `tinjau_draf_data_lengkap`, `unggah_bukti_foto_terpilih`, `hasil_batch_draf_siap`, `catat_pemasukan_manual`, `detail_transaksi_manual`, `hasil_batch_pilih_jenis_bukti`, `hasil_batch_mencoba_baca_dengan_ai`, `tinjau_draf_transfer_gagal`, `transaksi_setelah_pencatatan_manual`, `informasi_usaha_belum_diatur`, `tentang_aplikasi_rekaptf`. 154 folder × 1 `code.html` = 154; 6 PNG; no CSS eksternal terpisah (CSS inline + Tailwind CDN di setiap HTML).
- Design token dari setiap HTML (`tailwind.config`): light `light-primary #24213E`, `light-primary-container #E9E5F5`, `light-secondary #625D75`, `light-tertiary #D5FF40`, `light-surface #F8F7FC`, `light-surface-container #EFEDF5`/`-high #E5E1EF`, `light-outline #827C93`, `light-error #BA1A1A`, `error-container #FFDAD6`; `borderRadius xs4 sm8 DEFAULT/md12 lg16 xl28 expressive32 full9999`; spacing `space-1 4 … space-12 48`, `page-margin 16`; Roboto Flex; duration `state-change 120ms, shape-morph 200ms, surface-enter 280ms, surface-exit 180ms`. Dark tokens ada di config tetapi **belum disetujui** (`REQUIREMENTS`, `DESIGN_CONFLICTS`). Semua 154 HTML berisi `light-primary`.
- SRS final dibaca: `D:\KULIAH\semester-5\pam\tubes-pam\aplikasi-rekaptf\docs\SRS_RekapTF_v0_17_Final_Konsolidasi_UseCase_AppendixC.pdf` (+ `.docx`). UC-01..UC-09, FR-ACC/DRF/TRX/CAT/PAY/WAL/RCP, AT-01..AT-10. **SRS §4.1** & B.2.3.* + kontrak routing tugas sebelumnya dipakai sebagai sumber fungsional; **SRS v0.17 ≠ v0.4/Fiber/Go/Baidu**.
- `docs/peta-routing.md`, `docs/audit-ux-routing.md`, `rules.md`, `agent.md`, log, backlog sprint: `docs/sprint-desember-2026.md`, `docs/reports/**`.
- Skill `using-chrisbanes-skills`: **tidak terpasang** di workspace. Katalog menemukan `chrisbanes/skills@using-chrisbanes-skills`, tetapi instalasi membutuhkan persetujuan Lead; pola Compose repo dipakai.

## 3. Frontend existing (sumber aktual)

| Area | Composable / file | Route / state |
|---|---|---|
| Theme | `ui/components/theme/RekapTheme.kt` | `lightColorScheme` paksa terang; `RekapColor` PRD v1.0 (**bukan** Electric Midnight); dark tidak diberlakukan |
| Typography | `RekapTheme.kt` | fallback sistem; **Inter belum; Roboto Flex belum** |
| Shared | `ui/components/{Components,DesignComponents,WorkComponents}.kt` | `PrimaryAction` (min 54dp), `SecondaryAction`, `LabeledInput`, `ScreenBar`, `InfoPanel`, `StatusBadge`, `HeroSummary`, `LedgerRow`, `ActionRow`, `ChipSelector`, `EmptyState`, `WorkFeedback`, `ChoiceField`, `DeleteConfirmation` |
| Navigation | `navigation/AppNavigation.kt` + `WorkNavigation.kt` | `home/drafts/transactions/recap` tab (belum `+` tengah); `sign-in`, `data-account`, `evidence`, `drafts/{id}`, `transactions/{id}`, `transactions/manual`, `saved-recaps`, `saved-recaps/{id}`, `recap/saved-recaps/{id}`, `snapshot`, `categories`/`payers` + `/{recordId}` |
| Auth | `ui/account/{AccountScreen,GoogleAccess,AccountViewModel,AccountGateway}.kt`, `data/GoogleSignIn.kt` | Google-only + link password; `state.busy/error/linkPrompt`; **halaman privasi tidak ada** |
| Evidence | `ui/evidence/{EvidenceScreen,BatchEvidenceContent,EvidenceBatchViewModel}.kt`, `data/EvidenceReader.kt`, `data/EvidenceText.kt` | ML Kit; up to 10; `BatchImage.uri/result/draftId`; `Unsupported/Unreadable`; **tanpa `CobaBacaAI`, `pilih jenis`, `transfer status`** |
| Draf/Transaksi | `ui/income/IncomeScreens.kt`, `data/{IncomeModels,RekapRepository}.kt`, `ui/components/DatePickerField.kt` | `IncomeListRoute`, `IncomeForm`, `IncomeDetails`; `manualRequestId`; `ledgerRevision` |
| Rekap | `ui/recap/RecapScreens.kt`, `data/{RecapPdf,SnapshotFiles}.kt` | `RecapRoute`, `SnapshotRoute`, `SavedRecapListRoute`, `SavedRecapEditorRoute`; `RangeFields` |
| Master data | `ui/directory/{DirectoryScreens,DirectoryViewModels}.kt`, `ui/home/HomeScreen.kt` (`DataAccountScreen`) | `DirectoryListRoute/Editor`; `Data dan akun` |
| Dompet | **tidak ada** di Kotlin/strings (grep `wallet\|dompet\|Wallet` di `app/src/main` = tidak ada hasil, diverifikasi ulang Irisan 2) | SRS UC-10/FR-WAL-01/AT-11 menetapkan kebutuhan; kontrak backend `walletId`/`wallet_ref` ada di SRS, pemakaian Android belum |
| Backlog | `docs/sprint-desember-2026.md` | 1.13/1.14 test APK tertunda |

Tidak ada `wallet`/`dompet` di `app/src/main/java/**` (grep kosong).

## 4. Screen mapping (dimampatkan — 154 referensi = state)

Status: `EXISTING` (ada, pertahankan) · `REFINE` (visual) · `IMPLEMENT` (UI belum, cakupan disetujui) · `STATE` (varian) · `SYSTEM` (native) · `REVIEW` (keputusan Lead) · `HOLD` (jangan implement).

| Grup Stitch (folder) | Jumlah | Composable existing / diusulkan | Route | SRS | Status |
|---|---:|---|---|---|---|
| `beranda_default` | 1 | `HomeScreen`/`loadHome` | `home` | UC-08 | REFINE |
| `draf_semua/perlu_ditinjau/kosong/memuat/gagal/pencarian_kosong` | 7 | `IncomeListRoute(drafts)` | `drafts` | UC-04 | EXISTING/REFINE + STATE |
| `transaksi_semua_dompet/rekening_usaha/pilih_periode/rentang/pilih_dompet/filter_kosong/pencarian/memuat/gagal/kosong/setelah_*` | 13 | `IncomeListRoute(!drafts)` + `RangeFields` | `transactions` | UC-06 | REFINE; **filter `walletId` tidak ada** |
| `rekap_bulanan/harian/mingguan/rentang/pilih_*/kosong/memuat/gagal/setelah_perubahan` | 13 | `RecapRoute`/`RangeFields` | `recap` | UC-08 | REFINE; **dompet filter tidak ada** |
| `dompet_usaha_*` | 9 | **belum ada di Android** (grep ulang Irisan 2: tidak ada `wallet/dompet/Wallet` di `app/src/main`) | — (direncanakan dari Beranda & Data dan akun) | UC-10, FR-WAL-01, AT-11 | **IMPLEMENT — irisan fungsional berikutnya** (keputusan Lead, §9 C3); bukan HOLD |
| `rekap_tersimpan_*/rekap_simpan_filter` | 8 | `SavedRecapListRoute/EditorRoute` | `saved-recaps` | UC-08 | REFINE (tanpa dompet) |
| `ekspor_pdf_*` (5), `buka_berkas_*` (4) | 9 | `RecapExportViewModel`, `RecapRoute`, `SnapshotRoute`, `RecapPdf`, `SnapshotFiles` | `recap`, `snapshot` | UC-09 | EXISTING; `PdfPreviewScreen` **tidak ada** (SYSTEM `CreateDocument` ada) |
| `unggah_bukti_*` | 5 | `EvidenceRoute` | `evidence` | UC-03 | REFINE |
| `hasil_batch_*` | 10 | `BatchEvidenceContent`/`EvidenceBatchViewModel` | `evidence` | UC-03 | REFINE sebagian; `pilih_jenis/mencoba_baca_ai` = **REVIEW** |
| `tinjau_draf_*` | 13 | `IncomeForm`/`IncomeDetails` | `drafts/{id}` | UC-04/UC-05 | REFINE; transfer/wallet = REVIEW |
| `catat_pemasukan_*` | 9 | `IncomeForm` manual | `transactions/manual` | UC-06 | REFINE; **dompet penerima tidak ada** |
| `tambah_pemasukan_floating_menu/dari_draf/dari_rekap_terfilter` | 3 | **belum ada** (bottom nav 4 item) | `+` tengah | UC-03/06 | **IMPLEMENT** |
| `detail_transaksi_*`, `ubah_transaksi_*` | 11 | `IncomeDetails`/`IncomeForm` | `transactions/{id}` | UC-06 | REFINE; `source`/`preview bukti` terbatas |
| `kategori_*`, `data_usaha_*` | 17 | `DirectoryScreens` (Category) | `categories` | UC-07 | REFINE |
| `pembayar_*`, `catat_pemasukan_pilih_pembayar` | 11 | `DirectoryScreens` (Payer) dibuat pengguna existing | `payers` | UC-07 | **REVIEW** (lihat 9) |
| `data_dan_akun_utama`, `akun_konfirmasi_keluar` | 2 | `DataAccountScreen`; **logout langsung** `account::signOut`, tanpa dialog | `data-account` | UC-01/02 | REFINE; dialog = IMPLEMENT UI |
| `informasi_akun_detail`, `informasi_usaha_*` (5), `kebijakan_privasi_*`, `tentang_*` | 8 | — | — | — | **HOLD** |
| `masuk_utama/memproses/gagal`, `sesi_berakhir` | 4 | `AccountScreen`/`AccountState` | `sign-in` | UC-01/02 | REFINE/STATE |
| `masuk_pilih_akun_google`, `sistem_android_photo_picker`, `sistem_simpan_pdf`, `sistem_pilih_berkas_laporan` | 4 | `GoogleSignIn`, `PickVisualMedia`, `CreateDocument`, `OpenDocument` | SYSTEM | UC-01/03/09 | SYSTEM |

Total grup: 154. **Dilarang:** jangan implement HOLD; jangan hapus payer tanpa keputusan.

## 5. Component inventory existing

| Komponen | Lokasi | State/viewModel |
|---|---|---|
| `PrimaryAction` (54dp), `SecondaryAction`, `LabeledInput` | `ui/components/Components.kt` | `enabled` |
| `ScreenBar`, `PageTitle`, `HeroSummary`, `LedgerRow`, `ActionRow`, `ChipSelector`, `EmptyState`, `InfoPanel`, `StatusBadge`, `StepRow`, `DatePickerField`, `ChoiceField` | `DesignComponents.kt`, `DatePickerField.kt`, `WorkComponents.kt` | `WorkState` |
| `IncomeCard`, `IncomeForm`, `IncomeDetails`, `FilterSummary` | `ui/income/IncomeScreens.kt` | `WorkViewModel`, `ledgerRevision` |
| `RangeFields`, `RecapPage` | `ui/recap/RecapScreens.kt` | `RecapRequest`, `RecapExportViewModel` |
| `BatchEvidenceContent` | `ui/evidence/BatchEvidenceContent.kt` | `EvidenceBatchState` |
| Belum ada | — | `AddIncomeMenu`/FAB `+`, `WalletCard/List/Detail/Form/Picker`, `PdfPreviewScreen`, `ReportFileViewer` (buka PDF via VIEW), `TransferStatusBadge`, `JenisBuktiPicker`, `CobaBacaAI`, logout dialog, splash |

## 6. Design token inventory (kondisi sebelum I2; token sudah diterapkan)

Dibandingkan §5 penugasan vs theme existing (`RekapTheme.kt`):

| Token | Electric Midnight (Stitch/penugasan) | Existing |
|---|---|---|
| Primary | `#24213E` | `RekapColor.Ink #00262B` |
| OnPrimary | `#FFFFFF` | `Background #F8FAF8` |
| PrimaryContainer | `#E9E5F5` | `Accent #ABFFAE` (dipakai hero amount/list) |
| Secondary | `#625D75` | `secondary #315C50` |
| Tertiary | `#D5FF40` | `tertiary Success #0B664A` |
| Background/Surface | `#F8F7FC` | `Background #F8FAF8`, `Surface #FFFFFF` |
| SurfaceContainer | `#EFEDF5` / High `#E5E1EF` | `Panel #F1F4F2`, `surfaceVariant #E3EAE6` |
| Outline | `#827C93` / Variant `#CDC8D9` | `Outline #CED9D6`, `Hairline #E2E8E6` |
| Error | `#BA1A1A` / Container `#FFDAD6` | `Danger #B42318`, `DangerSurface #FFF0E9` |
| Radius | `xs4 sm8 12 lg16 xl28 expressive32 full` | `Square0 Panel2 TransactionCard2 DraftCard4 Badge3` |
| Spacing | `4,8,12,16,24,32,48; page-margin 16` | `Page24 Section20 Auth22 Card16 Tight12 Small8 Micro4` |
| Font | Roboto Flex | fallback sistem; tidak ada `res/font` |
| Icon | Material Symbols Rounded | tidak ada resource; tab glyph `Canvas` custom |
| Durasi | 120/200/280/180ms | Nav `tween180/200/150/180` |

**Risiko I2:** mengganti token global mengubah seluruh halaman yang belum dikonversi; wajib preview per screen, bukan edit token global massal tanpa gate.

### 6.1 Pemetaan token I2 (terimplementasi di `RekapTheme.kt`)

Sumber nilai: `tailwind.config` pada `beranda_default` dan `masuk_utama` (154 HTML memakai konfigurasi light yang sama) serta tabel token §5 penugasan. Nama token lama dipertahankan agar pemanggil tidak berubah.

| Peran | Token | Nilai I2 | Sumber / catatan |
|---|---|---|---|
| Latar halaman | `Background` | `#F8F7FC` | `light-surface` |
| Permukaan kartu/input | `Surface` | `#FFFFFF` | `surface-container-lowest`/putih Stitch; dipertahankan untuk keterbacaan (deviasi dicatat) |
| Panel | `Panel` | `#EFEDF5` | `light-surface-container` |
| Teks utama | `Ink` | `#24213E` | `light-on-surface` / `midnight-purple` |
| Teks pendukung | `MutedText` | `#625D75` | `light-on-surface-variant` / `light-secondary` |
| Aksi utama | `PrimaryAction` | kontainer `inverseSurface #24213E`, teks `inverseOnSurface #F8F7FC` | `bg-midnight-purple`/`light-primary`; tombol Google Stitch berupa pill putih = deviasi layar, ditunda ke I4/I7 |
| Aksen di permukaan gelap | `Accent` | `#D5FF40` | `electric-lime`/`light-tertiary`; tidak dipakai sebagai teks di latar terang |
| Permukaan info | `InfoSurface` | `#E9E5F5` | `light-primary-container`/soft-lavender |
| Garis tepi | `Outline` | `#827C93` | `light-outline` |
| Garis buku besar | `Hairline` | `#CDC8D9` | `light-outline-variant` |
| Error | `Danger` / `DangerSurface` | `#BA1A1A` / `#FFDAD6` | `light-error` / `error-container` |
| Sukses | `Success` / `SuccessSurface` | `#0B664A` / `#E3F1E9` | dipertahankan; Electric Midnight tidak punya token sukses dan lime bukan sukses (§5.3) |
| Status perlu ditinjau | `LocalListStatus` | `#684515` | dipertahankan; tidak ada token warning pada palet |
| Disabled | Material default (alpha) | — | tidak ada token disabled eksplisit di Stitch; state tetap dibedakan melalui alpha |
| Bentuk | `Square`/`Panel`/`TransactionCard`/`DraftCard`/`Badge` | 4/12/16/16/999 dp | `xs 4`, `md 12`, `lg 16`, `full`; `Shapes` 4/8/12/16/28 |
| Jarak | `Page`/`Section`/`Auth`/`Card`/`Tight`/`Small`/`Micro` | 16/24/24/16/12/8/4 dp | `page-margin 16`, `space-6 24`; nilai lain tetap kelipatan 4 |

Radius `expressive 32` belum dipakai karena belum ada komponen hero yang dikonversi; token khusus hero ditunda ke I4 (dicatat di komentar `RekapShape`). Font Roboto Flex, ikon Material Symbols, dan dark theme tetap ditunda sesuai keputusan Lead.

Catatan I2: `MaterialTheme.colorScheme.surface` kini sama dengan latar (`#F8F7FC`). Keterlihatan batas kartu yang memakai `surface` + border `Hairline` (mis. `CompositionTile`, kartu Masuk) **belum diverifikasi visual pada APK** dan dicatat sebagai **QA visual tertunda**. Pengukuran WCAG: Hairline `#CDC8D9` vs latar **1,53:1** (di bawah ambang 3:1 untuk batas komponen); Outline `#827C93` vs latar **3,75:1**. Simulasi token 412×915 tersedia di `docs/frontend-design/qa-preview/simulasi-masuk.png` dan `simulasi-beranda.png` — **bukan screenshot APK**, layout disederhanakan. Jika kontras batas kurang, penyelarasan permukaan kartu (`surfaceContainerLowest`/`Panel`) atau border `Outline` masuk I3/I4; keputusan menunggu Lead.

## 7. Dependency assessment (existing, bukan izin upgrade)

`gradle/libs.versions.toml`: AGP `9.2.1`, Kotlin `2.2.10`, Compose BOM `2026.09.00`, Material3 via BOM (`androidx.compose.material3:material3`), Navigation `2.9.5`, Lifecycle `2.9.4`, Activity Compose `1.10.1`, ML Kit `16.0.1`, desugar `2.1.5`, Credentials `1.6.0`, googleid `1.1.1`, JUnit `4.13.2`. Tidak ada `material-icons`, `font`, `coil`, `accompanist`. **Material 3 Expressive `FloatingToolbar`/menu expandable: belum diverifikasi pada BOM ini** — cache Gradle lokal tidak ada untuk konfirmasi API. Opsi aman I3: `NavigationBar` existing + item tengah `+` + `DropdownMenu`/overlay scrim custom (aksesibel), bukan upgrade BOM.
Font: Roboto Flex variabel belum ada; perlu lisensi + file + `res/font` terpisah (I2).

## 8. Existing UI state dan callback assessment

- Auth: `AccountState(businessName,busy,error,linkPrompt)`; `continueWithGoogle`, `linkGoogle`, `signOut`, `sessionExpired`; `GoogleSignInAction` `enabled=!busy && !googleRequesting && configured`. **Tidak ada** splash, `network failure` terpisah, `session refresh failure` state, `logout confirmation` dialog.
- Draft/Transaction: `WorkViewModel` (`busy/error/value/tag/outcome`); `IncomeListRoute` query/filter/periode (`appliedFrom/To`); `IncomeForm` validasi `amount>0`, `parseDate`, `manualRequestId`; `converted` tidak editable. **Tidak ada** `walletId` di `Income` UI/form/filter, **tidak ada** `transferStatus`/`source preview`.
- Evidence: `EvidenceReader.extract` ML Kit → `extractStructured` tanpa AI; `fillMissingFields` potongan; fallback utuh bila struktur tidak terpetakan; `BatchResult` per gambar + `Unknown` break pada `Exception` non-`EvidenceError`. **Tidak ada** `CobaBacaAI`, picker jenis, `transfer` gagal/tertunda di form (backend menolak di `EvidenceText` lokal).
- Recap: `RecapRequest(savedId,period,ledger)`; `readySnapshot` `tag==active && !loading && error==null`; `RecapExportViewModel.receive` cek identitas beku; snapshot JSON read-only.
- Master data: `DirectoryListViewModel/EditorViewModel`; hapus ditolak = form/error tetap. Panduan tidak ada di UI (hanya DOCX).

## 9. Konflik desain terhadap SRS (tidak diputus Builder)

| # | Konflik | SRS | Stitch | Existing | Klasifikasi |
|---|---|---|---|---|---|
| C1 | Onboarding 3 layar | SRS tidak mewajibkan; Google-only | carousel Pengenalan | tidak ada; langsung sign-in | **REVIEW** — jangan invent; REQUIREMENTS menghapus. |
| C2 | CTA pencatatan ganda | §4.1/UC-03/06 tidak mensyaratkan FAB | Beranda/Draf/Transaksi/Rekap `Tambah bukti`/`Catat pemasukan` + FAB `+` | Beranda/Draf/Transaksi tombol | **REVIEW/REFINE** — REQUIREMENTS: `+` saja, hapus duplikat (keputusan Lead final). |
| C3 | **Dompet usaha** | **UC-10 Kelola Dompet Usaha** (B.2.3.10) + **FR-WAL-01** + **AT-11**: Android menyediakan Dompet usaha dari **Beranda** dan **Data dan akun** untuk tambah, lihat, ubah, tetapkan utama, dan arsip; Lihat transaksi membuka riwayat dengan filter dompet; backend menyediakan dompet bawaan dan menolak referensi akun lain atau dompet arsip untuk catatan baru. | 9 frame dompet + picker + filter | **Gap Android:** tidak ada `Wallet*` composable/route, `Income` tanpa `walletId`, tidak ada pemilihan dompet saat mencatat, tidak ada filter dompet di Transaksi/Rekap (grep ulang I2: 0 hasil). | **IMPLEMENT — irisan fungsional berikutnya** (keputusan Lead §15). Bukan HOLD; backend tidak diubah. |
| C4 | **Panduan penggunaan** | SRS hanya dokumentasi penyerahan, bukan halaman | `data_dan_akun_utama` item (placeholder) | tidak ada | **REVIEW** — REQUIREMENTS: entry placeholder. |
| C5 | **Pembayar** | UC-07 `Manage Categories and Payers` | REVIEW | `Payers` ada (existing) | **PERTAHANKAN** existing sampai Lead putuskan; jangan hapus/ekspansi. |
| C6 | **Coba baca dengan AI** | UC-03: ML Kit → potongan → fallback utuh; jenis tidak dikenali + teks kosong = **tugas OCR terpisah** (Lead) | `hasil_batch_pilih_jenis_bukti` + `mencoba_baca_dengan_ai` | tidak ada | **REVIEW/HOLD** — jangan implement pada frontend. |
| C7 | Masuk | UC-01 Google; link lama verifikasi | `masuk_utama` label “Lanjutkan dengan Google” + privasi | “Masuk dengan Google” | REFINE — label final penugasan. |
| C8 | `sesi_berakhir` | UC-02 refresh gagal sementara pertahankan `Coba lagi` | frame terpisah | `session_expired` → sign-in; refresh jaringan = error+retry di layar | **REVIEW** — frame tidak boleh menimpa sesi. |
| C9 | **Informasi akun/usaha, privasi, tentang** | tidak ada UC | 8 frame | tidak ada | **HOLD**. |
| C10 | PDF viewer/preview | UC-09 `ACTION_CREATE_DOCUMENT`/`ACTION_OPEN_DOCUMENT` | `PdfPreviewScreen`/`ReportFileViewer` halaman penuh | `CreateDocument` + `ACTION_VIEW` PDF; JSON read-only list | **REVIEW** — viewer penuh bukan route; pertahankan SYSTEM. |
| C11 | Dark theme | SRS tidak mensyaratkan | token dark di config | paksa terang | **HOLD** sampai Lead setujui. |
| C12 | Filter dompet | UC-10/FR-WAL-01/AT-11: riwayat transaksi dan rekap memakai filter dompet | filter dompet di Transaksi/Rekap | hanya periode | **Bagian dari irisan dompet** (C3); bukan perubahan I2. |

## 10. Daftar blocker frontend

1. **B1 Dompet:** kebutuhan SRS UC-10/FR-WAL-01/AT-11 belum terintegrasi di Android: tidak ada `Wallet*` composable/route, `walletId` di model/form/filter, pemilihan dompet, atau filter riwayat/rekap. **Bukan blocker I2;** dikerjakan sebagai irisan fungsional berikutnya.
2. **B2 FAB `+` + menu:** tidak ada expandable menu; bottom nav 4 item tanpa tengah `+`. **I3B.**
3. **B3 Coba baca AI:** callback/state tidak ada; **jangan** buat tombol palsu/sukses palsu. **REVIEW.**
4. **B4 Roboto Flex + Material Symbols:** belum ada di Gradle/resources. **Ditunda dari I2** sesuai keputusan Lead: I2 hanya token warna/bentuk/jarak; font dan ikon menunggu sumber, lisensi, dan persetujuan, lalu dikerjakan pada irisan tipografi/ikon tersendiri. Bukan blocker I2.
5. **B5 PdfPreview/ReportViewer:** hanya SYSTEM; framing halaman penuh butuh keputusan route. **REVIEW.**
6. **B6 Logout dialog/sesi berakhir/network:** state tidak terpisah. **I7.**
7. **B7 Panduan:** konten DOCX ≠ halaman; visual HOLD. **I7C REVIEW.**
8. **B8 Material3 Expressive:** kompatibilitas `FloatingToolbar`/motion belum diverifikasi pada BOM `2026.09.00`; jangan upgrade. **I3.**
9. **B9 APK tertunda:** build pengguna belum; visual QA tidak dapat diklaim. **I8.**

## 11. Rencana implementasi per irisan (usulan, menunggu Lead)

Rencana rinci 300 unit per halaman: `docs/frontend-design/RENCANA_PER_HALAMAN.md` (PLAN ONLY; belum ada commit).

- **I2 Design system (token-only, selesai):** token Electric Midnight terpusat di `RekapTheme.kt` (tanpa theme kedua); shape/spacing; **Roboto Flex dan Material Symbols ditunda** ke irisan tersendiri setelah sumber/lisensi disetujui; dark tetap HOLD. *Gate:* hanya perubahan tema; preview/visual compare belum tersedia → **QA visual tertunda**.
- **I3 Shared + navigasi:** `ScreenBar`/top bar, tombol, `IncomeSummaryCard`, `TransactionRow`/`DraftRow` (reuse `LedgerRow`), search, chips; 3A `NavigationBar` 4 + `+`; 3B expandable menu (scrim, back, singleTop `isShowing`). *Gate:* origin/filter/search/scroll; back stack.
- **I4 Halaman utama:** 4A Beranda, 4B Draf, 4C Transaksi, 4D Rekap sub-irisan terpisah.
- **I5 Pencatatan:** 5A unggah (tanpa ubah `EvidenceReader`), 5B tinjau draf, 5C manual, 5D detail.
- **I6 Dompet/laporan:** **irisan fungsional berikutnya** sesuai keputusan Lead — layar dompet (aktif/arsip/utama/tambah/ubah), pemilihan dompet saat mencatat, filter riwayat/rekap, dan PDF terkait AT-11. Kontrak backend existing; tidak diubah.
- **I7 Auth/Data:** 7A label/branding Google + state; 7B Data dan akun; 7C master data/panduan (REVIEW).
- **I8 Visual QA:** viewport 412×915 dp, screenshot compare, klasifikasi Critical/Major/Minor/Accepted deviation; regression APK.

## 12. Acceptance criteria (per irisan)

- I2: token terpusat, kontras diperiksa dari nilai token (bukan screenshot), preview/visual compare belum tersedia → **QA visual tertunda**; tidak ubah navigation/business.
- I3: `+` bukan destination; menu hanya **Unggah bukti** + **Catat manual**; tutup = tombol/scrim/Back; destination aktif dipertahankan; ketukan cepat satu tujuan; `saveState/restoreState`; tidak ada CTA redundan.
- I4–I7: state loading/empty/no-results/error/success dari callback nyata; pemulihan kontekstual SRS dipertahankan; tidak ada data sintetis produksi.
- I8: bukti screenshot perbandingan; perbedaan dicatat; **pixel-perfect tidak diklaim tanpa bukti**.

## 13. Metode visual verification (usulan)

Per irisan: HTML referensi → render 412×915 → Compose Preview/emulator data sintetis sama → bandingkan berdampingan → klasifikasi C/M/Minor/Accepted → perbaiki C/M → dokumentasikan sisa. **Tidak menjalankan Gradle/APK pada I1/I2** (aturan proyek: pengguna). Screenshots handoff hanya 6 auth; sisanya render HTML manual oleh Lead bila diizinkan.

## 14. Pemisahan diff dan commit (usulan)

`refactor(ui): pusatkan token electric midnight` · `refactor(ui): sesuaikan komponen bersama` · `feat(ui): implementasikan expandable action menu` · `refactor(ui): sesuaikan tampilan beranda` · `refactor(ui): sesuaikan tampilan daftar draf` · `refactor(ui): sesuaikan tampilan transaksi` · `refactor(ui): sesuaikan tampilan rekap` · `feat(ui): sesuaikan tampilan ungah bukti` · `refactor(ui): sesuaikan tampilan tinjau draf` · `refactor(ui): sesuaikan tampilan catat manual` · `refactor(ui): sesuaikan tampilan dompet usaha` (irisan fungsional berikutnya) · `refactor(ui): sesuaikan tampilan autentikasi` · `docs: audit frontend stitch`. **Tanpa trailer.** Lead commit/push. Jangan stage menyeluruh; hunk pengguna di file sama dipisahkan.

## 15. Keputusan Lead (Irisan 2)

| Area | Keputusan Lead | Status di audit |
|---|---|---|
| Navigasi | Empat tab tetap. Tombol `+` tengah membuka **Unggah bukti** dan **Catat manual**; menutup panel mempertahankan tab dan filter. CTA duplikat dirapikan setelah jalur `+` berfungsi. | Dicatat; implementasi di I3, bukan I2. |
| Dompet usaha | Irisan Android tersendiri: layar dompet, pemilihan dompet saat mencatat, filter riwayat dan rekap sesuai SRS. | C3/B1/I6 dikoreksi ke UC-10/FR-WAL-01/AT-11. |
| OCR dan AI | **Coba baca dengan AI** dikerjakan bersama alur OCR: gambar valid + OCR kosong + jenis belum dikenali → pilih Struk/Bukti Livin' → tombol. Tampilkan saat jalur berfungsi. | C6 tetap REVIEW/HOLD; tidak diimplementasikan di I2. |
| Akun dan sesi | Pertahankan perbaikan tombol Google/navigasi. Gangguan sementara mempertahankan sesi + **Coba lagi**; refresh ditolak/kedaluwarsa → masuk kembali; **Keluar akun** tetap tersedia. | C8 dicatat; state logout dialog/sesi di I7. |
| Pembayar | Pertahankan UC-07; pembayar milik akun, tautan transaksi opsional. | C5 tetap PERTAHANKAN. |
| PDF dan panduan | Pertahankan pemilih/penampil PDF Android. Panduan mengacu ke SharePoint SRS §2.6.3; DOCX Stitch hanya referensi desain. | C10 tetap SYSTEM; C4 tidak menjadi halaman baru. |

## 16. Sisa keputusan terbuka untuk Lead

1. **CTA pencatatan ganda:** kapan tepatnya tombol normal di Beranda/Draf/Transaksi/Rekap dirapikan setelah jalur `+` (I3) berfungsi?
2. **Roboto Flex + Material Symbols:** sumber/lisensi untuk `res/font` dan paket ikon; belum dipasang.
3. **Dark theme:** tetap HOLD?
4. **PdfPreview/ReportViewer halaman penuh:** route baru atau tetap SYSTEM saja?
5. **Irisan berikutnya:** setelah koreksi audit ini, apakah lanjut ke I3 (navigasi/shared components) atau irisan fungsional dompet lebih dulu? Font/ikon tetap di luar I2.

## Pernyataan I1 dan pembaruan I2

- I1: inspeksi source terpisah dari build/APK. **Belum build Gradle, belum Compose Preview screenshot, belum visual compare.**
- I2: hanya `RekapTheme.kt`, audit ini, dan entri log yang berubah. **Tidak ada edit Gradle, font, ikon, dark theme, callback, route, back stack, autentikasi, evidence flow, atau API.**
- Pemeriksaan I2: `git diff --check` exit 0; grep `wallet|dompet|Wallet` di `app/src/main` = 0 hasil; seluruh pemakaian `RekapColor.Accent` berada di permukaan `inverseSurface` atau sebagai latar dengan teks `Ink`.
- **Belum diuji:** Gradle/APK, Compose Preview screenshot, visual compare 412×915, TalkBack/keyboard/rotasi, staging. **QA visual dan runtime tertunda.**
- **Berhenti di sini. READY FOR REVIEW Irisan 2; menunggu Reviewer independen dan keputusan Lead.**
