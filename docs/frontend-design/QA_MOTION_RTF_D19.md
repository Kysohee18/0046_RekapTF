# RTF-D19 · Navigasi sesudah masuk

28 Desember 2026 · M1906G7G, Android 13, 1080 × 2340, 60 Hz. Aplikasi debug RekapTF, Azure staging. SHA-256 APK terpasang 272A2BD2F6932CABA12A2EC537A9C8EBEE132AFE6A645587ACF89EE79954C038. Build debug dan 27 tes unit lulus.

Setelah pemanasan, setiap putaran mengulang Beranda → Draf → Transaksi → Rekap → Beranda tiga kali. Perintah input ADB diberi jeda 600 ms atau 50 ms ditambah waktu eksekusi. gfxinfo direset sebelum setiap putaran, dibaca 900 ms setelah loop. Angka mencakup pemuatan data. Kriteria Android untuk frame terlambat dan ambang 16,67 ms berbeda.

| Versi | Jeda | Frame terlambat | P50 | P95 |
|---|---|---|---|---|
| Awal | 600 ms | 27/488 (5,53%) | 12 ms | 31 ms |
| Awal | 50 ms | 15/139 (10,79%) | 12 ms | 81 ms |
| Indikator bersama dan pembaruan terbatas pada bilah | 600 ms | 27/503 dan 28/477 | 13 ms | 53 dan 44 ms |
| Ditambah pemuatan saat layar aktif | 600 ms | 26/506 dan 26/500 | 12 dan 13 ms | 46 dan 53 ms |
| Ditambah pemuatan saat layar aktif | 50 ms | 5/135 | 12 ms | 61 ms |
| Percobaan tanpa geser di HP ini | 600 ms | 26/490 dan 26/488 | 12 ms | 46 dan 57 ms |
| Percobaan tanpa geser di HP ini | 50 ms | 13/125 | 12 ms | 61 ms |
| Kembali ke geser dan pudar, APK terakhir | 600 ms | 23/483 (4,76%) | 13 ms | 42 ms |
| APK terakhir | 50 ms | 13/124 (10,48%) | 12 ms | 81 ms |

Status **belum lulus**. Hasil antarputaran bervariasi dan P95 normal memburuk dari 31 ke 42 ms. Pada APK terakhir, Android mencatat 22 kejadian UI thread lambat pada putaran biasa, GPU P95 5 ms. Sampel framestats terpisah menunjukkan satu fase tata letak Rekap 138 ms. Satu percobaan kompilasi ART speed pada APK awal menghasilkan status verify. Hasil di atas berasal dari build debug. Pengukuran ini hanya mencakup navigasi tab. Pengujian akhir menunggu izin.
