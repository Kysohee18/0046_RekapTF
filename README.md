# RekapTF

RekapTF membantu UMKM mencatat pemasukan manual, membuat draf dari struk yang jelas atau bukti transaksi Livin’ by Mandiri, dan melihat rekap per periode. Pengembangan dilakukan bertahap sesuai [log kerja](log-kerja.md).

Repositori ini memuat aplikasi Android Jetpack Compose. Riwayat pengumpulan Sprint 1 dicatat di bawah sebagai acuan historis.

## Sprint Desember 2026

Dua sprint berlangsung pada **1–14** dan **15–28 Desember**. Penutupan dan penyerahan berlangsung **29–31 Desember**. [Sprint Backlog dan jadwal pelaporan GitHub](docs/sprint-desember-2026.md)

## Status pengembangan per 4 Desember 2026

Status berikut merujuk pada cakupan aplikasi dan bukti uji yang sudah tersedia.

Acuan perilaku adalah **SRS RekapTF v0.17** yang telah dikunci. Backend memakai Node.js dan Express, dengan PostgreSQL di Neon untuk staging.

| Bagian | Sudah ada | Bukti yang masih diperlukan |
|---|---|---|
| Akun UMKM | Masuk dan membuat akun lewat Google, penautan akun lama dengan verifikasi kepemilikan, penyegaran sesi, dan logout. | Uji Google Sign-In dan isolasi dua akun dari APK staging. |
| Bukti dan draf | ML Kit membaca bukti di Android. Bidang utama valid menghasilkan draf tanpa AI. DeepSeek hanya membaca crop bidang yang diperlukan atau satu gambar utuh saat jenis bukti didukung dan strukturnya tidak dapat dipetakan. | Uji ketiga jalur dengan APK staging dan bukti sintetis. |
| Pencatatan manual | Input manual dengan `requestId` untuk retry, daftar dan pencarian transaksi. | Uji gangguan jaringan dan pengiriman ulang dari perangkat, lalu periksa riwayat serta total rekap. |
| Rekap dan berkas | Rekap per periode, filter tersimpan, ekspor/buka PDF, baca snapshot JSON. | Uji rekap kosong, perubahan data saat proses ekspor, pemilih dokumen, dan hasil yang sesuai dengan layar. |
| Ketentuan PAM | Kandidat lima CRUDS dan empat entitas terkait sudah dipetakan. | Demo setiap operasi, termasuk Create draf lewat ekstraksi. Konfirmasikan tafsir `dynamic fields` dengan dosen. |
| Integrasi staging | Azure Container Apps dan Neon staging merespons melalui HTTPS. Build lokal dan 22 tes unit Android lulus. | Lengkapi uji transaksi, rekap, dan persistensi dari APK sesuai AT-09. |

## Riwayat pengumpulan Sprint 1

| Sprint | Fitur | Status | Bukti |
|---|---|---|---|
| 1 | Setup Awal Proyek | ✅ Commit `8933723` | Scaffold Compose, katalog versi, Gradle Wrapper, dan diagram aktivitas. Kompilasi modul lulus di folder pengembangan; build APK dijalankan pengguna. |
| 1 | Debug USB dan navigasi | ✅ Commit `1211596`, `2538f13`, `f3cfc94` | Aturan jaringan debug, skrip pemeriksaan USB, serta empat tab dengan state yang dipulihkan. Uji APK di perangkat menyusul. |
| 1 | Akun UMKM | ✅ Commit `16e2e91`, `9d95268` | API daftar, masuk, rotasi refresh, keluar, dan profil diuji lokal pada penyimpanan memori; layar Masuk dan Daftar mengikuti PRD desain. |
| 1 | Kategori pemasukan dan pengirim | ✅ Commit `cab0366`, `1d00045`, `368b44c` | CRUDS dan pencarian nama, dengan uji isolasi akun serta penolakan lintas akun. |
| 1 | Transaksi pemasukan | ✅ Commit `05c8870`, `9f613ab` | Klien REST, daftar bertanggal, detail, editor, dan hapus. Uji transaksi dari APK belum dicatat. |
| 1 | Beranda ringkasan bulanan | ✅ Commit `d5e26f3` | Kartu total, komposisi kategori, dan pemasukan terbaru. Angka pada APK belum diperiksa. |
| 1 | UI sesuai PRD desain v1.0 | ✅ Commit `ddba0e6` | Token warna, tipografi, bentuk, serta komponen dasar. Uji TalkBack dan perangkat belum. |
| 2 | Draf OCR dan staging | ☐ Belum dikumpulkan | Kerangka kode ada pada `43b4258` dan belum dievaluasi. |
| 3 | Rekap, berkas lokal, dan demo | ☐ Belum dikumpulkan | Kerangka kode ada pada `43b4258` dan belum dievaluasi. |
| 4 | Pengumpulan fitur terpilih | ☐ Direncanakan | Cakupan ditetapkan setelah hasil sprint sebelumnya. |

Berkas `43b4258` disertakan hanya agar modul data dan navigasi tetap dapat dikompilasi; isinya milik Sprint 2 dan 3 sehingga tidak dihitung sebagai capaian Sprint 1.

## Pengembangan

Gunakan [panduan backend Express RekapTF](https://github.com/Kysohee18/RekapTF-backend/blob/main/README.md) untuk menjalankan API lokal. Dari folder `express` pada repo backend, instal dependensi dengan `npm ci` lalu jalankan `npm start` sesuai konfigurasi README backend.

Saat build APK untuk staging, isi properti Gradle `rekapApiBaseUrl` dengan URL HTTPS staging dan `rekapGoogleClientId` dengan Web OAuth Client ID yang sesuai dengan konfigurasi backend. Simpan konfigurasi lokal di luar Git. Pastikan endpoint `/health` mengembalikan `status: ok` dan `storage: postgres`.

### Catatan uji historis Sprint 1

1. Buka root pengembangan di Android Studio dengan SDK Platform 37. Pengguna menjalankan Gradle Sync dan build Android; build APK tidak dijalankan oleh agent.
2. Untuk **Run dari Android Studio ke HP lewat USB**, buat `rekap-debug.local.properties` di root proyek dengan isi `rekapDebugApiBaseUrl=http://127.0.0.1:8080`, lalu jalankan Run pada varian `debug`. Berkas ini diabaikan Git. Saat kembali memakai emulator, kosongkan nilai atau hapus berkas agar debug kembali ke `http://10.0.2.2:8080`.

   Untuk build dari terminal, `-PrekapApiBaseUrl` diprioritaskan di atas konfigurasi lokal:

   ```powershell
   .\gradlew.bat :app:assembleDebug "-PrekapApiBaseUrl=http://127.0.0.1:8080"
   ```

   Jalankan [skrip debug USB](scripts/prepare-usb-debug.ps1) dari root saat APK dan perangkat siap. Skrip memeriksa kesehatan API lokal dan pemetaan port ADB.
3. Daftar akun sintetis A dan periksa pesan saat konfirmasi kata sandi berbeda. Tambah kategori dan pengirim penanda A, catat satu transaksi pemasukan, lalu buka detail serta edit nilainya. Keluar, buat akun sintetis B dengan penandanya sendiri, dan pastikan setiap akun hanya melihat data miliknya.
4. Uji cari dan filter pada daftar kategori serta pelanggan, lalu coba hapus kategori atau pengirim yang masih dipakai transaksi: penghapusan harus ditolak dengan pesan yang jelas.
5. Putar perangkat pada layar Beranda, daftar transaksi, dan formulir; state isian dan posisi daftar harus bertahan. Jalankan TalkBack pada tombol utama dan pastikan setiap aksi terbaca dari labelnya.

### Rencana uji Sprint 2 dan 3

Untuk APK saat ini, cocokkan hasil setiap skenario dengan uji penerimaan SRS v0.17:

1. Pilih gambar bukti sintetis dari folder pengembangan (`docs/fixtures/`), baca pemberitahuan pemrosesan, lalu buat draf. Gambar belum disertakan di repo agar pengumpulan hanya memuat berkas Sprint 1.
2. Periksa rekap rentang tanggal draf sebelum konfirmasi, lalu pastikan konfirmasi hanya menambah satu transaksi. Uji penolakan hapus transaksi yang masih merujuk kategori atau pengirim.
3. Coba rekap harian, mingguan, bulanan, dan rentang pilihan; simpan filter bernama, lalu buka dan hapus filter tersebut.
4. Pada sumber pengembangan aktif, simpan laporan PDF, buka kembali, dan cocokkan total dengan rekap saat ekspor dimulai. Uji pembacaan snapshot JSON lama tanpa perubahan riwayat.
5. Catat varian dan ukuran APK, perangkat, waktu OCR lokal, waktu hingga draf, puncak memori, serta ketepatan nominal dan tanggal di [log kerja](log-kerja.md).
