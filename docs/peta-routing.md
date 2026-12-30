# Peta rute RekapTF

Peta ini membedakan rute yang ditemukan di kode dan perilaku Kembali yang perlu dibuktikan dari APK. Beranda, Bukti, Transaksi, dan Rekap adalah empat tab utama.

| Layar | Rute | Masuk dari | Perilaku Kembali yang diharapkan |
|---|---|---|---|
| Masuk | `sign-in` | Aplikasi tanpa sesi, keluar, atau sesi habis | Ikuti perilaku sistem pada akar grafik autentikasi. |
| Daftar UMKM | `register` | Masuk | Kembali ke Masuk dengan `popBackStack()`. |
| Beranda | `home` | Sesi berhasil atau tab Beranda | Akar grafik aplikasi. Kembali tidak membuka autentikasi lama. |
| Bukti dan pratinjau | `evidence` | Beranda atau daftar Draf | Kembali ke layar asal. Saat memproses, tangani pembatalan. Setelah draf dibuat, hilangkan layar pemrosesan yang sudah selesai. Maksimal 10 gambar diproses berurutan; hasil tiap gambar tampil dan daftar draf bisa dibuka bila hanya sebagian berhasil. |
| Draf bukti | `drafts` | Tab Bukti atau selesai memproses bukti | Dari editor, kembali ke daftar tanpa menambahkan salinan rute daftar. |
| Periksa draf | `drafts/{id}` | Daftar Draf atau hasil pemrosesan satu bukti | Kembali ke Draf, dengan konfirmasi jika ada perubahan yang belum disimpan. Konfirmasi sukses membuka detail transaksi baru. |
| Transaksi | `transactions` | Tab Transaksi, Beranda, atau konfirmasi draf | Menjadi tujuan Kembali dari detail yang dibuka lewat daftar atau setelah konfirmasi. |
| Detail dan ubah transaksi | `transactions/{id}` | Transaksi, Beranda, Rekap, atau konfirmasi draf | Mode ubah kembali ke detail setelah simpan atau setelah membuang perubahan. Detail kembali ke layar asal. Setelah hapus, keluarkan detail dan buka daftar Transaksi yang dimuat ulang. |
| Tambah pemasukan manual | `transactions/manual` | Tab Transaksi | Simpan membuka detail transaksi baru tanpa menyisakan formulir di riwayat Kembali. Kembali menanyakan konfirmasi bila nominal, tanggal, atau isian lain berubah; simpan ulang memakai identitas permintaan yang sama sehingga tidak membuat transaksi ganda. |
| Rekap | `recap` | Tab Rekap atau Beranda | Ketukan transaksi membuka detail; kembali mempertahankan pilihan periode. |
| Hasil filter tersimpan | `recap/saved-recaps/{id}` | Daftar Rekap tersimpan atau editor | Kembali ke daftar Rekap tersimpan, tanpa membuka editor yang sudah ditinggalkan. |
| Rekap tersimpan | `saved-recaps` | Rekap atau Data dan akun | Kembali ke layar asal. |
| Tambah dan ubah filter | `saved-recaps/{id}` | Rekap tersimpan, dengan `new` untuk tambah | Simpan atau hapus kembali ke daftar. Perubahan yang belum disimpan perlu keputusan pengguna sebelum keluar. |
| Snapshot lokal | `snapshot` | Rekap atau Data dan akun | Tutup kembali ke layar asal. Membuka berkas adalah operasi baca saja. |
| Data dan akun | `data-account` | Beranda | Kembali ke Beranda. Keluar membuang grafik sesi dan membuka Masuk. |
| Kategori dan pembayar | `categories`, `payers` | Data dan akun | Kembali ke Data dan akun. |
| Editor kategori atau pembayar | `categories/{recordId}`, `payers/{recordId}` | Daftar terkait, dengan `new` untuk tambah | Simpan atau hapus kembali ke daftar terkait. |

Gunakan `popBackStack()` untuk kembali ke halaman yang sudah ada. Pergantian tab memakai `launchSingleTop`, `saveState`, dan `restoreState`. Gunakan `popUpTo` saat alur selesai dan layar sebelumnya tidak lagi relevan. Verifikasi tombol Kembali di layar dan gestur Kembali sistem pada setiap alur.

## Pemilihan tanggal

Kalender Material 3 berlaku untuk tanggal draf, tanggal transaksi, periode harian, mingguan dan bulanan, serta rentang tanggal pada Rekap dan editor Rekap tersimpan. Backend tetap menerima tanggal kalender dalam format ISO `YYYY-MM-DD`. Jika pengguna membatalkan pemilih, pertahankan nilai sebelumnya.
