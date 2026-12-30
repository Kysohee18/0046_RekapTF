# QA Transaksi I7 — Baseline dan Matriks Skenario

Status: **RUNTIME DIJALANKAN 14 Desember 2026 pada APK gabungan ber-endpoint Azure; 2 temuan FAIL** (rentang periode relatif, rotasi lanskap), 1 temuan aksesibilitas minor. Sisa bagian yang belum diuji dicatat di §4 dan §6.

- Tanggal baseline: 14 Desember 2026.
- Worktree: `D:\KULIAH\semester-5\pam\TUBES\rekap-utama`.
- Branch: `develop-rekaptf`.
- HEAD: `da4aa375ea7c3db53ad3809d24e349fe1eb2c8fc`.
- Model: `DeepSeek V4.1 Flash`; effort `max` dikonfigurasi pengguna, tidak dilaporkan runner.
- SRS v0.17 dan backend server terkunci. Cakupan hanya tampilan Compose dan resource UI.
- Filter dompet tetap dicatat sebagai kebutuhan data yang belum tersedia.

## 1. Identitas patch dan source

| Artefak | Ukuran | SHA-256 |
|---|---:|---|
| `I7_TRANSAKSI_STITCH.patch` (dasar) | 60.678 B | `8C4EF5FB46A5211DD24D01B28EE08439815B63C351F3160A9CA43EB042704ACD` |
| `I7_TRANSAKSI_FILTER_FIX.patch` (delta) | 8.491 B | `D535CBEF89D411604B452871C7CB8B5604B39EA264C71C5CB215608AB5FF2F49` |
| `I6_DRAF_COMPILE_FIX.patch` | 606 B | `209F3F56B8059887B4413B7A7996421C29DC85C603D8E5A62FCB076D852068D3` |
| `I6_DRAF_STITCH.patch` | 50.902 B | `04BE7F441032AAEB568F94BB770D1DF50E666DB12FED24E63672C7BEE85BF729` |
| `I6_DRAF_STITCH_FIX.patch` | 18.402 B | `49A1BFD9FB9059FB58CAC8B793B972071814BBA6B7799E38D7DEF0A48DB983F3` |

Source hash saat baseline:

| Berkas | SHA-256 |
|---|---|
| `navigation/WorkNavigation.kt` | `314FEF523985A9655CC00201242D6DF3F6C0ED933C6454295B095A3F8635ACFA` |
| `ui/income/IncomeScreens.kt` | `ECF9BA2A42E2EE073121042C1140580CB8C07F2DDE7B31DC3C90BBB16D37DC30` |
| `ui/income/TransactionListScreen.kt` | `7455FBE9EE5F08CF33AB572092337C76D970DBF4FF96B4EA98081E4E5AA016A2` |
| `ui/income/DraftListScreen.kt` | `6AA7AD3D7681DC531F299DDB2CF53499342113EE22CB1106B45F35DED1077591` |
| `res/values/transaksi_strings.xml` | `E56CE857E93EAA9C43235A4EC86D951C4E500DA9AE83E778442BD02A0DCF8083` |

APK yang diuji (build gabungan 14 Desember 2026):

| Atribut | Nilai |
|---|---|
| Path | `app/build/outputs/apk/debug/app-debug.apk` |
| Ukuran | 59.389.824 B |
| Waktu build | 2026-12-14 15:34:28 (mtime file; perintah `assembleDebug` dijalankan atas instruksi pengguna) |
| SHA-256 | `57D7ED892B4300B19A0B25ACABF6DF247A137F75CBBA55B84877C577D7A2B490` |
| Endpoint | `https://rekaptf-staging.kindmeadow-31f2a131.indonesiacentral.azurecontainerapps.io` — terverifikasi sebagai string host di `classes*.dex` |
| Isi | I6 + FIX1 + hotfix kompilasi + I7 + delta filter |
| Pemasangan | `adb install -r`, `lastUpdateTime` 2026-12-14 15:35:04; data aplikasi dipertahankan |
| Login | Berhasil dengan akun Google uji `shahkyputra2@gmail.com` (nama tampilan “shahky putra”) |

APK lama (build Beranda 8 Desember 2026) sebagai pembanding historis:

| Atribut | Nilai |
|---|---|
| Ukuran | 58.317.218 B |
| Waktu build | 2026-12-08 21:48:23 |
| SHA-256 | `3EA3945F5D3E6955885F97F0B78C97D59F39F9FFCEC9F8EB4600C74AC55C6A3D` |
| Isi | Beranda 8 Desember 2026; belum memuat Draf/Transaksi baru |
| Endpoint | `http://127.0.0.1:8080`; tidak ada host Azure di dex |
| ADB | Tersedia di `C:\Users\LOQ\AppData\Local\Android\Sdk\platform-tools\adb.exe`; perangkat terhubung (lihat §1.1) |

Verifikasi kompilasi terakhir: `:app:compileDebugKotlin` **BUILD SUCCESSFUL**; `:app:testDebugUnitTest` **BUILD SUCCESSFUL**; artefak test **2 suite, 22 test, 0 failure, 0 error**. Setelah itu `:app:assembleDebug` dengan `-PrekapApiBaseUrl` Azure **BUILD SUCCESSFUL** pada 14 Desember 2026 15:34:28. Tidak ada perubahan source pada putaran QA ini.

### 1.1 Baseline perangkat dan backend (14 Desember 2026)

| Atribut | Nilai |
|---|---|
| Perangkat | `M1906G7G` (`begonia`), serial `onhmfiqc75k7uwkv`, status `device` |
| Android/API | Android 13 / API 33 |
| Layar / density | 1080×2340 / 440 dpi |
| Font scale | 1.0 awal; diuji 1.3 (§4) lalu dipulihkan 1.0 |
| Baterai / penyimpanan | 83% / 37 GB tersedia |
| RekapTF terpasang | 0.1.0, versionCode 1, `lastUpdateTime` 2026-12-14 15:35:04 (APK §1) |
| Isi build terpasang | Gabungan I6 + FIX1 + hotfix kompilasi + I7 + delta filter |
| Bukti build lama | `qa-preview/pre-i7-device-transaksi.png`, `qa-preview/pre-i7-device-draf.png` |
| Endpoint build terpasang | Azure staging `https://rekaptf-staging.kindmeadow-31f2a131.indonesiacentral.azurecontainerapps.io`; terverifikasi di `classes*.dex` |
| Endpoint build lama | `http://127.0.0.1:8080` pada APK 8 Desember 2026 |
| Azure staging `/health` | HTTP `200` `{"status":"ok","mode":"production","storage":"postgres"}` (14 Desember 2026) |
| ADB reverse | `tcp:8080 tcp:8080` aktif (tidak dipakai APK Azure; hanya relevan bila build lokal) |
| Backend `.env` | demo `true`, `ADDR=127.0.0.1:8080`, PostgreSQL `127.0.0.1:5432/rekaptf_debug` |
| Status PostgreSQL lokal | Port 5432 tidak berjalan. Tidak dipakai pada QA ini; seluruh data berasal dari Azure staging. |
| Uji backend memori | `go run .` mode demo tanpa `.env` sempat hidup; `/health` 200 `{"mode":"demo","storage":"memory"}`, lalu dihentikan agar tidak bentrok. Tidak ada data aplikasi yang dihapus |
| Login dan data uji | Login Google berhasil ke Azure; akun “shahky putra” memiliki 3 draf.Perlu ditinjau dan 0 transaksi terkonfirmasi saat mulai. Satu transaksi uji Rp 1.000 (14 Des 2026) dibuat lewat Catat manual untuk menguji daftar/cari/detail, lalu dihapus lagi; akun kembali 0 transaksi |
| Status QA | **Dijalankan** 14 Desember 2026; hasil per skenario di §3, regresi di §4, temuan di §4.1 |

Catatan: build gabungan sudah dipasang dengan `adb install -r` pada 14 Desember 2026 15:35:04 sehingga data aplikasi dipertahankan. Tidak ada data aplikasi yang dibersihkan selama QA.

## 2. Urutan patch dan reverse

Urutan forward yang benar:

1. `I6_DRAF_STITCH.patch`
2. `I6_DRAF_STITCH_FIX.patch`
3. `I6_DRAF_COMPILE_FIX.patch`
4. `I7_TRANSAKSI_STITCH.patch`
5. `I7_TRANSAKSI_FILTER_FIX.patch`

Urutan reverse yang benar:

1. `I7_TRANSAKSI_FILTER_FIX.patch`
2. `I7_TRANSAKSI_STITCH.patch`
3. `I6_DRAF_COMPILE_FIX.patch`
4. `I6_DRAF_STITCH_FIX.patch`

Baseline build: untuk bukti Draf terisolasi pakai langkah forward **1-3 saja** (tanpa I7/delta); untuk Transaksi pakai **1-5**. Jangan mencampur baseline Draf dengan I7 saat mengambil bukti Draf.

**Mengapa reverse I7 bisa gagal di worktree aktif:** delta FIX mengubah baris yang sama dengan hunk I7 pada `IncomeScreens.kt` dan `TransactionListScreen.kt`. `git apply --check -R I7_TRANSAKSI_STITCH.patch` pada tree yang masih memuat delta memang exit `1`; itu bukan tanda delta rusak. Reverse I7 baru exit `0` setelah delta dilepas. Lead sudah mengulang `git apply --check -R` delta pada worktree aktif dan hasilnya exit `0`.

Reproduksi di salinan terisolasi (`txrepo`, state I6 + FIX1 + compile fix + I7):

| Perintah | Hasil |
|---|---|
| `git apply I7_TRANSAKSI_FILTER_FIX.patch` | exit `0` |
| Bandingkan 2 berkas delta dengan worktree | **2/2 byte-identik** |
| `git apply -R I7_TRANSAKSI_FILTER_FIX.patch` | exit `0` |
| `git apply -R I7_TRANSAKSI_STITCH.patch` | exit `0` |
| `git apply -R I6_DRAF_COMPILE_FIX.patch` | exit `0` |
| `git diff` terhadap commit `fix1-state` | kosong; hash Draf kembali ke FIX1 |

Pemeriksaan pada worktree aktif saat baseline:

| Perintah | Hasil |
|---|---|
| `git apply --check -R I7_TRANSAKSI_FILTER_FIX.patch` | exit `0` |
| `git diff --check` | exit `0` |
| `git apply --check -R I7_TRANSAKSI_STITCH.patch` | exit `1` (delta masih terpasang; sesuai urutan di atas) |

## 3. Matriks skenario wajib

Dijalankan 14 Desember 2026 pada APK gabungan ber-endpoint Azure (§1) dan perangkat §1.1. Kolom bukti merujuk berkas aktual di `docs/frontend-design/qa-preview/`. Tidak ada baris yang hanya dinilai dari kode.

| # | Skenario | Hasil yang diharapkan | Bukti statis | Status runtime | Bukti |
|---|---|---|---|---|---|
| 1 | Buka pemilih periode dari kondisi awal | Hanya **Semua waktu** terpilih | `TransactionListScreen.kt:779-784`, `:835-836`, `:841` | **LULUS** | `i7-qa-02-sheet-initial.png`: Semua waktu tercentang, Terapkan nonaktif |
| 2 | Terapkan **Bulan ini**, pilih **Minggu ini**, tutup lewat X/Back | Chip, ringkasan, daftar tetap **Bulan ini**; buka ulang panel, **Bulan ini** tetap terpilih | Sheet menyimpan pilihan sementara di `:779-784`; chip membaca `appliedPeriod`/`appliedRange` di `:166` | **LULUS** | `i7-qa-04-bulan-applied.png` lalu `i7-qa-06-dismissed.png`: chip tetap Bulan ini |
| 3 | Pilih periode lalu tekan **Terapkan** | Chip, ringkasan, daftar memakai rentang yang sama; satu pemuatan ulang | `:869-870`; `IncomeScreens.kt:141-146` | **GAGAL** | `i7-qa-07-minggu-applied.png` menunjukkan chip “Mingguan”; `i7-qa-08-custom-prefill.png` membuktikan rentang menjadi 30 Nov–6 Des, bukan minggu berjalan. Detail di §4.1 T1 |
| 4 | Pilih **Semua waktu** saat pencarian aktif | Filter periode dibersihkan; hasil pencarian memakai rentang penuh | `:836`; `IncomeScreens.kt:147-151` | **LULUS** | `i7-qa-11-search.png` → `i7-qa-12-reset-with-search.png`: chip Semua waktu, kueri “Livin” tetap |
| 5 | Masukkan rentang khusus | Rentang valid bisa diterapkan; tanggal terbalik membuat **Terapkan** nonaktif | Date field `:854-866`; `enabled = !all && range.valid` di `:870` | **LULUS** | `i7-qa-10-invalid.png` (20 Des–6 Des, Terapkan nonaktif); `i7-qa-30-custom-applied.png` (30 Nov–31 Des diterapkan) |
| 6 | Cari lalu buka detail, kemudian Back | Pencarian dan periode tetap; daftar kembali seperti semula | `IncomeScreens.kt:94-99`; `TransactionListScreen.kt:130`, `:198` | **LULUS** | `i7-qa-25-search-result.png` → `i7-qa-26-detail.png` → `i7-qa-27-back-to-search.png`: kueri “QA” dan hasil tetap |
| 7 | Cek Draf: pencarian, filter, buka detail, Back | Perilaku Draf tidak berubah; alur batch dicatat bila diuji | Cabang `if (drafts)` `IncomeScreens.kt:103-124` | **LULUS** (alur batch belum) | `i6-qa-01-draf.png`, `i6-qa-02-filter-review.png`, `i6-qa-03-search.png`, `i6-qa-04-search-empty.png`, `i6-qa-05-filter-cleared.png`, `i6-qa-06-detail.png`, `i6-qa-07-back.png` |

## 4. Regresi tambahan

| Skenario | Harapan | Status |
|---|---|---|
| Loading daftar Transaksi | Skeleton/banner tampil saat memuat | **BELUM** — loading terlalu singkat untuk ditangkap bersih; `i7-qa-17-loading.png` ternyata bukan state loading |
| Error dan retry daftar Transaksi | Copy error, tombol Coba lagi, dan pemulihan | **LULUS** — `i7-qa-18-error.png` (mode pesawat) dan `i7-qa-19-retry-recovered.png` (jaringan pulih, retry memuat ulang) |
| Empty, search-empty, filter-empty | Aksi konteks muncul; tidak ada tombol mati | **LULUS** — `i7-qa-01-initial.png`, `i7-qa-29-week-bug.png`, `i7-qa-31-deleted.png`; `i6-qa-04-search-empty.png` |
| Tombol `+`, unggah bukti dan catat manual | Kedua jalur terbuka; Back ke tab asal | **LULUS** — `i7-qa-13-plus.png`, `i7-qa-14-manual.png`, `i7-qa-15-upload.png`; Back dari keduanya kembali ke Transaksi |
| Ketukan berulang pada tujuan | Hanya satu tujuan terbuka | **LULUS** untuk Catat manual — dua ketukan cepat, satu Back kembali ke Transaksi |
| Ganti akun | Header dan data berganti tanpa tercampur | **BELUM** — hanya satu akun Google uji yang tersedia |
| Catat manual lalu kembali; hapus lalu kembali | Daftar dimuat ulang; filter tetap | **LULUS** — transaksi uji Rp 1.000 dibuat (`i7-qa-23-saved.png`, `i7-qa-24-list.png`), dihapus (`i7-qa-31-deleted.png`), daftar langsung kosong lagi dan filter/pencarian tetap |
| 360 dp | Tidak ada clipping; chip/sheet terbaca | **LULUS** — `i7-qa-32-360dp-tx.png`, `i6-qa-08-360dp.png` |
| Font scale 1.3 | Tidak ada clipping; sheet tetap terbaca | **LULUS** — `i7-qa-33-font13-tx.png`, `i7-qa-34-sheet-font13.png`, `i6-qa-09-font13.png` |
| Rotasi lanskap | Layout tetap terbaca dan bisa digulir | **GAGAL** — `i7-qa-35-landscape-tx.png`, `i7-qa-36-landscape-scroll.png`, `i6-qa-10-landscape.png`, `i6-qa-11-landscape-after-scroll.png`; detail di §4.1 T2 |
| TalkBack | Header, chip, ringkasan, baris terbaca sebagai kontrol | **BELUM** — aktivasi TalkBack memunculkan tutorial; audio tidak dapat direkam lewat ADB. Semantik diperiksa dari pohon UI: label utama ada dan target sentuh ≥48 dp, tetapi label tombol tutup sheet salah (§4.1 T3) |

### 4.1 Temuan

**T1 — Rentang periode relatif dihitung dari tanggal awal periode lama (FAIL, fungsi).**
`TransactionListScreen.kt:846` memakai `option.range(parseDate(from) ?: today())`, sehingga `Minggu ini`, `Hari ini`, dan `Bulan ini` berjangkar pada `from` yang sedang berlaku, bukan tanggal hari ini. Reproduksi: terapkan **Bulan ini** (1–31 Des), buka panel lagi, pilih **Minggu ini**, lalu **Terapkan**. Hasil: chip “Mingguan”, rentang 30 Nov–6 Des (`i7-qa-08-custom-prefill.png`), dan transaksi 14 Des hilang dari hasil (`i7-qa-29-week-bug.png`). Memilih **Hari ini** setelahnya menghasilkan 30 Nov, bukan 14 Des. Perbaikan yang disarankan: untuk opsi relatif gunakan `option.range(today())`; `from` hanya dipakai untuk `Rentang khusus`. Setelah diperbaiki, chip akan menampilkan “Minggu ini”/“Hari ini” seperti label sheet.

**T2 — Konten terpotong permanen pada rotasi lanskap (FAIL, layout).**
Di lanskap, kartu ringkasan Transaksi terpotong oleh bilah navigasi dan state kosong tidak terlihat; swipe tidak menggulir (`i7-qa-35-landscape-tx.png` → `i7-qa-36-landscape-scroll.png`). Draf lebih parah: tidak ada satu pun baris yang dirender dan swipe tidak menampilkan item (`i6-qa-10-landscape.png` → `i6-qa-11-landscape-after-scroll.png`). Ini murni layout Compose; tidak menyentuh backend. Perbaikan yang disarankan: buat konten layar dapat digulir vertikal atau pakai tinggi adaptif di lanskap, lalu uji ulang Transaksi, Draf, dan sheet periode.

**T3 — Label aksesibilitas tombol tutup sheet periode salah (minor, aksesibilitas).**
`TransactionListScreen.kt:818` memakai `R.string.transaksi_search_close` (“Tutup pencarian”) untuk tombol X di sheet “Pilih periode”. Pohon UI membuktikan node X ber-`content-desc` “Tutup pencarian”. Dampak: pengguna TalkBack mendengar aksi yang salah. Perbaikan: tambah string khusus misalnya “Tutup panel periode” dan pakai di sheet.

## 5. Identitas APK dan bukti yang harus diisi

Diisi dari eksekusi 14 Desember 2026:

| Atribut | Nilai |
|---|---|
| Waktu build | 2026-12-14 15:34:28 (mtime APK; `assembleDebug` dijalankan agent atas instruksi pengguna) |
| Ukuran | 59.389.824 B |
| SHA-256 | `57D7ED892B4300B19A0B25ACABF6DF247A137F75CBBA55B84877C577D7A2B490` |
| Perangkat/emulator | `M1906G7G` (`begonia`), serial `onhmfiqc75k7uwkv` |
| Android/API | 13 / 33 |
| Density | 440 dpi; uji 360 dp memakai override 480 dpi lalu direset |
| Font scale | 1.0; uji 1.3 lalu dipulihkan 1.0 |
| Orientasi | Potret; uji lanskap lalu dipulihkan potret + auto-rotate |
| Backend/endpoint/mode | Azure staging `/health` `200` `{"status":"ok","mode":"production","storage":"postgres"}`; APK memuat endpoint HTTPS yang sama |
| Patch yang dimuat | I6 + FIX1 + hotfix kompilasi + I7 + delta filter (satu APK gabungan) |

Berkas bukti Transaksi: `i7-qa-01-initial.png`, `02-sheet-initial`, `04-bulan-applied`, `06-dismissed`, `07-minggu-applied`, `08-custom-prefill`, `10-invalid`, `11-search`, `12-reset-with-search`, `13-plus`, `14-manual`, `15-upload`, `18-error`, `19-retry-recovered`, `23-saved`, `24-list`, `25-search-result`, `26-detail`, `27-back-to-search`, `28-month-search`, `29-week-bug`, `30-custom-applied`, `31-deleted`, `32-360dp-tx`, `33-font13-tx`, `34-sheet-font13`, `35-landscape-tx`, `36-landscape-scroll` (semua di `qa-preview/`).

Berkas bukti Draf: `i6-qa-01-draf.png`, `02-filter-review`, `03-search`, `04-search-empty`, `05-filter-cleared`, `06-detail`, `07-back`, `08-360dp`, `09-font13`, `10-landscape`, `11-landscape-after-scroll`.

Persiapan perangkat sudah dijalankan dan dipulihkan: density 440, font scale 1.0, rotasi potret + auto-rotate, TalkBack nonaktif, mode pesawat nonaktif. TalkBack sempat diaktifkan dan langsung memunculkan tutorial; tidak ada tangkapan audio.

Karena hanya tersedia satu APK gabungan, bukti Draf diambil dari APK yang sama dan dilaporkan terpisah; baseline terisolasi **I6 + FIX1 + hotfix tanpa I7** tidak dibangun pada putaran ini.

## 6. Batas

- Runtime sudah dijalankan pada satu APK gabungan ber-endpoint Azure; dua FAIL fungsi/layout (T1, T2) dan satu minor aksesibilitas (T3) belum diperbaiki karena putaran ini hanya QA dan belum ada perubahan source.
- Loading Transaksi belum tertangkap, ganti akun belum diuji, alur batch Draf belum diuji, dan audio TalkBack belum diverifikasi; semantik hanya diperiksa dari pohon UI.
- Perbandingan visual per frame terhadap Stitch belum dilakukan untuk Transaksi/Draf; kemiripan 100% belum dapat diklaim.
- Staging baru terbukti untuk APK→Azure HTTPS, login Google, dan baca data. OCR ML Kit, DeepSeek, dan persistensi Neon belum diuji pada putaran ini.
- Data uji dipulihkan: transaksi uji Rp 1.000 dihapus, draf tidak diubah; akun kembali 0 transaksi.
- Filter dompet, nama kategori, dan judul dokumen tetap terblokir oleh data yang belum tersedia; jangan menambah kontrol mati saat QA.
- SRS v0.17 dan backend tetap terkunci; belum ada commit/push.
