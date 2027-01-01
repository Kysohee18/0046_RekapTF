# Sprint Backlog RekapTF — Desember 2026

## RTF-D41 — Penataan package MVVM

**Prioritas tinggi · Migrasi selesai · QA perangkat parsial** · [Branch refactor/mvvm](https://github.com/Kysohee18/0046_RekapTF/tree/refactor/mvvm) · Acuan v0.1.0-rc3 dan SRS v0.17.

RekapTF sudah memakai MVVM dan Repository. Pindahkan package secara bertahap tanpa mengubah tampilan, aturan bisnis, applicationId, rute, kontrak API, atau backend.

- [x] Petakan dependensi dan catat hasil build awal. Pisahkan modeldata, repository, service, dan OCR.
- [x] Tata view per fitur, viewmodel, ui.theme, dan navigation. Perbarui import serta referensi pengujian.
- [x] Jalankan unit test dan build debug serta release R8.
- [ ] Uji login, navigasi, OCR, dompet, transaksi dan PDF di HP.
- [ ] Lampirkan hasil regresi dan tinjauan sebelum merge. Pertahankan tag RC3 untuk pemulihan.

### Hasil verifikasi lokal D41

Sebelum dan sesudah migrasi, build debug dan release R8 berhasil. Seluruh 49 unit test debug lulus (34 OCR, 11 dompet dan rekap, 4 akun Google). Kompilasi pertama setelah pemindahan menemukan referensi package lama. Referensi sudah diperbaiki. Peringatan anotasi Kotlin dan API Compose masih ada.

Pemeriksaan struktur mencakup 41 file Kotlin asal. Directory dan RecapExportViewModel kini memiliki file tersendiri. Isi fungsi tetap sama setelah penyesuaian nama package. APK debug Azure staging memakai sertifikat yang sama dengan RC3. Pengujian perangkat dilakukan pada APK debug migrasi. QA akhir masih terbuka.

Untuk membuka kode main sebelum migrasi, klik dua kali [Kembali-ke-main.cmd](../scripts/Kembali-ke-main.cmd) di Windows dan pilih Yes. Buka folder yang muncul melalui Android Studio. Skrip membuka worktree terpisah pada commit `8432e551de67c0f112eec1e029aaa33ca2871a2e` tanpa mengganti branch, menghapus perubahan, atau memasang APK. Main ini mendahului perubahan Beranda RC2 dan RC3. Acuan migrasi adalah `7b7644d` dengan kode aplikasi RC3.

## Konteks sprint Desember

Periode 1–31 Desember 2026 (WIB). Status awal dicatat pada 30 November 2026. Rencana OCR dan status backend diperbarui pada 2 Desember 2026.

[Indeks progres mingguan](reports/sprints/README.md) · [Progres harian](reports/progress/PROGRESS_DAILY.md)

**Product Goal** — Siapkan APK yang dapat mendemokan pencatatan pemasukan UMKM dari masuk akun, mencatat transaksi manual atau dari bukti, hingga memeriksa rekap dan membuka laporan.

| Iterasi | Periode | Sprint Goal | Increment yang ditargetkan |
|---|---|---|---|
| Desember 1 | 1–14 Des | Alur pencatatan inti berjalan dari perangkat Android sampai API. | APK debug dan API dengan versi tercatat, serta skenario utama yang bisa diulang. |
| Desember 2 | 15–28 Des | Alur rekap dan bukti penerimaan PAM dapat dipresentasikan. | Demo rekap dan berkas, matriks verifikasi PAM, dan hasil staging jika akses tersedia. |

## Desember 1 · 1–14 Desember

| ID | Prioritas | Area | Pekerjaan | Kriteria penerimaan | Status awal |
|---|---|---|---|---|---|
| RTF-D01 | Utama | Android + API | Build APK debug dari sumber aktif dan uji akun | APK dapat terhubung ke API. Dua akun sintetis hanya melihat data masing-masing. Versi APK, commit API, dan perangkat dicatat. | Belum diverifikasi di APK terbaru |
| RTF-D02 | Utama | Android + API | Uji manual, OCR lokal, dan konfirmasi draf | Koreksi nominal dan tanggal tersimpan. Retry manual dengan request ID yang sama dan konfirmasi ulang masing-masing hanya menghasilkan satu transaksi. Rekap hanya memasukkan transaksi terkonfirmasi. | Belum diverifikasi di APK terbaru |
| RTF-D03 | Utama | Backend | Uji regresi Express dan PostgreSQL QA | Lint dan tes Express mencakup migrasi, rollback, persistensi, dan dompet bawaan memakai database uji terpisah. | Lulus pada Express `421962e`. 28 tes lokal lulus, termasuk 9 tes PostgreSQL. CI GitHub lulus |
| RTF-D04 | Utama | Backend | Build dan jalankan image Docker | Kontainer berjalan, port 8080 bisa diakses melalui pemetaan lokal dan health check melaporkan mode serta penyimpanan yang diharapkan. Tag atau digest dicatat. | Build dan smoke Express `421962e` lulus di Docker lokal dengan PostgreSQL 17 QA |
| RTF-D09 | Utama | SRS | Finalisasi aturan pemetaan struk dan bukti transfer | SRS dan diagram menjelaskan bidang utama, crop bidang yang belum terbaca, opsi kirim gambar utuh setelah tindakan pengguna, respons JSON, tinjauan/koreksi draf, dan penolakan bukti di luar cakupan. | **Acuan terkunci.** Gunakan SRS v0.17 yang diserahkan. Uji kesesuaian implementasi Android pada RTF-D10 dan RTF-D11, termasuk fallback saat OCR kosong dan jenis bukti belum dikenali. |
| RTF-D12 | Utama | Android UI | Samakan tombol Google layar Masuk dengan Stitch dan tempatkan di footer | Tombol berada di footer dekat bawah pada potret normal, berlatar putih, border outline, bentuk pil, ikon Google berwarna di kiri label **“Masuk dengan Google”**, dan dibaca sebagai satu kontrol TalkBack. Tetap terbaca dan terjangkau pada 360 dp, skala teks 1,3, dan lanskap dengan scroll. Pada 600 dp, kontainer Masuk mengikuti lebar Stitch 412 dan tombol 380 dp. Satu ketukan membuka satu picker; batal tanpa pesan gagal; masuk berhasil membuka Beranda; sesi berakhir dan penautan tetap berfungsi. | ☐ APK Azure `E1B2D0DA…B3881C` terpasang. Tombol 600 dp terukur 380 dp dengan margin 110 dp; buka dan batal picker lulus. Login sampai Beranda terverifikasi pada APK Azure yang sama. Perbandingan visual lengkap masih tertunda. |
| RTF-D13 | Pendukung | Android UI | Migrasikan teks, warna, dan ukuran statis ke resource | Seluruh teks UI memakai `stringResource` tanpa ID ganda; warna hex hanya di `colors.xml` dan dimuat `colorResource`; ukuran memakai `dimensionResource`/token tema dan teks `sp` melalui `toSp()`. Tampilan, alur Masuk, navigasi, state error/disabled, font 1,3, 360/412/600 dp, dan lanskap tidak berubah. | ☐ Build APK Azure `E1B2D0DA…B3881C` lulus. Manifest APK bersih dari izin/fitur kamera, FileProvider capture, dan izin penyimpanan media baru. Login Azure, buka/batal Photo Picker, serta pemilihan terkontrol 1 gambar terverifikasi (state kosong → picker terbuka terkonfirmasi → Tambahkan (1) → pratinjau 1 gambar). QS04 (Livin’ Transfer Rp61.100, 16 Nov 2026) diproses: draf nominal 61100, tanggal 16 Nov 2026, belum dikonfirmasi (lulus nominal/tanggal; jalur belum terverifikasi). STRUK_SYNTH_001 (`docs/fixtures/bukti-sintetis.png`, acuan Rp125.000, 2026-11-22) diproses terkontrol: draf 125000, 22 Nov 2026, “Pembayar Contoh”, belum dikonfirmasi. Rekap Nov (1–30 Nov 2026) sebelum draf sintetis: Rp 0, 0 transaksi terkonfirmasi (`azure-101`); cek Rekap sesudah terblokir karena navigasi tab gagal lalu force-stop membuat sesi logout (`azure-125/126`). Batch, QS02 QRIS/out-of-scope, blur/AI, pilih ulang, “Buka semua draf”, regresi visual penuh 1.3/lanskap, dan dimensi Masuk masih tertunda/terblokir. |

## Desember 2 · 15–28 Desember

| ID | Prioritas | Area | Pekerjaan | Kriteria penerimaan | Status awal |
|---|---|---|---|---|---|
| RTF-D05 | Utama | Android + API | Uji rekap, filter tersimpan, dan laporan | Total rekap sesuai transaksi pada periode uji. PDF dapat disimpan dan dibuka, dan snapshot JSON lama bisa dibaca tanpa mengubah riwayat. | Belum diverifikasi di APK terbaru |
| RTF-D06 | Utama | Android + API | Rekam bukti rubrik PAM dan latihan demo | Bukti per operasi untuk lima kandidat CRUDS (kategori, pengirim, draf, transaksi, rekap tersimpan), empat entitas yang berelasi, dan baca/tulis berkas. Catat penafsiran dynamic fields yang masih perlu dikonfirmasi. | Pemetaan tersedia. Bukti demo belum lengkap |
| RTF-D07 | Jika akses siap | Backend + Android | Verifikasi Azure, Neon dan DeepSeek pada staging | Health terjangkau lewat HTTPS dan melaporkan PostgreSQL. Data sintetis tetap tersedia setelah API dimulai ulang. Verifikasi DeepSeek dari alur bukti yang diizinkan SRS. | **Parsial.** Swagger aktif dan [10 pemeriksaan HTTPS lulus](https://github.com/Kysohee18/RekapTF-backend/blob/main/testing-qa/hasil-uji-azure-staging.md). DeepSeek langsung, sesi terautentikasi, dan persistensi setelah restart masih terbuka pada AT-09. |
| RTF-D08 | Jika masuk demo | Android + API | Uji Google Sign-In dan penautan akun | APK dengan audience yang sama dapat masuk lewat Google dan menautkan akun yang diuji. Hasil dan konfigurasi tanpa kredensial dicatat. | Belum diverifikasi di lingkungan demo |
| RTF-D10 | Utama setelah RTF-D09 | Android + Backend Express | Selesaikan pemetaan ML Kit dan opsi pembacaan DeepSeek | Bidang utama valid disimpan sebagai draf tanpa AI. Jika sebagian bidang belum terbaca dan labelnya dapat dipetakan, kirim hanya crop bidang yang diperlukan. Jika ML Kit tidak membaca teks dan jenis bukti belum dikenali, tampilkan pilihan jenis bukti dan aksi **Coba baca dengan AI** sebelum mengirim gambar utuh. Untuk bukti dalam cakupan dengan jenis yang sudah dikenali, ikuti cabang pemulihan gambar utuh pada SRS. DeepSeek mengembalikan JSON terbatas; pengguna meninjau atau mengoreksi hasil sebelum konfirmasi. Bukti di luar cakupan atau transfer gagal tidak dikirim ke AI. | **Parsial/WIP, belum memenuhi acceptance.** ML Kit dan endpoint crop tersedia. Android masih membaca respons crop dari nama bidang padahal API mengembalikan field dan value. Tambahkan aksi Coba baca dengan AI untuk kondisi OCR kosong dan jenis bukti belum dikenali, lalu uji pada APK. |
| RTF-D11 | Setelah RTF-D10 | QA Android + Backend | Uji cabang pemetaan dan opsi AI serta ukur dampaknya | Uji struk dan transfer sintetis yang terbaca penuh, sebagian terbaca, dan tidak terpetakan. Periksa jenis bukti, nominal, tanggal, status transfer, jumlah panggilan AI, ukuran kiriman, token input/output bila provider menyediakannya, waktu di perangkat, respons JSON tidak lengkap, serta koreksi manual. Untuk OCR kosong dengan jenis bukti belum dikenali, pastikan gambar utuh baru dikirim setelah pengguna memilih jenis bukti dan aksi AI. Catat hasil mock dan provider aktual secara terpisah. | **Belum dimulai.** Uji end-to-end, ukuran/token, dan provider live belum dicatat. |
| RTF-D14 | Utama | Android UI | Terapkan Material 3 Expressive pada tema, tombol, pemuatan, panel tambah, dan filter Rekap | Target sentuh terjangkau dan konten bisa digulir pada skala teks besar. | ☐ PARTIAL. APK Azure 0B7C136A, 22 tes lulus. [Masuk 360 dp](frontend-design/qa-preview/rtf-d14-masuk-360-font13.png) dan [sesudah gulir](frontend-design/qa-preview/rtf-d14-masuk-scroll.png) terverifikasi. QA setelah login tertunda. |
| RTF-D15 | Utama | Android UI | Terapkan Dark Bento Pop pada Material 3 Expressive dengan Roboto Flex, navigasi, kartu dan panel tambah | Periksa kontras, nominal, posisi tombol Google dan keterbacaan pada 360 dp dengan teks 130%. | ☐ PARTIAL. APK 97A8BB13, 22 tes lulus. [Masuk](frontend-design/qa-preview/rtf-d15-masuk.png) di APK asli. [Beranda](frontend-design/qa-preview/rtf-d15-beranda-sintetis.png) memakai data sintetis. QA akun Azure dan perangkat fisik tertunda. |
| RTF-D16 | Utama | Android UI | Terapkan Dark Bento Pop pada unggah, hasil batch, formulir, detail transaksi, Rekap, Data dan akun serta pencarian direktori | Kolom nominal dapat dibuka, Rp0 ditolak saat pencatatan manual, kartu dan label terbaca dengan teks 130%. | ☐ PARTIAL. Material 3 1.5.0, 22 tes lulus. [Masuk di HP](frontend-design/qa-preview/rtf-d16-masuk-perangkat.png). [Validasi sintetis](frontend-design/qa-preview/rtf-d16-validasi-nol.png). Uji sesi Azure, OCR dan PDF tertunda. |
| RTF-D17 | Utama | Android | Seragamkan ikon, ringankan navigasi dan pembacaan bukti, sediakan Coba baca dengan AI saat teks kosong. | QRIS ditolak, transfer lengkap tanpa AI, gambar tanpa teks memerlukan pilihan pengguna. | ☐ PARTIAL. 27 tes lulus. [Bukti dan batas pengujian](frontend-design/QA_OCR_NAVIGASI_RTF_D17.md). AI langsung dan kinerja HP kelas rendah belum diuji. |
| RTF-D18 | Utama | Android UI | Indikator tab bergerak, sentuhan 80 ms, transisi halaman 233 ms. | Arah dapat berubah saat animasi berjalan. Target 60 FPS. | ☐ PARTIAL. 27 tes lulus. Pengujian navigasi terisolasi di HP menunjukkan frame terlambat. [Catatan](reports/progress/PROGRESS_DAILY.md). |
| RTF-D19 | Utama | Android UI | Ukur dan optimalkan navigasi setelah masuk di M1906G7G. | 60 FPS stabil pada layar aplikasi asli. | ☐ Belum lulus. [Hasil pengukuran](frontend-design/QA_MOTION_RTF_D19.md). |
| RTF-D20 | Utama | Android UI | Gunakan kembali hitungan, kelompok tanggal dan nominal selama data sama. Pisahkan jenis konten Rekap. | Ukur tab pada HP 60 Hz. | ☐ APK debug Azure 97315F1F terpasang di M1906G7G. Menunggu pengujian pengguna. |
| RTF-D21 | Utama | Android UI | Gunakan hasil per sesi, perbarui tab di latar belakang dan persingkat transisi menjadi 150 ms. | Back, filter, scroll, pergantian akun dan waktu frame diuji di HP. | ☐ APK debug Azure A39CF34C terpasang. Pengujian oleh pengguna. |
| RTF-D22 | Utama | Android UI | Hitung grafik Rekap di latar belakang dan tunggu transisi saat hasil masih sesuai. | Periksa waktu buka, periode, total dan grafik. | ☐ APK debug Azure B5F8E698 terpasang. Pengujian oleh pengguna. |
| RTF-D23 | Utama | Android · Periode | Gunakan tanggal Jakarta untuk periode relatif, perbaiki label tutup dan gulir layar pendek. | Coba Bulan ini → Minggu ini → Hari ini serta lanskap Draf dan Transaksi. | ☐ QA perangkat tertunda. |
| RTF-D24 | Utama | Android · Validasi | Format Rupiah, tolak nominal salah, tanggal tidak sah dan isian melebihi batas. | Tempel Rp 1.250.000, cek nol, angka negatif, tanggal terbalik dan retry. | ☐ QA perangkat tertunda. |
| RTF-D25 | Utama | Android · Dompet usaha | Akses dari Beranda dan Data dan akun. Tambah, lihat, ubah, jadikan utama dan arsip. | Pastikan dompet utama tidak dapat diarsipkan dan data dua akun terpisah. | ☐ QA perangkat tertunda. |
| RTF-D26 | Utama | Android · Pemasukan | Pilih dompet saat catat manual atau konfirmasi draf. Filter riwayat dan tampilkan nama dompet. | Pastikan dompet arsip tersedia pada riwayat dan tidak menerima pemasukan baru. | ☐ QA perangkat tertunda. |
| RTF-D27 | Utama | Android · Rekap | Filter per dompet dan validasi tanggal, nominal, jumlah, ID dan total dari API. | Bandingkan Semua dompet dan masing-masing dompet dengan transaksi terkonfirmasi. | ☐ QA perangkat tertunda. |
| RTF-D28 | Utama | Android · OCR | Ditunda sesuai arahan pengguna. Tidak ada perubahan OCR. | Uji OCR dan batch ditunda. | ☐ Ditunda. |
| RTF-D29 | Utama | Android · Berkas | Sarankan Download, periksa hasil aktif sebelum ekspor dan validasi bilangan snapshot JSON. | Periksa PDF, pembatalan, snapshot rusak dan batas 4 MiB di perangkat. | ☐ QA perangkat tertunda. |
| RTF-D30 | Utama | Android · Integritas | Tambah 11 tes lokal untuk nominal, kursor, tanggal, dompet, duplikasi dan total. | Uji dua akun, retry dalam jaringan terputus dan konfirmasi ganda di Azure masih tertunda. | ☐ QA perangkat tertunda. |
| RTF-D31 | Utama | Android · Regresi | Build debug Azure F2C429DD terpasang di M1906G7G. SHA-256 sama. 38 tes unit lulus. | AT-01 sampai AT-11 belum seluruhnya diuji. Pengguna melakukan uji perangkat. | ☐ QA perangkat tertunda. |
| RTF-D32–D35 | Utama | QA | QA dihentikan atas arahan pengguna. Formulir uji QA-D34-2937 belum disimpan. | Belum ada putusan akhir untuk dompet, PDF dan pemulihan sesi. | ☐ Ditunda. |
| RTF-D36 | Utama | FR-DRF-02 | Pilihan Struk atau Livin’ untuk konfirmasi dan status lokal. Kirim satu gambar melalui API tanpa jenis tambahan. | Verifikasi DeepSeek dan JSON pada bukti tunggal dan batch ditunda. | ☐ Build 0F6BC4FA, QA ditunda. |
| RTF-D37 | Utama | FR-DRF-04 | Akses Catat manual dari kegagalan bukti tunggal dan batch, serta pilih ulang. | Periksa tombol dan Back saat QA dilanjutkan. | ☐ Build 0F6BC4FA, QA ditunda. |
| RTF-D38 | Utama | FR-DRF-03 | Tandai nominal, tanggal dan isian opsional yang belum terbaca. Blokir konfirmasi bila nominal atau tanggal belum sah. | Uji koreksi tanpa menimpa isian lokal yang valid. | ☐ Build 0F6BC4FA, QA ditunda. |
| RTF-D39 | Utama | FR-DRF-04 | Draf 404 menawarkan Coba lagi, pilih ulang dari galeri atau Catat manual. | Bedakan 404 dan gangguan jaringan saat uji. | ☐ Build 0F6BC4FA, QA ditunda. |
| RTF-D40 | Utama | FR-TRX-03 | Catatan terbuka. Android menyaring pemasukan secara lokal. Filter tipe pada API Express belum tersedia. | Backend dikunci. Tidak ada perubahan server. | ☐ Ditunda. |

RTF-D02 tetap memeriksa alur yang tersedia saat ini. Terapkan RTF-D10 berdasarkan SRS v0.17 yang telah dikunci. Tutup item setelah perilaku APK dan hasil uji pada RTF-D11 terdokumentasi.

## Penutupan · 29–31 Desember

Cocokkan APK, versi API, versi SRS yang disepakati, README, dan skenario presentasi. Catat lingkungan yang benar-benar digunakan. Jika staging belum lolos, gunakan hasil demo lokal yang sudah diuji dan bawa pekerjaan tersisa ke Product Backlog. Tanggal 31 Desember adalah rekap penyerahan.

## Pelaksanaan dan Definition of Done

- Planning pada 1 dan 15 Desember. Pilih item yang mendukung Sprint Goal, sepakati kapasitas, lalu tentukan langkah verifikasi dan dependensi.
- Periksa progres setiap hari kerja. Catat langkah berikutnya dan hambatan, lalu sesuaikan Sprint Backlog berdasarkan hasil.
- Review dan Retrospective pada 14 dan 28 Desember. Peragakan Increment, catat masukan serta pekerjaan yang kembali ke backlog, lalu pilih satu perbaikan proses.
- Item selesai setelah kriteria penerimaan terpenuhi, pemeriksaan relevan lulus di lingkungan yang disebut, dan tautan bukti serta versi tersedia. Cocokkan perubahan alur dengan README dan SRS. Gunakan data sintetis dan simpan rahasia di konfigurasi lingkungan.
- Waktu dan kegiatan di atas adalah penerapan praktik Scrum untuk proyek PAM. [Scrum Guide 2020](https://scrumguides.org/scrum-guide.html)

## Pelacakan di GitHub

Gunakan satu Issue per item yang diambil. Cantumkan ID, Sprint Goal terkait, kriteria penerimaan, dependensi, dan bukti. Jika tim memakai GitHub Projects, tetapkan Iteration 14 hari mulai 1 Desember, lalu gunakan Status **Todo**, **In progress**, **In review**, atau **Done**. Catat hambatan di Issue dan tautkan commit atau PR yang mendukung penyelesaian. [GitHub Projects — Iteration fields](https://docs.github.com/en/issues/planning-and-tracking-with-projects/understanding-fields/about-iteration-fields)

Ringkasan harian dan mingguan berada pada [log progres harian](reports/progress/PROGRESS_DAILY.md) dan [indeks sprint mingguan](reports/sprints/README.md). Perbarui dua dokumen itu berdasarkan hasil yang benar-benar tercatat.

| Target | Isi pembaruan mingguan |
|---|---|
| 7 Des | Hasil awal build dan pengujian Android/API serta kendala yang masih terbuka. |
| 14 Des | Bukti Sprint Review pertama dan item yang perlu dijadwalkan ulang. |
| 21 Des | Hasil pengujian rekap, berkas, dan kesiapan staging. |
| 28 Des | Bukti Sprint Review kedua dan status rubrik PAM. |
| 31 Des | Versi artefak penyerahan, hasil aktual, dan pekerjaan tersisa. |

Catat tanggal aktual, ID Issue, perubahan, status, hasil uji, dan hash commit atau PR setelah ada bukti. Jika rubrik mata kuliah mensyaratkan pembaruan README mingguan atau jumlah commit tertentu, penuhi melalui perubahan kerja yang nyata dan jangan membuat histori sintetis.

## QA RTF-D41 MVVM (2027-01-01) dan rilis Android 0.1.1

Builder menguji APK debug di Android 13 selama 13 menit. Azure staging merespons HTTP 200. Validasi nama dompet kosong, riwayat dompet utama dan dialog perubahan belum disimpan berhasil. Tidak ada kegagalan fungsional yang dilaporkan pada skenario yang selesai. Mayoritas skenario lanjutan belum diuji. Pengukuran debug mencatat 8,47% frame tersendat dan P95 69 ms. Target 60 FPS belum terbukti.

Pengujian sebelumnya memeriksa login dua akun, navigasi, penolakan nominal nol, tanggal kosong, filter rekap, pemulihan OCR dan snapshot. PDF sesuai layar termasuk nama dompet, periode, jumlah, total dan baris transaksi. Pembukaan eksternal belum terkonfirmasi meskipun Android mencantumkan Google Files sebagai penangan PDF. Bukti mentah disimpan lokal demi privasi.

Keputusan pemilik proyek mengizinkan merge dan rilis dengan QA parsial setelah build R8, 49 unit test debug dan perbandingan kode RC3 lulus. Tidak ada persetujuan QA menyeluruh. Lanjutkan pengujian duplikasi transaksi, retensi dompet arsip, jaringan, isolasi API, AI, pembukaan PDF dan performa pada APK rilis. [Catatan rilis](https://github.com/Kysohee18/0046_RekapTF/releases/tag/v0.1.1).
