# RekapTF — Android

**Rilis Android 0.1.0** · [Unduh APK](https://github.com/Kysohee18/0046_RekapTF/releases/download/v0.1.0-rc3/RekapTF-0.1.0-rc3.apk) · [Catatan rilis dan SHA-256](https://github.com/Kysohee18/0046_RekapTF/releases/tag/v0.1.0-rc3) · [Cara berkontribusi](#kontribusi)

Dari struk ke laporan pemasukan UMKM. Pilih bukti, periksa nominal dan tanggal, lalu konfirmasi transaksi. Lihat pemasukan tiap dompet di Beranda dan ekspor rekap periode pilihan ke PDF.

> **Sebelum mencoba** — APK memakai Azure staging dan sertifikat debug. Gunakan akun dan bukti sintetis. Login publik dan QA akhir masih menunggu verifikasi.

## Menuju rilis open source

Kode Android tersedia untuk ditinjau. Laporkan masalah melalui [GitHub Issues](https://github.com/Kysohee18/0046_RekapTF/issues) dengan versi Android, langkah reproduksi, dan hasil yang diharapkan. Hindari data keuangan pribadi, token, atau bukti asli.

Lisensi kode aplikasi belum ditetapkan. Lisensi Roboto Flex hanya berlaku untuk font tersebut.

## Tentang RekapTF

RekapTF membantu pelaku UMKM mencatat pemasukan, membuat draf transaksi dari bukti, dan melihat rekap per periode. Aplikasi Android menggunakan Kotlin dan Jetpack Compose. Perilaku yang didokumentasikan mengacu pada SRS RekapTF v0.17; status implementasi dan uji dicatat terpisah.

[Repositori backend Express](https://github.com/Kysohee18/RekapTF-backend) · [Rencana sprint Desember 2026](docs/sprint-desember-2026.md)

## Cakupan

- Masuk dengan Google; akun lama dapat ditautkan setelah verifikasi kepemilikan.
- Catat pemasukan secara manual atau buat draf dari struk dan bukti transfer Livin’ by Mandiri.
- Tinjau dan koreksi draf sebelum menyimpannya sebagai transaksi.
- Kelola transaksi, kategori, dan rekap per periode; simpan atau buka berkas rekap.
- Alur bukti mengikuti SRS: ML Kit membaca gambar di perangkat; DeepSeek digunakan hanya untuk informasi yang belum terbaca atau saat pengguna memilih pembacaan AI untuk bukti yang tidak dapat dipetakan.

## Teknologi

Kotlin, Jetpack Compose, Navigation Compose, ViewModel, Android Gradle Plugin, dan ML Kit Text Recognition. Buka proyek di Android Studio dengan Android SDK Platform 37; minimum Android API 24 dan target API 36.

## Mulai cepat

1. Buka root proyek di Android Studio dan tunggu Gradle Sync.
2. Jalankan backend Express dari [repositori backend](https://github.com/Kysohee18/RekapTF-backend) mengikuti petunjuk README di repositori tersebut. Mode demo memakai `127.0.0.1:8080`.
3. Untuk emulator, URL API debug bawaan adalah `http://10.0.2.2:8080`. Untuk perangkat USB, siapkan `rekap-debug.local.properties` dengan `rekapDebugApiBaseUrl=http://127.0.0.1:8080`; berkas ini tidak dilacak Git. Jalankan [skrip debug USB](scripts/prepare-usb-debug.ps1) untuk memeriksa API lokal dan memasang pemetaan port ADB (`adb reverse`).
4. Jalankan varian `debug` pada emulator atau perangkat. Untuk build lewat terminal:

   ```powershell
   .\gradlew.bat :app:assembleDebug "-PrekapApiBaseUrl=http://127.0.0.1:8080"
   ```

Untuk staging/release, isi `rekapApiBaseUrl` dengan URL HTTPS dan `rekapGoogleClientId` dengan Web OAuth Client ID yang sesuai konfigurasi backend. Simpan nilai lokal di luar Git.

## Pengujian

Jalankan tes unit dan pemeriksaan Android dari root proyek:

```powershell
.\gradlew.bat :app:testDebugUnitTest
.\gradlew.bat :app:assembleDebug :app:lintDebug
```

Pengujian perangkat staging perlu mencakup login Google dan isolasi dua akun, pencatatan manual, pembuatan serta koreksi draf, konfirmasi idempoten, pencarian dan perubahan transaksi, filter rekap, ekspor/buka PDF dan snapshot JSON, serta kondisi jaringan gagal.

Untuk OCR, uji bukti yang terbaca penuh (tanpa AI), crop bidang yang belum terbaca, crop kosong/gagal, tombol permintaan pembacaan AI untuk gambar yang tidak terpetakan, bukti di luar cakupan, batch gambar, dan kegagalan jaringan. Pastikan nilai lokal valid tidak tertimpa. Gunakan gambar sintetis di [`docs/fixtures/`](docs/fixtures/) dan catat hasil perangkat pada [log kerja](log-kerja.md).

## Dokumentasi

| Kebutuhan | Rujukan |
|---|---|
| Konfigurasi dan kontrak API | [Repositori backend](https://github.com/Kysohee18/RekapTF-backend) |
| Rencana sprint | [Sprint Desember 2026](docs/sprint-desember-2026.md) |
| Progres mingguan | [Indeks sprint dan ringkasan mingguan](docs/reports/sprints/README.md) |
| Progres harian | [Log progres harian](docs/reports/progress/PROGRESS_DAILY.md) |
| Catatan pengujian perangkat | [Panduan uji perangkat](docs/device-test-a9d1888.md) |
| Gambar uji OCR | [`docs/fixtures/`](docs/fixtures/) |
| Aturan kerja dan pengujian | [rules.md](rules.md) · [log-kerja.md](log-kerja.md) |

## Progres dan sprint

Status sprint diperbarui pada [Sprint Backlog Desember 2026](docs/sprint-desember-2026.md). Catatan implementasi dan bukti uji harian berada di [log kerja](log-kerja.md). Status kode yang belum diuji pada perangkat tidak dianggap sebagai hasil uji perangkat.

## Kontribusi

Ikuti [aturan repository](rules.md), pertahankan perubahan yang sudah ada, dan catat hasil pemeriksaan yang benar-benar dijalankan. Perubahan Android/Jetpack Compose dipecah menjadi commit kecil berdasarkan fungsi.
