# RTF-D17 · OCR, ikon dan navigasi

28 Desember 2026 · **PARTIAL**

APK debug Azure staging dengan OCR lokal aktif, 65.611.484 byte. Pemasangan pembaruan pada M1906G7G berhasil. SHA-256 berkas dan paket terpasang sama, `F1FCEEB361E2B8EA3FF7437BA5BAF6BEFA56B2CE0094FFA2E565B46A17C0BB58`. Tes JVM lulus 23/23 untuk pembacaan bukti dan 4/4 untuk akun Google.

## Pembacaan bukti

Pengujian terpisah di emulator API 37 menggunakan ML Kit dan komponen aplikasi dengan layanan simulasi tanpa izin internet. Tidak ada gambar pengguna yang dikirim ke AI dalam pengujian ini.

| Masukan | Hasil yang diamati |
|---|---|
| [Livin’ QR Bayar](qa-preview/rtf-d17-qris-lokal.png) | QR Bayar dan referensi QRIS menunjukkan pembayaran. Total Rp5.000 pada 6 November 2026 tidak dicatat sebagai pemasukan. Tidak ada draf. |
| [Transfer sintetis](qa-preview/rtf-d17-transfer-sintetis.png) | Hanya jalur terstruktur dipanggil. Tidak ada unggahan gambar atau potongan. |
| [Gambar tanpa teks](qa-preview/rtf-d17-empty-lokal.png) | [Pilihan jenis](qa-preview/rtf-d17-pilih-jenis.png) wajib sebelum melanjutkan. Setelah [memilih struk](qa-preview/rtf-d17-jenis-struk.png), satu [unggahan simulasi](qa-preview/rtf-d17-mock-result.png) sebesar 6.608 byte. |

Untuk bukti parsial, klien mengambil potongan hanya bila lokasi bidang jelas. Respons potongan memakai nama bidang dan nilai, misalnya `{"field":"amount","value":125000}`. Nilai perlu cocok dengan bidang yang diminta. Endpoint gambar penuh menerima gambar saja. Pilihan jenis merupakan konfirmasi lokal. Draf tetap perlu ditinjau.

## Navigasi

Dua belas ketukan tab berurutan dengan sela sekitar 360 ms pada emulator 1080 × 2400 menggunakan SwiftShader, bilah aplikasi asli dan konten halaman sederhana. Hasil pengukuran ulang setelah pemanasan dengan gfxinfo untuk [navigasi tab](qa-preview/rtf-d17-tabs-end.png) dan [Rekap](qa-preview/rtf-d17-tab-rekap.png).

| Pengukuran | Frame terlambat | Persentil ke-95 |
|---|---|---|
| Sebelum optimasi | 105/207 (50,72%) | 150 ms |
| Setelah optimasi | 80/248 (32,26%) | 117 ms |

Masih ada jeda. Hasil emulator belum menggambarkan layar penuh pada HP kelas rendah. Pengujian DeepSeek langsung, biaya token, akurasi potongan di layanan nyata, batch menyeluruh, sesi Azure dan peninjauan independen belum dilakukan untuk versi ini.
