# Progres harian RekapTF

Pembaruan per **26 Desember 2026 (WIB)**. Catatan ini merangkum aktivitas yang memiliki sumber di [log kerja](../../../log-kerja.md) atau pemeriksaan yang tercatat pada sesi ini. Catatan tidak menggantikan bukti uji aplikasi.

[Indeks sprint dan ringkasan mingguan](../sprints/README.md) · [Sprint Backlog](../../sprint-desember-2026.md)

## Cara membaca

- Satu tanggal menggunakan satu baris; tambahkan pembaruan pada baris tanggal itu.
- **Dilaporkan** berarti berasal dari laporan/handoff dan belum diuji ulang pada catatan ini.
- **PASS** hanya berlaku pada ruang lingkup pemeriksaan yang disebutkan.
- **NOT RUN** berarti pemeriksaan belum dilakukan; jangan dianggap lulus.
- `—` berarti belum ada commit yang bisa dirujuk. Jangan menebak hash atau waktu kerja.

## Progres per hari

| Tanggal (WIB) | Perubahan / hasil | Bukti dan status verifikasi | Tindak lanjut / batas | Commit |
|---|---|---|---|---|
| 2 Des 2026 | RTF-D09 dicatat sebagai prasyarat revisi SRS untuk alur bukti; implementasi pemetaan OCR belum dimulai pada catatan tersebut. | **Dilaporkan**, sumber [log kerja](../../../log-kerja.md). | Selesaikan tinjauan SRS sebelum mengambil RTF-D10 dan RTF-D11. | — |
| 4 Des 2026 | Perbaikan navigasi setelah penghapusan transaksi dan audit UX/routing dicatat. | **Dilaporkan dari log kerja**; pemeriksaan build APK atas perubahan terbaru belum dicatat. | Jalankan build dan skenario navigasi pada APK terbaru, lalu catat hasil aktual. | — |
| 5 Des 2026 | README Android/backend mengikuti pola ringkasan, cakupan, teknologi, quick start, pengujian, dokumentasi, dan progres. Catatan sprint dipisah menjadi ringkasan mingguan dan log harian. Review independen menemukan RTF-D10 salah berstatus: kode punya fallback gambar otomatis, tetapi aksi **Coba baca dengan AI** belum ada. SRS dikunci dan [10 pemeriksaan HTTPS Azure staging lulus](https://github.com/Kysohee18/RekapTF-backend/blob/main/testing-qa/hasil-uji-azure-staging.md). Prioritas Android: pembacaan hasil crop, UC-10 dompet, dan tombol Coba baca dengan AI. | **PASS format/tautan README. PASS re-review backlog:** RTF-D09 mencatat konflik redaksi SRS/diagram, RTF-D10 parsial/WIP dan tertahan, RTF-D11 belum diuji. | Gradle, npm, uji perangkat, OCR end-to-end, dan staging **NOT RUN** pada pekerjaan dokumentasi ini. Perubahan masih lokal dan belum di-commit. | — |
| 26 Des 2026 | RTF-D14 · Material 3 Expressive dan dimensi Masuk | **PARTIAL**. APK 0B7C136A, 22 tes lulus. [Masuk](../../frontend-design/qa-preview/rtf-d14-masuk.png) dan [360 dp dengan font 1,3](../../frontend-design/qa-preview/rtf-d14-masuk-scroll.png) diuji pada Pixel 8a API 33. | Periksa layar setelah login dan perangkat fisik. | — |
| 27 Des 2026 | RTF-D15 · Dark Bento Pop | **PARTIAL**. Pixel 8a API 33, 22 tes lulus. [Masuk 360 dp, teks 130%](../../frontend-design/qa-preview/rtf-d15-masuk-360-font13.png) pada APK debug. Pratinjau sintetis [Beranda](../../frontend-design/qa-preview/rtf-d15-beranda-sintetis-360.png), [Draf](../../frontend-design/qa-preview/rtf-d15-draf-sintetis-360.png), [Transaksi](../../frontend-design/qa-preview/rtf-d15-transaksi-sintetis-360.png) dan [Tambah](../../frontend-design/qa-preview/rtf-d15-tambah-sintetis-360.png). | Uji navigasi dengan akun Azure, unggah bukti, Rekap, PDF dan Data dan akun pada perangkat. | — |
| 27 Des 2026 | RTF-D16 · Formulir dan laporan | **PARTIAL**. APK 51C9E3C9 terpasang pada M1906G7G. [Masuk](../../frontend-design/qa-preview/rtf-d16-masuk-perangkat.png). Emulator API 37 dengan data sintetis untuk [Unggah](../../frontend-design/qa-preview/rtf-d16-unggah-sintetis.png), [Batch](../../frontend-design/qa-preview/rtf-d16-batch-sintetis.png), [Draf](../../frontend-design/qa-preview/rtf-d16-draf-360-font13.png), [Manual](../../frontend-design/qa-preview/rtf-d16-manual-360-font13.png), [Detail](../../frontend-design/qa-preview/rtf-d16-detail-sintetis.png), [Rekap](../../frontend-design/qa-preview/rtf-d16-rekap-sintetis.png) dan [Akun](../../frontend-design/qa-preview/rtf-d16-akun-360-font13.png). | Uji setelah masuk, galeri, OCR, PDF, direktori dan navigasi di HP. | — |
| 28 Des 2026 | RTF-D17 · OCR, ikon dan navigasi | **PARTIAL**. APK F1FCEEB3 terpasang di HP, 27 tes lulus. [Uji ML Kit lokal dan animasi](../../frontend-design/QA_OCR_NAVIGASI_RTF_D17.md). | Uji layanan AI dengan bukti sintetis, batch dan animasi di HP kelas rendah. | — |
| 28 Des 2026 | RTF-D18 · Animasi navigasi | **PARTIAL**. APK E08D02DE terpasang di M1906G7G 60 Hz. Pratinjau debug dengan konten sederhana, 12 ketukan per putaran. gfxinfo mencatat 10/331 frame terlambat pada jeda 360 ms, 13/99 pada 35 ms, 3/103 pada 45 ms dengan pergantian arah. Tab terakhir cocok dengan Draf. | Uji layar penuh setelah masuk dan verifikasi anggaran 16,67 ms. | — |
| 28 Des 2026 | RTF-D19 · Perpindahan tab | **PARTIAL**. APK 272A2BD2, Azure staging. [Pengukuran pada HP](../../frontend-design/QA_MOTION_RTF_D19.md). 23/483 frame terlambat pada penggunaan biasa dan 13/124 saat ketukan cepat. | Kurangi biaya penyusunan konten tab. Uji akhir menunggu izin. | — |
| 28 Des 2026 | RTF-D20 · Compose | Kurangi hitung ulang Draf, Transaksi, Beranda dan Rekap. | Build Azure 97315F1F terpasang. Pengukuran oleh pengguna. | — |
| 28 Des 2026 | RTF-D21 · Navigasi | Beranda, Draf, Transaksi dan Rekap menggunakan hasil yang sesuai saat menyegarkan data. APK Azure A39CF34C terpasang di M1906G7G. | Uji navigasi, isolasi akun dan 60 FPS oleh pengguna. | — |
| 29 Des 2026 | RTF-D22 · Rekap | Grafik dihitung sekali per respons di latar belakang. APK Azure B5F8E698 terpasang di M1906G7G. | Uji waktu buka dan kesesuaian periode oleh pengguna. | — |
| 29 Des 2026 | RTF-D23 · Periode | Gunakan tanggal Jakarta untuk periode relatif, perbaiki label tutup dan gulir layar pendek. | Coba Bulan ini → Minggu ini → Hari ini serta lanskap Draf dan Transaksi. | — |
| 29 Des 2026 | RTF-D24 · Validasi | Format Rupiah, tolak nominal salah, tanggal tidak sah dan isian melebihi batas. | Tempel Rp 1.250.000, cek nol, angka negatif, tanggal terbalik dan retry. | — |
| 29 Des 2026 | RTF-D25 · Dompet usaha | Akses dari Beranda dan Data dan akun. Tambah, lihat, ubah, jadikan utama dan arsip. | Pastikan dompet utama tidak dapat diarsipkan dan data dua akun terpisah. | — |
| 29 Des 2026 | RTF-D26 · Pemasukan | Pilih dompet saat catat manual atau konfirmasi draf. Filter riwayat dan tampilkan nama dompet. | Pastikan dompet arsip tersedia pada riwayat dan tidak menerima pemasukan baru. | — |
| 29 Des 2026 | RTF-D27 · Rekap | Filter per dompet dan validasi tanggal, nominal, jumlah, ID dan total dari API. | Bandingkan Semua dompet dan masing-masing dompet dengan transaksi terkonfirmasi. | — |
| 29 Des 2026 | RTF-D28 · OCR | Ditunda sesuai arahan pengguna. Tidak ada perubahan OCR. | Uji OCR dan batch ditunda. | — |
| 29 Des 2026 | RTF-D29 · Berkas | Sarankan Download, periksa hasil aktif sebelum ekspor dan validasi bilangan snapshot JSON. | Periksa PDF, pembatalan, snapshot rusak dan batas 4 MiB di perangkat. | — |
| 29 Des 2026 | RTF-D30 · Integritas | Tambah 11 tes lokal untuk nominal, kursor, tanggal, dompet, duplikasi dan total. | Uji dua akun, retry dalam jaringan terputus dan konfirmasi ganda di Azure masih tertunda. | — |
| 29 Des 2026 | RTF-D31 · Regresi | Build debug Azure F2C429DD terpasang di M1906G7G. SHA-256 sama. 38 tes unit lulus. | AT-01 sampai AT-11 belum seluruhnya diuji. Pengguna melakukan uji perangkat. | — |
| 29 Des 2026 | RTF-D32–D35 · QA | QA dihentikan atas arahan pengguna. Formulir uji QA-D34-2937 belum disimpan. | Ditunda. Belum ada putusan akhir untuk dompet, PDF dan pemulihan sesi. | — |
| 29 Des 2026 | RTF-D36 · FR-DRF-02 | Pilihan Struk atau Livin’ untuk konfirmasi dan status lokal. Kirim satu gambar melalui API tanpa jenis tambahan. | Build 0F6BC4FA, QA ditunda. Verifikasi DeepSeek dan JSON pada bukti tunggal dan batch ditunda. | — |
| 29 Des 2026 | RTF-D37 · FR-DRF-04 | Akses Catat manual dari kegagalan bukti tunggal dan batch, serta pilih ulang. | Build 0F6BC4FA, QA ditunda. Periksa tombol dan Back saat QA dilanjutkan. | — |
| 29 Des 2026 | RTF-D38 · FR-DRF-03 | Tandai nominal, tanggal dan isian opsional yang belum terbaca. Blokir konfirmasi bila nominal atau tanggal belum sah. | Build 0F6BC4FA, QA ditunda. Uji koreksi tanpa menimpa isian lokal yang valid. | — |
| 29 Des 2026 | RTF-D39 · FR-DRF-04 | Draf 404 menawarkan Coba lagi, pilih ulang dari galeri atau Catat manual. | Build 0F6BC4FA, QA ditunda. Bedakan 404 dan gangguan jaringan saat uji. | — |
| 29 Des 2026 | RTF-D40 · FR-TRX-03 | Catatan terbuka. Android menyaring pemasukan secara lokal. Filter tipe pada API Express belum tersedia. | Ditunda. Backend dikunci. Tidak ada perubahan server. | — |
