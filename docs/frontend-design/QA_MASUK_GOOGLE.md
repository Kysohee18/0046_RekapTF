# QA Masuk — Tombol Google di Footer sesuai Stitch

Status: **READY FOR REVIEW — RTF-D12 (FOOTER PASS WITH LIMITS; DELTA 600 SIAP, APK TERTUNDA)**. APK 18.36.55 sudah dibangun atas instruksi pengguna, dipasang tanpa menghapus data, dan diuji; skenario 1-10 dan 14 lulus, sedangkan 11-13 hanya diperiksa statis. Setelah itu batas lebar Masuk diubah dari 480 dp menjadi 380 dp agar pada layar 600 dp kontainer kembali 412 dp (380 + margin 16 dp di kedua sisi). Delta belum dibangun atau dirender, jadi pengukuran 600 dp dan regresi APK baru masih tertunda.

- Tanggal: 14 Desember 2026.
- Worktree: `D:\KULIAH\semester-5\pam\TUBES\rekap-utama`.
- Branch: `develop-rekaptf`.
- HEAD: `da4aa375ea7c3db53ad3809d24e349fe1eb2c8fc`.
- Model: `DeepSeek V4.1 Flash`; effort `max` dikonfigurasi pengguna, tidak dilaporkan runner.
- Lingkup: UI Jetpack Compose dan resource tampilan. SRS v0.17 dan backend server terkunci; tidak ada perubahan alur autentikasi.

## 0. Identitas APK uji

| Atribut | Nilai |
|---|---|
| Path | `app/build/outputs/apk/debug/app-debug.apk` |
| Ukuran | 59.390.030 B |
| Waktu build | 2026-12-14 18:36:55 WIB |
| SHA-256 | `C4AC0D09AA0C19998EBD3DB4921C6875738E41B9E5A50C22BB6267C6F0688E31` |
| Build | `:app:assembleDebug` dengan `-PrekapApiBaseUrl=https://rekaptf-staging.kindmeadow-31f2a131.indonesiacentral.azurecontainerapps.io`; **BUILD SUCCESSFUL** |
| Endpoint | Host Azure ditemukan di `classes*.dex`; `127.0.0.1:8080` tidak ditemukan |
| Instalasi | `adb install -r`; `lastUpdateTime` 2026-12-14 18:37:11; data aplikasi dipertahankan |
| Perangkat | `M1906G7G` / `onhmfiqc75k7uwkv`, Android 13 (API 33), 1080x2340, 440 dpi |
| Patch | `MASUK_GOOGLE_FOOTER.patch`, 12.259 B, SHA-256 `D6A928895865BCCFD1791838138ED27D06C767E36DC6D3DA16DDB8AE619D6E07` |
| Delta 600 | `MASUK_WIDTH_600.patch`, 1.547 B, SHA-256 `D94B2C78DBC62C469207A5AF8FDD48AA99169FDEAA7FEC68F48E76CD7E86C55A`; **belum ada di APK ini** |

Build Gradle dijalankan agent atas instruksi eksplisit pengguna pada putaran sebelumnya; kebijakan normal proyek tetap menyerahkan Gradle ke pengguna. Identitas lengkap dan bounds mentah ada di `docs/frontend-design/qa-preview/masuk-13-apk-identity.txt`.

APK 18.36.55 di atas adalah baseline **sebelum** delta 600. APK baru harus dibangun, dipasang, dan diuji ulang setelah delta; jangan memakai angka 600 dp pada APK lama sebagai hasil delta.

## 1. Referensi desain

| Artefak | Path | Catatan |
|---|---|---|
| HTML utama Masuk | `jetpack-design/RekapTF_Builder_Handoff/design/stitch/masuk_utama/code.html` | `<main>` justify-center, footer `pt-space-6`, container `py-space-8`, `max-w-[412px]`, `px-page-margin` 16px |
| Tombol Google HTML | baris 177–184 | `min-h-[48px] px-space-6 py-space-3 rounded-full bg-white border border-light-outline`, ikon 20px, `gap-space-3` 12px, label-label-lg 14/20 semibold |
| Screenshot Stitch | `docs/frontend-design/qa-preview/masuk-stitch-reference.png` | 618×1373; acuan render penuh |
| Crop footer Stitch | `docs/frontend-design/qa-preview/masuk-stitch-footer.png` | 618×260; acuan dekat tombol |
| Picker sistem | `docs/frontend-design/qa-preview/masuk-stitch-picker-reference.png` | Referensi sistem, bukan UI aplikasi |

Hasil audit handoff: `REQUIREMENTS.md` menetapkan label **“Masuk dengan Google”** dan pembatalan bukan error; `DESIGN_CONFLICTS.md` menolak label “Lanjutkan dengan Google” dan melarang halaman privasi baru. Karena itu teks privasi Stitch tidak ditambahkan. Catatan akun yang sudah ada dipertahankan sebagai teks sekunder footer.

## 2. Perubahan yang dikirim

| Berkas | Perubahan |
|---|---|
| `app/src/main/java/id/ac/rekaptf/ui/account/AccountScreen.kt` | Footer Google dipisah dari area scroll: konten di `BoxWithConstraints` + `verticalScroll` + `heightIn(min = maxHeight)`, footer sebagai sibling di bawah. Footer hanya tampil pada Masuk normal; link, loading, dan sesi berakhir tetap memakai CTA masing-masing. Padding atas 32dp pada state loading/sesi berakhir dihapus karena konten kini ditengahkan. |
| `app/src/main/java/id/ac/rekaptf/ui/account/GoogleAccess.kt` | `GoogleSignInAction` menjadi tombol putih bergaris outline, bentuk pil, tinggi minimum 48dp, padding 24×12, ikon Google berwarna 20dp, jarak ikon–label 12dp, label satu untuk TalkBack. Warna disabled tetap putih dengan teks muted agar alasan nonaktif terbaca. |
| `app/src/main/res/drawable/ic_google_g.xml` | VectorDrawable 24×24 dari empat path SVG resmi handoff (`#4285F4`, `#34A853`, `#FBBC05`, `#EA4335`). |
| `app/src/main/java/id/ac/rekaptf/ui/components/theme/RekapTheme.kt` | Token aditif `RekapSpacing.PageVertical = 32.dp` untuk `py-space-8`. |

Delta 600: konten dan footer dibatasi `MasukContentWidth = 380.dp` (412 dp kontainer Stitch dikurangi margin 16 dp di kedua sisi) dan ditengahkan. Pada 600 dp, ruang setelah margin halaman adalah 568 dp, sehingga konten 380 dp berada di left `16 + (568 - 380) / 2 = 110 dp` — sama dengan tombol HTML pada 600×915. Pada 412 dp dan 360 dp batas ini tidak mengubah lebar karena ruang yang tersedia sudah ≤ 380 dp. Footer memakai jarak atas 24dp (`space-6`) dan jarak bawah 32dp (`space-8`) di dalam area aman Scaffold. Tombol mengisi lebar footer. Saat konten pendek, area konten ditengahkan di sisa tinggi di atas footer; saat konten melebihi tinggi, area konten dapat digulir dan footer tidak bertumpuk karena merupakan sibling layout.

Alur login tidak diubah: callback `signIn`, penjaga `googleRequesting`, `requestGoogleAccess`, pembatalan tanpa pesan, kegagalan/retry, sesi berakhir, dan panel penautan tetap memakai kode yang sama.

### 2.1 Pengukuran acuan HTML (render ulang)

HTML dirender ulang dengan Chromium melalui `agent-browser` pada CSS viewport 412×915, DPR 1.5, sehingga menghasilkan PNG 618×1373. Hasilnya sesuai dengan screenshot Stitch yang disediakan; perbandingan piksel formal belum dilakukan. Bukti: `docs/frontend-design/qa-preview/masuk-html-412x915.png`; pembanding tambahan `masuk-html-360x800.png` dan `masuk-html-600x915.png`.

| Metrik pada 412×915 | Nilai |
|---|---|
| Kontainer halaman | 412×884 (min-height 884), margin halaman 16, padding vertikal 32 |
| Footer top | 734 |
| Tombol top / bottom | 758 / 806 |
| Tinggi tombol | 48 |
| Tombol left / width | 16 / 380 |
| Jarak footer ke tombol | 24 |
| Tombol ke bawah viewport | 109 (78 ke dasar kontainer 884; 31px sisa min-height) |
| Ikon | 20×20 |
| Jarak ikon–label | 12 |
| Padding tombol | 12px 24px |
| Label | 600 14px/20px |
| Border / radius / latar | 1px `#827C93` / 9999px / `#FFFFFF` |
| Dasar `<main>` | 734 |

Pada **360×800**, HTML tetap memakai kontainer `min-height: 884px`, sehingga halaman menggulir 84px dan tombol berada di bawah fold (top 758, bottom 806). Compose memakai footer tetap dan tombol **langsung terlihat tanpa menggulir** pada APK: `[48,1896][1032,2040]` px pada density 480, yaitu 16/328×48 dp, top/bottom 632/680 dp, dengan label setinggi 22 dp. Perbedaan perilaku ini disengaja dan sudah dibuktikan.

Pada **600×915**, kontainer HTML tetap 412px di tengah (left 94), sehingga tombol 380px berada di left 110. APK pra-delta pada lebar 600 dp (1576 px, density 420) memakai batas 480 dp: tombol `[158,1929][1418,2055]` px = left 60,2 dp dan lebar **480 dp**, yaitu 100 dp lebih lebar daripada HTML. Delta `MASUK_WIDTH_600.patch` menetapkan `MasukContentWidth = 380.dp`; proyeksi APK baru adalah tombol 380 dp di left 110 dp, sama dengan HTML. Angka proyeksi ini belum dirender dan harus diukur dari APK baru.

Jarak bawah tombol pada APK dihitung dari dasar area aman (tinggi layar dikurangi inset navigasi 24 dp). Pada 412 dp tombol berakhir **76,6 dp** di atas dasar area aman, pada 360 dp **76,0 dp**, dan pada lanskap **76,4 dp** — sekitar 1,4-2,0 dp lebih rapat daripada HTML (78). Footer top berjarak 148,6 dp dari dasar area aman pada 412 dp, dibanding 150 pada HTML. Selisih vertikal absolut pada tangkapan 412 dp berasal dari tinggi area aman perangkat (867,4 dp) yang lebih pendek daripada kontainer HTML (884), bukan dari perubahan jarak footer.

## 3. Identitas patch

| Atribut | Nilai |
|---|---|
| Path | `docs/frontend-design/patches/MASUK_GOOGLE_FOOTER.patch` |
| Ukuran | 12.259 B |
| SHA-256 | `D6A928895865BCCFD1791838138ED27D06C767E36DC6D3DA16DDB8AE619D6E07` |
| Isi | 4 berkas; 107 baris ditambah, 48 dihapus |
| Basis | kondisi worktree **sebelum** penyuntingan Masuk, yang sudah memuat perubahan Draf/Transaksi sebelumnya |
| Forward check pada kondisi pra-edit | exit `0` |
| Reverse check pada kondisi pasca-edit | exit `0` |
| Aplikasi patch pada salinan bersih | 4/4 berkas identik dengan worktree |

Patch dibuat dari salinan pra-edit di repo sementara, bukan dari `HEAD`, agar tidak mencampur pekerjaan I6/I7 yang belum dikomit. Hash source setelah patch:

| Berkas | SHA-256 |
|---|---|
| `AccountScreen.kt` | `917EB2C025AFFBEA1CD80D650679A92B76736A19766FEB62E85EBF84D5345302` |
| `GoogleAccess.kt` | `5CE0363FA6DC56DF40EC91BEF5E56197F4141B9FB1B85B584DF54BBFD0312F47` |
| `RekapTheme.kt` | `E145AE39E320127F8A6B3B9C979D7BD20F81B59D37839A8E472A658890E3CF71` |
| `ic_google_g.xml` | `A58C7115838389B2576694D2DD9CD72D0E16499E56EFE8BCBE0ACE2EFFFF1417` |

### 3.1 Delta lebar 600 dp

| Atribut | Nilai |
|---|---|
| Path | `docs/frontend-design/patches/MASUK_WIDTH_600.patch` |
| Ukuran | 1.547 B |
| SHA-256 | `D94B2C78DBC62C469207A5AF8FDD48AA99169FDEAA7FEC68F48E76CD7E86C55A` |
| Isi | 1 berkas; 5 baris ditambah, 2 dihapus |
| Basis | `AccountScreen.kt` pasca-footer, SHA-256 `917EB2C025AFFBEA1CD80D650679A92B76736A19766FEB62E85EBF84D5345302` |
| Hasil | `AccountScreen.kt` SHA-256 `E4B011E55E78B27215E34D09DDDE1A9939169F3A26171F24438EA1C884DF7DE8` |
| Perubahan | Tambah `private val MasukContentWidth = 380.dp`; ganti dua `widthIn(max = 480.dp)` pada konten dan footer menjadi `MasukContentWidth` |
| Forward check pada salinan pra-delta | exit `0`; hasil identik setelah normalisasi LF/CRLF |
| Reverse check pada worktree | exit `0` |
| `git diff --check` | exit `0` |
| Lingkup | Hanya batas lebar UI Masuk; navigasi, autentikasi, API, backend, dan SRS tidak berubah |

Delta dibuat di atas kondisi pasca-footer, bukan di atas `HEAD`, agar tidak mencampur pekerjaan Draf/Transaksi. Patch footer lama tetap berlaku sebagai basis dan tidak diubah. Karena bertumpuk, reverse pada worktree harus berurutan **delta → footer**; reverse footer sendirian sekarang memang gagal. Urutan itu diuji pada salinan 4 berkas: `reverse_delta=0`, `reverse_footer=0`, lalu `forward_footer=0`, `forward_delta=0`, dan hash `AccountScreen.kt` kembali `E4B011E5…DF7DE8` identik setelah normalisasi LF/CRLF.

## 4. Pemeriksaan statis

| Pemeriksaan | Hasil |
|---|---|
| `git diff --check` | exit `0`; hanya peringatan LF/CRLF Git, bukan whitespace error |
| Parse `ic_google_g.xml` | OK; 4 path |
| Referensi string `google_sign_in` dan catatan | Ada di `res/values/google_strings.xml` |
| Keseimbangan kurung `AccountScreen.kt` | 59/59 kurawal, 176/176 kurung |
| Keseimbangan kurung `GoogleAccess.kt` | 15/15 kurawal, 44/44 kurung |
| Forward/reverse patch footer | exit `0`; hasil apply identik hash |
| `:app:compileDebugKotlin` footer | **PASS** — BUILD SUCCESSFUL sebagai bagian dari `:app:assembleDebug` (APK 18.36.55) |
| Render APK footer | **PASS** — APK 18.36.55 terpasang dan dirender; screenshot ada di §7 |
| Keseimbangan kurung `AccountScreen.kt` setelah delta | 59/59 kurawal, 176/176 kurung |
| Forward/reverse delta 600 | exit `0`; salinan bersih identik setelah normalisasi LF/CRLF |
| Kompilasi delta 600 | **BELUM** — build Gradle diserahkan ke pengguna |
| Render delta 600 | **BELUM** — APK baru belum tersedia |

APK baseline 15.34 WIB (`57D7ED89…7D7A2B490`) sudah digantikan APK 18.36.55 (`C4AC0D09…0688E31`). APK 18.36.55 lebih muda dari source footer 17:36, memuat host Azure, dan tidak memuat `127.0.0.1:8080`; seluruh screenshot di §7 berasal dari APK itu. Namun APK tersebut **belum memuat delta 600** yang dibuat setelah validasi. Kompilasi dan render delta baru belum dijalankan.

## 5. Matriks skenario

Status **LULUS** di bawah merujuk APK pra-delta 18.36.55 (§0). Delta 600 hanya mengubah lebar maksimum pada layar >412 dp; geometri 412/360/font tidak berubah, tetapi seluruh regresi tetap harus diulang pada APK baru. Bounds diambil dari `uiautomator dump`, bukan koordinat gambar.

| # | Skenario | Harapan | Bukti runtime | Status |
|---|---|---|---|---|
| 1 | Posisi footer potret normal | Tombol dekat bawah area konten, jarak aman dari navigasi sistem, hero/panel di atasnya | `masuk-01-normal.png` + `.xml`: tombol `[42,1950][1038,2076]` @420; footer top 718,9 dp; tombol 76,6 dp di atas dasar area aman | **LULUS** |
| 2 | Tampilan tombol | Latar putih, border outline 1dp, pil, ikon berwarna 20dp di kiri, label 14/20 semibold | `masuk-02-footer-crop.png`: border `#827C93`, isi `#FFFFFF`, 379,4×48 dp, ikon 20, gap 12, label 600 14/20 | **LULUS** |
| 3 | 360 dp | Label terbaca, tombol dapat dijangkau, tidak terpotong | `masuk-03-360dp.png` + `.xml`: 16/328×48 dp, top/bottom 632/680 dp, langsung terlihat; catatan 2 baris utuh | **LULUS** |
| 4 | Skala teks 1,3 | Label tidak terpotong; konten dapat digulir; footer tetap terjangkau | `masuk-04-font13.png` @412 (label 22 dp, tombol 48 dp); `masuk-04b/04c-360-font13*`: footer tetap, hero bergulir 189 px, label utuh | **LULUS** |
| 5 | Lanskap | Konten dapat digulir, footer tidak menutupi konten, tombol terjangkau | APK pra-delta: `masuk-05-landscape.png`, `masuk-05b-landscape-scroll.png` + `.xml`: hero top 376→100 px, footer tetap 672, tombol 480×48 dp. Delta 600 mengecilkan tombol menjadi 380 dp; belum diuji | **PERLU UJI ULANG** |
| 6 | Satu ketukan membuka picker | Hanya satu picker sistem | `masuk-06-picker.png` + `.xml`: satu layar `Pilih akun`; logcat satu `START` `GoogleSignInActivity` | **LULUS** |
| 7 | Ketukan cepat berulang | Hanya satu picker | Ketukan ganda jarak 50 ms: `picker_starts=1`, hanya satu picker | **LULUS** |
| 8 | Batal picker | Kembali ke Masuk tanpa pesan gagal | `masuk-07-cancelled.png` + `.xml`: `buttons=1`, `errors=0`; picker tertutup, Masuk utuh | **LULUS** |
| 9 | Masuk berhasil | Picker akun uji, autentikasi, Beranda terbuka | `masuk-08a-loading.png` (Menyiapkan sesi), `masuk-08-success-beranda.png` + `.xml`: akun `shahky putra`, Beranda dan 3 draf tampil | **LULUS** |
| 10 | Gagal masuk dan retry | Panel error tampil; tombol yang sama menjadi jalur coba lagi | `masuk-09-error.png` + `.xml`: “Gagal masuk dengan Google / Koneksi ke API gagal”; jaringan dipulihkan, tombol sama ditekan → `masuk-09b-retry-success.png` (Beranda) | **LULUS** (gagal jaringan) |
| 11 | Sesi berakhir | Panel sesi berakhir dengan CTA Google bergaya sama | Tidak dapat dipicu: sesi hanya di memori dan backend terkunci; `MasukSessionExpiredState` tidak berubah | **TIDAK DAPAT DIPICU** |
| 12 | Penautan akun | Panel tautan, konfirmasi, batal, error tetap berfungsi | Tidak dapat dipicu: akun uji sudah tertaut; respons 409 butuh akun lama berpassword dan backend berubah | **TIDAK DAPAT DIPICU** |
| 13 | Konfigurasi Google tidak tersedia | Tombol nonaktif dan alasan tampil | Butuh varian build tanpa client ID; tidak dibuat pada putaran ini | **TIDAK DIUJI** |
| 14 | TalkBack | Satu label “Masuk dengan Google”; ikon dekorasi; target sentuh ≥48dp | TTS: “Masuk dengan Google. Tombol”; node fokus `[44,1932][1036,2064]` = 360×48 dp; hanya satu node klik; ikon tidak difokuskan; `masuk-12-talkback-*` | **LULUS** |
| 15 | Delta lebar 600 dp | Konten, hero, panel, dan footer 380 dp; pada 600 dp left 110 dp; 412/360 tidak berubah | Belum ada APK delta. Proyeksi: `(600 - 32 - 380) / 2 + 16 = 110`; tombol 380 dp | **MENUNGGU APK** |

Kegagalan sebelum panggilan backend (mis. Play Services offline) ditutup oleh Google Sign-In dan kembali ke Masuk tanpa panel; ini perilaku library, bukan `MasukErrorPanel`. Panel aplikasi baru muncul ketika panggilan backend gagal, seperti pada skenario 10. Skenario 5 dan 15 wajib diuji pada APK delta; skenario 1-4, 6-10, dan 14 diulang sebagai regresi.

## 6. Perbandingan dengan Stitch

Kolom Stitch memakai §2.1; kolom APK memakai bounds dan piksel §0. Angka dalam kurung adalah jarak dari dasar area aman/kontainer, karena area aman perangkat pada 412 dp hanya 867,4 dp sedangkan kontainer HTML 884.

| Atribut | Stitch 412×915 | APK 412 dp | Selisih |
|---|---|---|---|
| Footer top | 734 (150 dari bawah) | 718,9 (148,6 dari bawah) | -1,4 dp |
| Tombol top / bottom | 758 / 806 (126 / 78) | 742,9 / 790,9 (124,6 / 76,6) | -1,4 / -1,4 dp |
| Tinggi tombol | 48 | 48 | 0 |
| Tombol left / width | 16 / 380 | 16 / 379,4 | -0,6 dp |
| Jarak footer ke tombol | 24 | 24 | 0 |
| Jarak tombol ke dasar kontainer | 78 | 76,6 | -1,4 dp |
| Margin horizontal | 16 | 16 | 0 |
| Radius | 9999px (pil) | `RekapShape.Badge` (pil) | 0 visual |
| Border | 1px `#827C93` | 1dp `#827C93` (sampel piksel) | 0 |
| Latar | `#FFFFFF` | `#FFFFFF` (sampel piksel) | 0 |
| Ikon | 20×20, 4 warna | 20 dp, 4 path resmi | 0 visual |
| Jarak ikon–label | 12 | 12 | 0 |
| Padding tombol | 12px 24px | 12 dp 24 dp | 0 |
| Label | 600 14/20 “Lanjutkan dengan Google” | `labelLarge` 600 14/20 “Masuk dengan Google” | **Disengaja** — keputusan REQUIREMENTS |
| Teks sekunder | Paragraf privasi 12/16 | Catatan akun `bodySmall` 12/18 | **Disengaja** — halaman privasi HOLD |
| Font | Roboto Flex | Inter (fallback proyek) | **Deviasi lama** |
| 360×800 | Halaman menggulir 84px; tombol di bawah fold | Footer tetap, tombol 328×48 dp langsung terlihat | Perbedaan perilaku disengaja; `masuk-03-360dp.png` |
| 600×915 | Kontainer 412, tombol 380 | Pra-delta: kontainer 480, tombol 480 dp di left 60,2. Delta: tombol 380 dp di left 110 (proyeksi) | +100 dp pada APK lama; delta menutup selisih, **menunggu APK** |
| Font 1,3 | Tidak ditentukan | Label 22 dp, tombol tetap 48 dp, tidak terpotong | Lulus; `masuk-04-font13.png` (geometri tidak berubah) |
| Lanskap | Tidak ditentukan | Pra-delta: footer 480×48 dp. Delta: footer 380×48 dp (proyeksi) | **Perlu uji ulang**; `masuk-05-landscape.png` masih pra-delta |

Angka APK 412 dp tetap berlaku karena batas 380 dp tidak mengubah lebar pada ruang 380 dp. Baris 600 dp dan lanskap adalah kondisi pra-delta; hasil delta belum diukur.

## 7. Bukti runtime APK pra-delta

Perintah yang menghasilkan APK 18.36.55 (belum memuat delta 600):

```powershell
.\gradlew.bat :app:assembleDebug --console=plain '-PrekapApiBaseUrl=https://rekaptf-staging.kindmeadow-31f2a131.indonesiacentral.azurecontainerapps.io'
adb install -r app\build\outputs\apk\debug\app-debug.apk
```

Berkas di `docs/frontend-design/qa-preview/`:

- `masuk-13-apk-identity.txt` — ukuran, mtime, SHA-256, host dex, `lastUpdateTime`, bounds mentah, sampel warna.
- `masuk-01-normal.png` + `masuk-01-normal.xml` — potret 412 dp.
- `masuk-02-footer-crop.png` — crop 1080×380 px untuk border, radius, ikon, label.
- `masuk-03-360dp.png` + `.xml` — density 480.
- `masuk-04-font13.png` + `.xml`, `masuk-04b-360-font13.png`, `masuk-04c-360-font13-scroll.png` — skala 1,3.
- `masuk-05-landscape.png` + `.xml`, `masuk-05b-landscape-scroll.png` + `.xml` — lanskap sebelum/sesudah scroll.
- `masuk-06-picker.png` + `.xml`, `masuk-07-cancelled.png` + `.xml` — picker dan pembatalan.
- `masuk-08a-loading.png`, `masuk-08-success-beranda.png` + `.xml` — loading dan Beranda.
- `masuk-09-error.png` + `.xml`, `masuk-09b-retry-success.png` + `.xml` — gagal jaringan dan retry.
- `masuk-11-wide-600dp.png` — lebar 600 dp pada APK pra-delta (tombol 480 dp).
- `masuk-12-talkback-focus.png`, `masuk-12b-talkback-title.png`, `masuk-12-talkback-focus.xml`, `masuk-12-talkback-speech.txt` — fokus dan ucapan TTS.
- `masuk-10-session-expired.png` dan `masuk-11-link.png` **tidak ada** karena state tidak dapat dipicu; lihat §5 dan §8.

Delta 600 belum memiliki bukti runtime. Setelah pengguna menyediakan APK baru, ambil minimal:

- `masuk-14-delta-600dp.png` + XML — ukur tombol 380 dp dan left 110 dp pada 1576×2340, density 420.
- `masuk-15-delta-412dp.png` + XML — pastikan 379-380 dp dan footer tidak bergeser.
- `masuk-16-delta-360dp.png` + XML — tombol 328 dp, tetap terlihat.
- `masuk-17-delta-landscape.png` + XML — tombol 380×48 dp, konten bergulir, footer tetap.
- Ulangi picker tunggal, batal, login ke Beranda, dan cek hash APK baru.

Pengaturan perangkat dipulihkan ke 1080×2340, density 440, font 1.0, potret, TalkBack nonaktif, proxy kosong, Wi-Fi/data aktif. Overlay “AccessibilityEvent” pada tangkapan TalkBack adalah overlay debug TalkBack di perangkat, bukan UI aplikasi.

## 8. Batas dan risiko

- Skenario 11-13 tidak teruji runtime. Sesi berakhir butuh respons 401 dari backend, penautan butuh akun lama berpassword yang menghasilkan 409, dan tombol nonaktif butuh build tanpa client ID Google. Ketiganya berada di luar kewenangan QA karena backend, akun uji, dan varian build tidak diubah. Kode state terkait tidak berubah.
- Batas 480 dp pada APK pra-delta menghasilkan tombol 100 dp lebih lebar daripada kontainer Stitch 412 pada 600 dp. Delta `MASUK_WIDTH_600.patch` menurunkannya menjadi 380 dp. Proyeksi 600 dp adalah tombol 380 dp di left 110 dp, tetapi **belum dirender**; angka itu belum boleh dicatat sebagai hasil uji.
- Delta 600 hanya mengubah batas lebar maksimum; alur, state, dan jarak vertikal tidak berubah. Pada 412 dp dan 360 dp ruang konten sudah ≤ 380 dp, sehingga lebarnya secara perhitungan tidak berubah, tetapi regresi tetap wajib diulang pada APK delta. Pada lanskap 851 dp, footer menyusut dari 480 dp menjadi 380 dp dan harus diukur ulang.
- Delta belum dikompilasi. `:app:compileDebugKotlin` dan `:app:assembleDebug` perlu dijalankan pada APK baru; keberhasilan build footer sebelumnya tidak menjamin build delta.
- Paritas layar Masuk secara keseluruhan belum tercapai: ikon hero, ikon panel informasi, dan tipografi masih berbeda dari Stitch. Ini berada di luar delta lebar 600, tidak diubah pada RTF-D12, dan perlu irisan koreksi tersendiri.
- Jarak vertikal APK 1,4-2,0 dp lebih rapat daripada HTML pada 412/360/lanskap. Selisih ini masih dalam toleransi visual, tetapi bukan paritas piksel.
- Pada uji awal, satu kali Back dari picker sempat membawa task ke launcher. Perilaku itu tidak tereproduksi pada uji bersih berikutnya (Back menutup picker dan kembali ke Masuk); tidak dijadikan temuan, tetapi dicatat sebagai observasi transien.
- Kegagalan Google Sign-In sebelum panggilan backend (mis. Play Services offline) kembali ke Masuk tanpa panel. Panel `MasukErrorPanel` hanya terbukti untuk kegagalan panggilan backend; jalur error library tidak diubah.
- Audio TalkBack tidak direkam. Bukti berupa teks TTS “Masuk dengan Google. Tombol”, pohon aksesibilitas, bounds target 360×48 dp, dan screenshot fokus; overlay debug TalkBack menutupi sebagian tangkapan.
- APK adalah debug staging Azure, bukan rilis produksi. Data aplikasi dipertahankan; pengujian hanya login/logout dan tidak mengubah draf/transaksi akun uji.
- Belum ada commit/push. Commit parsial menunggu arahan dan baru ditandai `✅` setelah masuk `rekap-repo` dengan hash yang dapat diperiksa.

## 9. Serah terima

- **Sprint:** `RTF-D12` — Desember 1 (1–14 Desember 2026), status `☐` pekerjaan lokal.
- **Patch footer:** `docs/frontend-design/patches/MASUK_GOOGLE_FOOTER.patch`, 12.259 B, SHA-256 `D6A928895865BCCFD1791838138ED27D06C767E36DC6D3DA16DDB8AE619D6E07`; 4 berkas, 107+/48−.
- **Patch delta 600:** `docs/frontend-design/patches/MASUK_WIDTH_600.patch`, 1.547 B, SHA-256 `D94B2C78DBC62C469207A5AF8FDD48AA99169FDEAA7FEC68F48E76CD7E86C55A`; 1 berkas, 5+/2−; `AccountScreen.kt` `917EB2C0…345302` → `E4B011E5…DF7DE8`.
- **Pemeriksaan:** `git diff --check` exit 0 untuk berkas terlacak (QA dan sprint masih untracked); reverse delta pada worktree exit 0; reverse delta → footer pada salinan 4 berkas exit 0; forward footer → delta exit 0 dan roundtrip identik setelah normalisasi LF/CRLF; XML dan string valid; keseimbangan kurung 59/59 dan 176/176.
- **APK uji footer:** 59.390.030 B, build 2026-12-14 18:36:55, SHA-256 `C4AC0D09AA0C19998EBD3DB4921C6875738E41B9E5A50C22BB6267C6F0688E31`; terpasang 18:37:11 dengan data dipertahankan.
- **APK delta:** **belum ada**. Build, instalasi, pengukuran 412/360/lanskap/600, picker, batal, dan login ke Beranda wajib diulang setelah pengguna menyediakan APK baru.
- **Acuan HTML:** render 412×915 DPR 1.5; tombol 16/380×48, top 758, footer top 734, ikon 20, gap 12, border 1px `#827C93`, radius pil, label 600 14/20; pada 600×915 kontainer tetap 412 dengan tombol left 110.
- **Hasil APK footer:** tombol 16/379,4×48 dp; border `#827C93`, isi `#FFFFFF`; footer top 148,6 dp dari dasar area aman; tombol 76,6 dp dari dasar; 360 dp dan font 1,3 tanpa clipping; lanskap dapat digulir dengan footer tetap; picker tunggal, batal bersih, login ke Beranda, gagal/retry, dan TalkBack lulus.
- **Hasil delta:** proyeksi 600 dp = konten/footer 380 dp di left 110 dp; belum diukur. Hasil APK footer di atas tidak berlaku sebagai bukti delta.
- **Status QA:** **FOOTER PASS WITH LIMITS; DELTA 600 READY FOR APK** — skenario 1-10 dan 14 lulus pada APK footer; 11-13 tidak dapat dipicu; delta 600 menunggu APK baru. Commit/push menunggu arahan; status sprint tetap `☐`.
