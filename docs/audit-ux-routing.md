# Audit awal UX dan routing RekapTF

Status: inspeksi sumber. Belum build Gradle/APK oleh Builder.  
Folder kerja: `D:\KULIAH\semester-5\pam\TUBES\rekap-utama`.  
Cabang: `develop-rekaptf`. HEAD awal: `da4aa375ea7c3db53ad3809d24e349fe1eb2c8fc`.  
Acuan terkini: SRS v0.17 Final (`SRS_RekapTF_v0_17_Final_Konsolidasi_UseCase_AppendixC.docx`, Bagian 3, §4.1, Lampiran B), bukan SRS v0.4/Fiber/Go/Baidu pada teks historis. Backend acuan kontrak: Express `RekapTF-backend-express-main`. Keputusan platform: Kotlin, Jetpack Compose, Navigation Compose, ML Kit, DeepSeek Vision via Express.

## Kondisi awal dan perubahan checkout

- Root Git `D:\KULIAH\semester-5\pam\TUBES\rekap-utama`. Ada perubahan pengguna yang belum di-commit. Builder tidak me-revert.
- Berkas yang sudah dikerjakan pengguna dan tidak ditimpa: `README.md`, `agent.md`, `app/build.gradle.kts`, `data/EvidenceReader.kt`, `data/EvidenceText.kt`, `data/RekapRepository.kt`, `navigation/AppNavigation.kt`, `navigation/WorkNavigation.kt`, `ui/account/AccountGateway.kt`, `ui/account/AccountScreen.kt`, `ui/account/AccountViewModel.kt`, `ui/evidence/EvidenceScreen.kt`, string resources `batch_evidence_strings`, `design_work_strings`, `google_strings`, `strings`, tes `EvidenceTextTest`, `AccountViewModelGoogleTest`, `backend/README.md`, `docs/device-test-a9d1888.md`, `log-kerja.md`, `rules.md`, untracked `docs/fixtures/`, `docs/scanner-debug-plan.md`, `docs/sprint-desember-2026.md`, `gradle/gradle-daemon-jvm.properties`.
- Perbedaan checkout penting vs catatan audit lama: `AppNavigation` sudah hanya Masuk dengan Google (rute `register` dihapus); `WorkNavigation` sudah memuat hapus = `popBackStack()` tanpa `showTransactions()`. Perbaikan lokal di `WorkNavigation.kt` dipertahankan: setelah hapus transaksi sukses, tutup detail dan kembali ke halaman asal; detail dari Beranda/Rekap tidak dialihkan ke tab Transaksi.
- Pemilihan banyak bukti (hingga 10, `EvidenceBatchViewModel`, `BatchEvidenceContent`), input manual (`transactions/manual`), dan ekspor PDF (`RecapExportViewModel`, `RecapPdf`, `SnapshotFiles`) **sudah ada** di checkout ini; audit lama yang menyebut belum lengkap di snapshot main tidak berlaku. Periksa kondisi sekarang sebelum membuat ulang.
- `docs/peta-routing.md` sudah memetakan rute. Builder menyesuaikan, tidak membuat rute baru di luar kontrak.

## Rute yang sudah benar (inspeksi sumber)

- Empat tab: `home`, `drafts`, `transactions`, `recap` (`RootTab`). `openRoot` memakai `launchSingleTop`, `saveState`, `restoreState`, `popUpTo(Home)`, `restoreState`, dan return lebih awal bila tab sudah aktif → tidak ada root ganda. State `rememberSaveable` + `saveState` mempertahankan filter/pencarian.
- Masuk `sign-in` akar grafik autentikasi; setelah `businessName != null`, `HomeNavigation` dibuat dan grafik lama dibuang. Keluar (`signOut`) dan `sessionExpired` → `businessName == null` → `AccountNavigation` baru `startDestination=sign-in`. Back tidak membuka halaman akun lama.
- `RekapRepository.authenticated`: pada 401 coba `POST /v1/auth/refresh`; sukses `retry`; hanya `ApiError` 401 pada refresh → `session=null` + `SessionExpired`. Gangguan jaringan/API sementara saat refresh tidak menghapus sesi; `WorkViewModel` menampilkan error + retry.
- `EvidencePath` (`evidence`) dari Beranda/Draf; `back=popBackStack`. `BackHandler` hanya aktif saat `state.busy || batchState.busy`. `WorkOutcome.Draft` async hanya diproses bila `nav.currentBackStackEntry == entry`.
- Satu bukti → `showDrafts()` + `drafts/{id}`; `showDrafts` `popBackStack(DraftsPath, inclusive=false)` dulu, fallback `navigate(DraftsPath) popUpTo(EvidencePath inclusive=true)`. Back ke `drafts`, tanpa membuka ulang pemrosesan.
- Batch: status per gambar `Pending/Processing/Saved/Unreadable/Unknown`; satu gambar gagal tidak menghentikan lainnya (`catch` per indeks); `Unknown` tidak dipandang ganda; bisa hentikan setelah gambar aktif. `onBatchDrafts` ke `drafts`.
- Konfirmasi draf `WorkOutcome.Confirmed` → `popBackStack(DraftsPath)` + `navigate(TransactionsPath) popUpTo(home)` + `openIncome(id)`. Back sampai `transactions`; form konfirmasi dilepas.
- Manual `transactions/manual`; `manualRequestId` `rememberSaveable`; validasi `amount > 0` + `parseDate`; `POST /v1/transactions` `requestId`; retry operasi sama mempertahankan `requestId`; `WorkOutcome.Confirmed`. Manual dari Transaksi: `popBackStack` + `openIncome`. Back ke `transactions`.
- Detail `transactions/{id}` dari `home`, `transactions`, `recap`, `recap/saved-recaps/{id}`; `back=popBackStack`. `onDeleted` `popBackStack()`. `repository.deleteIncome` menaikkan `ledgerRevision`; `ON_RESUME` + `ledgerRevision` memuat ulang.
- Kategori/pembayar `categories`, `payers`, `categories/{recordId}`, `payers/{recordId}`, `new`. `onComplete` `popBackStack` hanya bila `nav.currentBackStackEntry == backStackEntry`. Gagal simpan `DirectoryEditorViewModel` tidak `completed`, form tetap, error tampil.
- Hapus kategori/pembayar ditolak: `repository.delete` error → `_state=current.copy(error=...)`, `completed` tidak diset, tidak `popBackStack`, pesan/`detail` server tampil.
- Rekap `recap`, `recap/saved-recaps/{id}`, `saved-recaps`, `saved-recaps/{id}`, `snapshot`. Periode `rememberSaveable`. `WorkViewModel.refresh` mempertahankan nilai lama + error. `ledgerRevision`. `recap.fetch` selalu periode terapan, bukan tanggal sementara.
- PDF `CreateDocument` `CreateDocument("application/pdf")`. Batal `uri == null` → `RecapExportState()`, tidak ada pesan sukses, periode tidak diubah, konteks tetap. Sukses `recap_pdf_saved` hanya setelah `RecapPdf.save`. `readySnapshot` `tag == active && error==null && !loading`; identitas beku dibanding `repository.ledgerRevision.value`. `BackHandler(enabled=exportState.saving){}`.
- Snapshot `OpenDocument` JSON/PDF. Batal tidak membaca/menulis. `SnapshotFiles.open` validasi `RekapTF`, `version`, rentang, count, total, `amount>0`, tanggal valid, duplikat tidak; `SnapshotError`. Snapshot hanya baca; tidak menambah transaksi. UC-09 ekspor PDF + buka berkas.
- `DirectoryListRoute` `rememberSaveable` query + `restoreState`. Cari. Keadaan kosong/memuat/gagal + retry.
- `IncomeListRoute` `rememberSaveable` query/filter; ON_RESUME reload; `ledgerRevision`.
- `WorkViewModel.act` `if(busy || completed!=null) return`; `nav.currentBackStackEntry==entry` sebelum navigasi; `consumeOutcome`. `DirectoryEditorViewModel` `if(busy||completed!=null) return`. `AccountViewModel.continueWithGoogle` `if(busy) return`; `RekapExportViewModel` `pending/saving`.
- Form unsaved: `IncomeForm` `dirty` + `BackHandler` + `ScreenBar` `requestBack` + `AlertDialog`. `SavedRecapEditorRoute` `dirty` + `PendingLeave`. `BackHandler` + `ScreenBar` sama. `IncomeEditorRoute` `BackHandler` + `leave`.
- Aksesibilitas: `PrimaryAction`/`SecondaryAction` `heightIn(min=RekapSize.Action=54dp)`; `ScreenBar`/`ActionRow`/`LedgerRow` `min=RekapSize.Touch=48dp`; `RangeFields` `FilterChip min=48dp`; label `stringResource`; `ForwardGlyph`/`StepRow`/`trailing` `clearAndSetSemantics`; `LiveRegionMode.Polite` error; `Role.Button`. Status selalu teks (`StatusBadge`, `MetaRow`, `WorkFeedback`), tidak hanya warna. `imePadding`, keyboard `WindowInsets.ime`, `showTabs=!keyboardOpen`, `FormPage` `verticalScroll`. 

## Rute yang rusak / kurang dari kontrak (sebelum perubahan Builder)

| # | Skenario | Bukti | Sebab |
|---|---|---|---|
| B1 | **Masuk dengan Google bukan aksi utama** | `AccountScreen.kt` + `GoogleAccess.kt` | `GoogleSignInAction` memakai `SecondaryAction`. |
| B2 | **Ketukan ganda Masuk dengan Google** | `AccountScreen.kt` `onSignIn` | Hanya `enabled=!state.busy`; `state.busy` baru diset setelah hasil pemilih. Dua `requestGoogleAccess` bisa. |
| B3 | **Tab Draf salah label** | `design_shell_strings.xml` `shell_tab_evidence` | Tab `drafts` berlabel "Bukti", bukan "Draf". |
| B4 | **Data dan akun** | `shell_data_account`, `DataAccountScreen` | Label "Data & akun"; grup identitas + Kategori/Pembayar tidak satu grup. |
| B5 | **Ketukan ganda membuka dua tujuan** | `AppNavigation.kt` `onEvidence`/`onOpenIncome`, `WorkNavigation.kt` `openIncome`/`onAdd*`/`onOpen` | `launchSingleTop` tanpa cek `currentDestination`. |
| B6 | **Tambah pemasukan manual label** | `manual_income_strings.xml` | `manual_income_title`="Tambah pemasukan manual", bukan "Catat pemasukan". |
| B7 | **Tidak ada filter periode Transaksi** | `IncomeListRoute` | `repository.listIncome(..., range=null)`; `listIncome` menerima `range` tapi UI tidak. UC-06 minta pencarian + filter periode. |
| B8 | **Aksi utama "Proses bukti"** | `EvidenceScreen`, `BatchEvidenceContent` | Single="Proses bukti"; batch="Proses N gambar". |
| B9 | **Hasil per gambar tidak bisa membuka draf siap** | `BatchEvidenceContent`, `EvidenceBatchViewModel` | `BatchResult.Saved` tanpa `draftId`; `onBatchDrafts` melepas layar hasil; tidak ada buka per gambar. |
| B10 | **Back sistem vs tombol untuk form kategori/pembayar** | `DirectoryEditorRoute` | `BackHandler` kosong + `ScreenBar` `onBack`, tidak ada perubahan-belum-disimpan. |

## Lima sampai enam skenario paling berisiko (sebelum perbaikan)

1. **Konfirmasi draf → Back.** Salah `popUpTo`/`restoreState` bisa menyisakan `drafts/{id}` atau `transactions/manual`, atau Back ke `drafts` bukan `transactions`. File: `WorkNavigation.kt`, `IncomeScreens.kt`. Dampak: form selesai muncul lagi; back stack salah. (Kontrak: Konfirmasi draf + Simpan manual.)
2. **Hapus dari Beranda/Transaksi/Rekap.** `onDeleted` bisa `popBackStack` tanpa refresh; async lambat memicu navigasi setelah layar ditinggal; data basi. File: `WorkNavigation.kt`, `WorkViewModel.kt`, `IncomeScreens.kt`, `RekapScreens.kt`. (Kontrak: hapus + Back asal + data terbaru.) Perbaikan lokal `WorkNavigation` tidak ditimpa.
3. **Keluar akun / sesi ditolak / refresh jaringan sementara.** `signOut` + `sessionExpired` vs `SessionExpired`. Salahnya: keluar tapi Back ke halaman akun; network refresh menghapus sesi. File: `AccountViewModel.kt`, `RekapRepository.kt`, `AppNavigation.kt`. (Kontrak: Keluar/sesi ditolak vs gangguan sementara + Coba lagi.)
4. **Ketukan ganda.** `onClick` tanpa `busy`/`completed`/`currentDestination`. Bisa dua `requestGoogleAccess`, dua `navigate`, dua `confirmDraft`/`createManualIncome`. File: `AccountScreen.kt`, `GoogleAccess.kt`, `AppNavigation.kt`, `WorkNavigation.kt`, `IncomeScreens.kt`, `DirectoryViewModels.kt`. (Aturan implementasi.)
5. **Batch bukti.** Satu gambar gagal tidak boleh menghentikan; `Unknown` tidak boleh dipandang ganda; hasil per gambar harus bisa ditelusuri; membuka draf tidak kehilangan hasil lain; `SessionExpired`. File: `EvidenceBatchViewModel.kt`, `BatchEvidenceContent.kt`, `EvidenceScreen.kt`, `WorkNavigation.kt`. (UC-03 + kontrak beberapa bukti.)
6. **Batal memilih berkas PDF/JSON + perubahan sebelum penulisan.** `uri == null` bisa salah tampil sukses; periode bisa hilang; tulis basi. File: `RecapScreens.kt`, `SnapshotFiles.kt`. (UC-09 + kontrak batal + pesan sukses setelah berhasil.) Perbaikan `ledgerRevision` existing tidak ditimpa.
7. **Back sistem vs tombol unsaved.** `BackHandler` vs `ScreenBar`. File: `IncomeScreens.kt`, `RecapScreens.kt`, `DirectoryScreens.kt`. (Aturan implementasi.)

## Perubahan Builder di slice ini

- `GoogleSignInAction`: `SecondaryAction` → `PrimaryAction`. `google_sign_in`="Masuk dengan Google". `AccountScreen` `googleRequesting` + reset pada `onResult`. `GoogleAccess.Cancelled` tetap di layar, tidak pesan. Gagal tetap di layar.
- `shell_tab_evidence` "Bukti"→"Draf". `shell_data_account` "Data & akun"→"Data dan akun". `home_add_evidence`→"Tambah bukti". `manual_income_title`→"Catat pemasukan". `account_group_business`→"Identitas usaha".
- `DataAccountScreen`: grup `Identitas usaha` + Kategori + Pembayar; `Keluar akun` bawah. `account_group_recap` (Rekap tersimpan/snapshot) tetap di Rekap dan Data dan akun; Rekap & Berkas ditempatkan di Rekap (`recap`). (Tidak menghapus entri.)
- `WorkNavigation` + `AppNavigation`: cek `nav.currentDestination` sebelum `navigate`; `launchSingleTop`. Callback async tetap `nav.currentBackStackEntry == entry`. `onDeleted` `popBackStack()` dipertahankan. Konfirmasi/manual/hapus tidak diubah kecuali guard. 
- Batch: `BatchImage.draftId`; `mark(..., draftId)`; `BatchEvidenceContent.onOpenDraft`; `EvidenceRoute.onOpenDraft`; `nav.navigate(drafts/{id})` **tanpa** melepas hasil per gambar. `onBatchDrafts` tetap.
- `evidence_batch_process`→"Proses bukti"; tidak ada angka palsu.
- Transaksi: `RangeFields` `internal`; filter periode untuk transaksi (`Period`, `DateRange`, `appliedFrom/To`), `rememberSaveable`, tidak memfilter draf. Pencarian + filter periode dipertahankan.
- Kategori/pembayar: `onDirty`; `requestBack`; `BackHandler` + `ScreenBar` sama; `AlertDialog` buang perubahan. Save fail tetap form.
- Tidak mengubah OCR DeepSeek. Jalur ML Kit dipertahankan. `Coba baca dengan AI` untuk jenis bukti tidak dikenali **tidak** diaktifkan; memerlukan revisi SRS yang disetujui (lihat temuan Lead).

## Batas
Builder tidak menjalankan Gradle/APK (aturan proyek: pengguna menjalankan build; agent memeriksa sumber). Tidak ada perubahan backend. Tidak ada commit. 
