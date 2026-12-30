# Indeks sprint dan progres

Pembaruan per **26 Desember 2026 (WIB)**. Dokumen ini merangkum progres dari bukti yang tercatat; baris tanpa bukti tidak dianggap selesai atau lulus.

[Sprint Backlog Desember 2026](../../sprint-desember-2026.md) · [Progres harian](../progress/PROGRESS_DAILY.md) · [README Android](../../../README.md)

## Progres mingguan

| Minggu (WIB) | Fokus sprint | Progres dan bukti | Status / tindak lanjut |
|---|---|---|---|
| 1–7 Desember | Build Android terbaru, uji alur akun/transaksi/draf, dan persiapan dokumentasi. | 2 Des: RTF-D09 dicatat sebagai prasyarat OCR. 4 Des: perbaikan navigasi dan audit UX dicatat. 5 Des: format README/progres dirapikan; review menemukan fallback gambar otomatis dan tombol AI belum ada, lalu memverifikasi koreksi backlog. Rincian ada di [log harian](../progress/PROGRESS_DAILY.md) dan [RTF-D09–D11](../../sprint-desember-2026.md). SRS dikunci dan [10 pemeriksaan HTTPS Azure staging lulus](https://github.com/Kysohee18/RekapTF-backend/blob/main/testing-qa/hasil-uji-azure-staging.md). Prioritas Android: pembacaan hasil crop, UC-10 dompet, dan tombol Coba baca dengan AI. | **Berjalan, parsial.** RTF-D09 memakai SRS yang sudah dikunci sebagai acuan; RTF-D10 parsial dan belum memenuhi acceptance; RTF-D11 belum dimulai. Build APK dan uji perangkat atas perubahan terbaru belum tercatat. Tidak menyimpulkan progres pada 1, 3, 6, atau 7 Desember. |
| 8–14 Desember | Menyelesaikan item Desember 1 dan mengadakan review/retrospective. | Belum ada catatan pelaksanaan. | **Direncanakan.** Perbarui setelah ada hasil dan bukti. |
| 15–21 Desember | Item terpilih Desember 2: rekap, berkas, dan verifikasi staging bila akses siap. | Belum ada catatan pelaksanaan. | **Direncanakan.** |
| 22–28 Desember | RTF-D14 hingga RTF-D21 · Material 3 Expressive, Dark Bento Pop, OCR dan navigasi | 26–28 Desember. APK terbaru terpasang, 27 tes lulus. Formulir terbuka kembali. ML Kit diuji lokal. [Bukti harian](../progress/PROGRESS_DAILY.md) | **PARTIAL**. Integrasi AI dan kinerja perangkat kelas rendah belum diverifikasi. |
| 29–31 Desember | RTF-D22–D40 · Rekap, dompet, validasi dan pemulihan draf | 29 Desember. APK Azure F2C429DD terpasang, 38 tes unit lulus pada F2C429DD. Build bukti 0F6BC4FA belum dipasang. [Catatan harian](../progress/PROGRESS_DAILY.md) | **PARTIAL**. Uji pengguna tertunda. |

## Status sprint

| Sprint | Periode | Goal | Status |
|---|---|---|---|
| Desember 1 | 1–14 Desember | Menjalankan alur pencatatan inti dari perangkat Android sampai API dengan bukti uji yang dapat diulang. | Berjalan; acceptance per item lihat backlog dan progres harian. |
| Desember 2 | 15–28 Desember | Menyelesaikan rekap/berkas dan verifikasi integrasi yang masuk kapasitas sprint. | Berjalan. |
| Penutupan | 29–31 Desember | Menyusun hasil penyerahan dari bukti aktual. | Direncanakan. |

## Aturan pencatatan

- Satu tanggal dicatat satu kali pada log harian; tambahkan hasil baru pada baris tanggal itu.
- Gunakan status **Direncanakan**, **Dikerjakan**, **Selesai lokal**, **PASS (lingkup disebutkan)**, **PARTIAL**, **FAIL**, atau **NOT RUN**.
- Pisahkan laporan dari builder dengan verifikasi baru. Cantumkan siapa/apa yang menghasilkan bukti dan batas cakupannya.
- Setiap klaim selesai harus menyebutkan kriteria penerimaan, perintah atau skenario yang dijalankan, hasil, dan versi/commit bila tersedia.
- Jangan isi tanggal, hasil, waktu kerja, atau commit secara retrospektif tanpa sumber yang dapat diperiksa.
- Perbarui ringkasan mingguan dari catatan harian, bukan dari perkiraan persentase.
