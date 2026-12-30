# Peta Kerja Stitch: Rekap

Status: **INSPEKSI / PETA KERJA — BELUM ADA IMPLEMENTASI**. Dokumen ini memetakan frame Stitch Rekap ke state Compose yang sudah ada, mencatat komponen bersama, data yang belum tersedia, dan urutan irisan kerja. Tidak ada source Rekap yang diubah pada tahap ini.

- Tanggal: 14 Desember 2026.
- Worktree: `D:\KULIAH\semester-5\pam\TUBES\rekap-utama`.
- Branch: `develop-rekaptf`; HEAD `da4aa37`.
- Acuan frame: `jetpack-design/RekapTF_Builder_Handoff/design/stitch/rekap_*/code.html`.
- Pemetaan resmi: `jetpack-design/RekapTF_Builder_Handoff/design/SCREEN_MAPPING.md` baris `rekap_*`.
- SRS v0.17 dan backend server terkunci. Perubahan nanti hanya UI Compose/resource.
- Filter dompet tetap menjadi blokir data, bukan alasan membuat kontrol mati.

## 1. Anatomi Rekap yang ada sekarang

| Bagian | Implementasi sekarang | Lokasi |
|---|---|---|
| Header | `ScreenBar` dengan tombol **Kembali** dan label `RekapTF`; judul `Rekap pemasukan` | `ui/recap/RecapScreens.kt:247-258` |
| Pemilih periode | Empat `FilterChip` (`Harian`, `Mingguan`, `Bulanan`, `Rentang tanggal`) + `Tanggal acuan` atau dua field tanggal untuk rentang khusus | `RangeFields`, `RecapScreens.kt:664-712` |
| Aksi terapkan | Tombol `Tampilkan rekap`; mengganti chip/tanggal belum memuat ulang sampai tombol ditekan | `RecapScreens.kt:277-284` |
| Ringkasan | `HeroSummary`: total, jumlah transaksi, periode | `RecapScreens.kt:350-369`; komponen `DesignComponents.kt:153-253` |
| Daftar | `SectionHeader("Transaksi yang dihitung")` + `IncomeCard` per transaksi | `RecapScreens.kt:366-380`; `IncomeScreens.kt:159-179` |
| Kosong | `EmptyState(work_empty_recap)` tanpa body/aksi | `RecapScreens.kt:363-365` |
| Loading | `WorkFeedback` menampilkan `LinearProgressIndicator` | `WorkComponents.kt:43-52`; `Components.kt:165-168` |
| Error | Teks error + tombol `Coba lagi` | `WorkComponents.kt:43-52` |
| Auto-refresh | `ledgerRevision` memicu `refresh()` diam-diam setelah transaksi berubah | `RecapScreens.kt:187-217` |
| Ekspor PDF | `PrimaryAction` memakai system document picker; tanpa preview PDF | `RecapScreens.kt:297-317` |
| Rekap tersimpan | Daftar sederhana + editor nama/periode/rentang; buka, ubah, hapus | `SavedRecapListRoute` `:445-526`; `SavedRecapEditorRoute` `:530-662` |
| Snapshot JSON | Layar baca-saja terpisah | `SnapshotRoute` `:383-443` |
| Header akun/usaha | Belum dipakai Rekap; provider `LocalWorkAccountHeader` saat ini hanya membungkus Draf/Transaksi | `navigation/WorkNavigation.kt:96-114`, pemanggilan Rekap `:151-176` |

Data yang tersedia di `Recap` hanya `range`, `total`, `count`, `items` (`IncomeModels.kt:119-123`). `Income` berisi `id`, `amount`, `paidOn`, `payerName`, `reference`, `note`, `source`, `status`, `categoryId`, `payerId`; **tidak ada wallet, nama kategori, atau judul dokumen** (`IncomeModels.kt:40-50`). `SavedRecap` hanya menyimpan `name`, `period`, `range` (`:105-117`).

## 2. Peta frame → state → selisih/blokir

| Frame | State yang tersedia | Komponen sekarang | Selisih / blokir |
|---|---|---|---|
| `rekap_harian` | `Period.DAY`; `Recap` harian | `RecapRoute` + `RangeFields` + `HeroSummary` + `IncomeCard` | Header belum memakai nama usaha/tile; belum ada tab segmen, chip dompet, breakdown dompet, grafik harian, grup tanggal, badge sumber, aksi bawah |
| `rekap_mingguan` | `Period.WEEK` | Sama | Sama; label ringkasan belum “Minggu ke-1” |
| `rekap_bulanan` | `Period.MONTH` (default) | Sama | Sama; default aplikasi sudah bulanan, tetapi kontrol dan tampilan berbeda |
| `rekap_rentang_khusus` | `Period.CUSTOM` + dua field tanggal | `RangeFields` mode `CUSTOM` | Dialog tanggal Material, bukan pemilih rentang khusus ala Stitch; label “Rentang tanggal” vs “Rentang khusus” |
| `rekap_pilih_tanggal` | Tanggal acuan `Period.DAY` | `DatePickerField` | Dialog Material, bukan kalender inline dengan header bulan dan tombol Batal/Terapkan |
| `rekap_pilih_minggu` | `Period.WEEK.range(anchor)` | `DatePickerField` | Belum ada daftar minggu (minggu ini/lalu + jumlah transaksi) |
| `rekap_pilih_bulan` | `Period.MONTH.range(anchor)` | `DatePickerField` | Belum ada grid bulan/tahun |
| `rekap_pilih_dompet` | — | — | **TERBLOKIR**: `Income`/`Recap` tidak menyimpan wallet; backend terkunci |
| `rekap_rekening_usaha` | — | — | **TERBLOKIR** karena alasan yang sama (rekap per dompet) |
| `rekap_kosong` | `Recap.items` kosong | `EmptyState` judul saja | Copy, body periode/dompet, ikon, dan aksi “Lihat bulan aktif” belum ada; dompet terblokir |
| `rekap_memuat` | `state.loading` | `Progress()` linear | Stitch memakai skeleton penuh; header tetap tampil |
| `rekap_gagal_memuat` | `state.error != null` | Teks error + `Coba lagi` | Belum berbentuk kartu error dengan ikon/copy khusus |
| `rekap_setelah_perubahan_transaksi` | `ledgerRevision` berubah; `refresh()` | Refresh diam-diam | Belum ada banner “Rekap diperbarui otomatis…”; data sudah dihitung ulang |
| `rekap_simpan_filter` | `SavedRecap` + periode/rentang aktif | Navigasi ke daftar tersimpan lalu form tambah | Belum ada dialog simpan langsung dari Rekap dengan filter terisi; field dompet terblokir |
| `rekap_tersimpan_daftar` | `List<SavedRecap>` | `SavedRecapListRoute` | Baris belum punya chevron/edit/hapus per baris; belum ada jumlah filter; dompet tidak ada |
| `rekap_tersimpan_kosong` | Daftar kosong | `Text(work_recap_empty)` | Belum ada ikon/body/aksi “Kembali ke Rekap” |
| `rekap_tersimpan_pencarian_kosong` | Query tanpa hasil | `Text(search_empty)` | Belum ada ikon, copy kata kunci, dan aksi reset pencarian |
| `rekap_tersimpan_ubah_filter` | `SavedRecapEditorRoute` | Form nama + `RangeFields` | Field dompet terblokir; tombol Batal/Simpan perubahan belum disusun seperti frame |
| `rekap_tersimpan_konfirmasi_hapus` | `DeleteConfirmation` | Dialog generik | Copy khusus nama filter dan penjelasan “transaksi/PDF tidak terhapus” belum ada |
| `rekap_tersimpan_gagal_menyimpan` | `state.error` | `WorkFeedback` inline | Belum ada dialog “Tutup / Coba lagi” |

Frame `ekspor_pdf_pratinjau`, `ekspor_pdf_menyimpan`, `ekspor_pdf_berhasil`, `ekspor_pdf_gagal_menyimpan`, dan `ekspor_pdf_data_berubah` adalah irisan ekspor terpisah. Ekspor PDF yang ada sekarang memakai system picker tanpa preview; jangan dicampur ke irisan Rekap dasar tanpa keputusan.

## 3. Komponen bersama

| Komponen | Lokasi | Dipakai | Catatan untuk Rekap |
|---|---|---|---|
| `HeroSummary` | `DesignComponents.kt:153-253` | Beranda, Rekap | Jangan ubah bentuk default tanpa memeriksa Beranda; varian Rekap sebaiknya aditif/lokal |
| `IncomeCard` | `IncomeScreens.kt:159-179` | Beranda, Rekap | Transaksi baru sudah memakai baris sendiri; mengubah `IncomeCard` akan menyentuh Beranda |
| `RangeFields` | `RecapScreens.kt:664-712` | Rekap, editor rekap tersimpan | Aman diperluas, tetapi editor ikut berubah; uji kedua jalur |
| `ScreenBar`, `PageTitle` | `DesignComponents.kt:51-64`; `Components.kt:57` | Banyak layar | Header Rekap perlu bentuk baru; jangan mengubah kontrak layar lain |
| `EmptyState` | `DesignComponents.kt:275-288` | Banyak layar | Sudah mendukung body/aksi; tinggal diisi |
| `WorkFeedback`, `Progress` | `WorkComponents.kt:43-52`; `Components.kt:165-168` | Banyak layar | Skeleton/error card Rekap sebaiknya lokal agar layar lain tidak berubah |
| `SectionHeader`, `ActionRow`, `InfoPanel` | `DesignComponents.kt` | Banyak layar | Bisa dipakai ulang |
| `DatePickerField` | `ui/components` | Rekap, form lain | Dialog Material; pemilih minggu/bulan khusus perlu komponen baru |
| `LocalWorkAccountHeader` | `WorkNavigation.kt:96-114` | Draf, Transaksi | Belum membungkus Rekap; perluasan hanya di sekitar `RecapRoute` dan harus memelihara reverse I7 |
| `RootTabs`, `AddIncomeSheet` | `AppNavigation.kt:315-368`, `:393+` | Semua tab | Aksi “Tambah pemasukan” di frame bisa memakai sheet global; jangan duplikasi alur |

## 4. Data dan format

| Elemen frame | Sumber data | Status |
|---|---|---|
| Total, jumlah, rentang, daftar transaksi | `Recap.total/count/range/items` | Tersedia |
| Grafik pemasukan per hari | Group `items` by `paidOn`, sum `amount` | Bisa dihitung di UI; tidak perlu backend |
| Judul baris (“Penjualan produk”) | `Income.note` → `payerName` → label sumber | Tersedia dengan fallback; judul dokumen tidak ada |
| Subtitle baris (dompet) | — | **TERBLOKIR**; tidak ada wallet |
| Badge sumber (“Dari bukti”, “Manual”) | `Income.source` | Tersedia |
| Breakdown per dompet | — | **TERBLOKIR** |
| Nama kategori | `categoryId` saja; direktori kategori terpisah | Tidak dimuat di payload; lookup direktori mungkin, tetapi bukan data baris rekap dan menambah request |
| Nama usaha/akun | `AccountViewModel.state.businessName` | Tersedia; provider belum dipasang di Rekap |
| Filter tersimpan | `SavedRecap.name/period/range` | Tersedia; field dompet tidak ada |
| Format “Rp1.250.000” / “Rp200 rb” | `money()` bersama | Selisih format; `money()` memakai “Rp ” dan tidak kompak; ubah formatter bersama berisiko ke layar lain |
| Font/ikon Stitch | Roboto Flex/Material Symbols | Belum menjadi aset lokal; masih tipografi tema dan glyph `Canvas` |

## 5. Irisan kerja yang diusulkan

Tahap ini hanya peta. Urutan di bawah menjaga agar I7/FIX1 tidak tersentuh dan setiap irisan dapat diuji sendiri.

| Irisan | Isi | Berkas utama | Kriteria lulus |
|---|---|---|---|
| R1 | Header Rekap: tile receipt, nama usaha, ikon akun; hilangkan ketergantungan tombol Kembali pada tab root | `ui/recap/RecapScreens.kt`, `navigation/WorkNavigation.kt` | Header tampil di semua frame Rekap; nama usaha dari akun aktif; tidak ada kontrol mati; reverse I7/delta tetap exit `0` |
| R2 | Kontrol periode: tab Harian/Mingguan/Bulanan/Rentang khusus, chip periode, picker tanggal/minggu/bulan; pilihan sementara vs diterapkan | `RecapScreens.kt`, resource string baru | Ganti pilihan tidak memuat ulang; Terapkan memuat ulang satu kali; rentang tidak valid tidak bisa diterapkan |
| R3 | Ringkasan + grafik harian: total/jumlah/periode, breakdown dompet dihilangkan, bar per hari dari `items` | `RecapScreens.kt`, komponen lokal | Total/jumlah sama dengan Transaksi pada rentang yang sama; jumlah bar = total; tanpa nominal contoh |
| R4 | Daftar rincian: grup tanggal, baris judul/subtitle sumber/nominal, buka detail, Back | `RecapScreens.kt` (baris lokal) | Jumlah baris = `recap.count`; buka detail dan Back mempertahankan filter; Beranda tidak berubah |
| R5 | State: skeleton, error card, empty dengan aksi bulan aktif, banner auto-refresh | `RecapScreens.kt`, string | Loading/error/retry/empty/auto-refresh teramati; tidak ada request ganda |
| R6 | Rekap tersimpan: dialog simpan filter terisi, daftar dengan edit/hapus, pencarian, empty/search-empty, konfirmasi hapus, gagal simpan | `RecapScreens.kt`, string | CRUD nama/periode/rentang berfungsi; field dompet tidak dibuat; error dan konfirmasi sesuai |
| R7 | Dompet | — | **DITAHAN** sampai model data/backend tersedia; jangan membuat chip, sheet, breakdown, atau filter dompet |
| R8 | Ekspor PDF/preview | — | Di luar irisan Rekap dasar; ekspor PDF yang ada dipertahankan, preview menunggu keputusan |

Urutan aman: **R1 → R2 → R3 → R4 → R5 → R6**. R3 dan R4 boleh dikerjakan setelah R1/R2 jika kepemilikan berkas dipisah dengan jelas. R7 ditahan. R8 terpisah.

## 6. Batas dan risiko

1. **Dompet** memblokir `rekap_pilih_dompet`, `rekap_rekening_usaha`, chip/breakdown dompet, subtitle baris, dan field dompet pada filter tersimpan. Jangan membuat kontrol yang tidak punya data.
2. **Nama kategori/judul dokumen** tidak ada di payload rekap. Judul baris memakai `note`/`payerName`; jangan mengarang data.
3. **Header bersama** menyentuh `WorkNavigation.kt` yang juga memuat konteks hunk I7. Perluas provider hanya di sekitar `RecapRoute` dan verifikasi `git apply --check -R` delta/I7 setelah patch Rekap.
4. **Komponen bersama** `HeroSummary` dan `IncomeCard` dipakai Beranda. Perubahan Rekap harus aditif atau lokal agar tidak meregresi Beranda.
5. **Format uang, font, dan ikon** tetap selisih yang diketahui; jangan klaim 100% Stitch sebelum ada bukti APK per frame.
6. **Belum ada APK Rekap baru**; seluruh state runtime dan perbandingan visual belum diuji.
7. **Ekspor PDF** yang ada memakai system picker; frame preview bukan bagian dari peta dasar ini.

## 7. Rencana QA Rekap setelah APK

1. Bandingkan `rekap_harian`, `rekap_mingguan`, `rekap_bulanan`, `rekap_rentang_khusus` dengan screenshot ukuran setara; catat header, tab, chip, ringkasan, grafik, daftar, dan aksi.
2. Uji picker tanggal/minggu/bulan: pilihan sementara, Batal, Terapkan, dan kembali ke filter aktif.
3. Uji total/jumlah/daftar terhadap Transaksi pada rentang yang sama; pastikan tidak ada nominal contoh.
4. Uji kosong, loading, error/retry, dan banner setelah catat/hapus transaksi.
5. Uji rekap tersimpan: simpan, buka, ubah, hapus, cari, empty, search-empty, gagal simpan.
6. Uji 360 dp, font 1.3, rotasi, TalkBack, dan buka detail/Back.
7. Regresi Beranda dan Transaksi; pastikan provider header dan komponen bersama tidak mengubah layar lain.
