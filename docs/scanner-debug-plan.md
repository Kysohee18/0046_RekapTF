# Rancangan opsi debug: ML Kit Document Scanner

Status: rancangan, belum diimplementasikan. Tidak ada perubahan Gradle, kode, atau
manifest pada putaran ini. Jalur galeri yang sekarang tetap menjadi jalur utama.
Dependensi SDK belum ditambahkan: tunggu hasil sampel 1 dari galeri di HP lebih dulu,
apa pun hasilnya.

## Gerbang keputusan sebelum menambah SDK

1. Uji `uji-transfer-livin-1.jpg` dari galeri pada APK debug, lalu catat judul pratinjau
   dan satu baris `RekapTF-Evidence`.
2. Bila galeri sudah **menerima** sampel 1, temuan OCR untuk sampel itu ditutup dan
   percobaan scanner tidak dilanjutkan. Tidak ada penambahan SDK.
3. Bila sampel 1 masih **ditolak**, pakai penanda boolean untuk memilih langkah berikut:
   - `merek=false` atau `berhasil=false` dengan penanda QRIS false dan
     `judulTransferRupiah=true`: perbaiki filter/aturan pengenal lebih dulu, bukan scanner.
   - penanda QRIS true pada pratinjau berjudul Transfer Rupiah: telusuri kecocokan gambar
     yang dipilih, ditampilkan, dan dipindai lebih dulu. Scanner tidak dipakai untuk kasus
     ini karena tidak mengubah pengenal teks.
   - `judulTransferRupiah=false`: gambar yang dipindai bukan template transfer, sehingga
     menambah scanner belum relevan.
4. Hanya bila butir 1–3 selesai dan percobaan tetap diinginkan, dependensi SDK dipasang
   sebagai `debugImplementation` dan perbandingan galeri dengan scanner dijalankan.

## Mengapa scanner tidak menjawab masalah saat ini

Penolakan QR Bayar sudah lulus di HP, dan aturan pengenal tidak diubah. Setelah JPEG
diperoleh, jalur yang berjalan tetap sama: satu pemindaian ML Kit Latin, lalu
`relevantEvidenceText`. Scanner hanya mengganti cara memperoleh JPEG (kamera/SCAN SDK),
bukan pengenal teks atau filter. Karena itu:

- Bila sampel transfer dari galeri memunculkan penanda QRIS, hasilnya tidak berubah
  hanya karena gambar diambil lewat scanner.
- Uji yang menentukan lebih dulu: pilih `uji-transfer-livin-1.jpg` langsung dari galeri,
  lalu cocokkan judul pratinjau dengan satu baris `RekapTF-Evidence`. Bila
  `judulTransferRupiah=true` muncul bersama `qrBayar`/`pembayaranQr`/`referensiQris`,
  penanda berasal dari gambar yang sama (jalur pratinjau dan pemindaian memakai satu URI
  sumber), bukan dari gambar lain.
- Teks OCR lokal sampel 1 tidak memuat token QRIS. Jadi token QRIS pada pemindaian
  sampel 1 berarti teks hasil ML Kit berbeda, atau gambar yang dipilih adalah sampel QR.

## Rencana teknis (diterapkan hanya setelah gerbang keputusan di atas terpenuhi)

1. `gradle/libs.versions.toml`

   ```toml
   [versions]
   mlkitDocumentScanner = "16.0.0"

   [libraries]
   mlkit-document-scanner = { module = "com.google.android.gms:play-services-mlkit-document-scanner", version.ref = "mlkitDocumentScanner" }
   ```

2. `app/build.gradle.kts`: `implementation(libs.mlkit.document.scanner)` khusus varian
   debug (`debugImplementation`) selama percobaan, agar rilis tidak berubah.

3. Opsi pemindai:

   ```kotlin
   val options = GmsDocumentScannerOptions.Builder()
       .setGalleryImportAllowed(true)
       .setPageLimit(1)
       .setResultFormats(GmsDocumentScannerOptions.RESULT_FORMAT_JPEG)
       .setScannerMode(GmsDocumentScannerOptions.SCANNER_MODE_BASE)
       .build()
   ```

4. Peluncur Compose: `rememberLauncherForActivityResult(StartIntentSenderForResult())`,
   `IntentSender` dari `GmsDocumentScanning.getClient(options).getStartScanIntent(activity)`
   (Task di-await), diluncurkan lewat `IntentSenderRequest.Builder(intentSender).build()`.

5. Hasil sukses: `GmsDocumentScanningResult.fromActivityResultIntent(result.data)` lalu
   `result.pages.firstOrNull()?.imageUri` (satu halaman). URI itu dimasukkan ke state
   `selected` yang sudah ada, sehingga pratinjau dan `reader.extract` tetap memakai satu
   jalur: `EvidenceScreen.kt:81-82` (pilih), `:88`/`:102` (pratinjau), `:220` (pindai).

6. Cadangan galeri: `PickVisualMedia` tidak dihapus. Bila pemindaian batal, hasil kosong,
   Play Services tidak tersedia, atau unduhan komponen gagal, pengguna kembali ke galeri.
   Tidak ada izin `CAMERA` tambahan; UI pemindai disediakan Play Services.

7. Gerbang rilis: opsi ini debug-only sampai cakupan kamera diputuskan.

## Cakupan kamera terhadap SRS dan ketentuan PAM

- `rules.md:9`: "Pengeluaran, kamera langsung, integrasi bank langsung, dan bukti dari
  aplikasi pembayaran lain berada di luar cakupan rilis awal." Layar SDK mode BASE
  menampilkan tangkapan kamera, jadi pemakaiannya di rilis memperluas cakupan SRS v0.4.
- Karena itu scanner hanya boleh menjadi percobaan debug sampai pengguna memutuskan
  perluasan cakupan. Tanpa keputusan itu, rilis tetap memakai galeri saja.

## Persyaratan perangkat dan unduhan

- minSdk 24 memenuhi syarat API 21.
- RAM perangkat minimal 1,7 GB.
- Komponen Play Services dapat diunduh pada pemakaian pertama (perkiraan tambahan
  unduhan aplikasi sekitar 300 KB); perangkat tanpa Play Services memakai galeri.

## Protokol percobaan (hanya setelah sampel 1 ditolak dan gerbang keputusan selesai)

Sampel: `uji-transfer-livin-1.jpg`, satu kali lewat galeri dan satu kali lewat scanner.

Catat hanya nilai yang tidak memuat data pribadi:

- Boolean penanda: `merek`, `berhasil`, `labelTransfer`, `qrBayar`, `pembayaranQr`,
  `referensiQris`, `judulTransferRupiah`.
- `nominalTerisi`, `tanggalTerisi` (bukan nilainya).
- Waktu proses `extract` (ms) dan ukuran piksel/berkas JPEG.
- Dimensi keluaran scanner dibanding JPEG asli.

Jangan simpan URI, gambar, teks OCR, nominal, rekening, atau referensi di Git maupun
laporan. Simpan salinan gambar hanya di perangkat/lokal.

Kriteria keputusan: scanner dipakai hanya bila keterbacaan meningkat bermakna pada sampel
uji tanpa menambah waktu proses berlebihan; bila hasilnya setara, jalur galeri tetap
satu-satunya jalur.

## Rollback

Matikan flag debug dan hapus `debugImplementation`; jalur galeri, `EvidenceReader`,
`EvidenceText`, dan filter tidak berubah sehingga tidak ada migrasi data.
