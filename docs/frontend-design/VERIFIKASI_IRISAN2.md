# Verifikasi Preview Irisan 2

Status: **PREVIEW I2 TERSEDIA. Build dan screenshot dijalankan atas instruksi Lead. Tidak ada commit atau push.**
Tanggal: 5 Desember 2026.
Worktree: `D:\KULIAH\semester-5\pam\TUBES\rekap-utama`.
Branch: `develop-rekaptf`.
HEAD: `da4aa375ea7c3db53ad3809d24e349fe1eb2c8fc` (`da4aa37`).

## 1. Model dan effort

| Item | Nilai |
|---|---|
| Model | **DeepSeek V4.1 Flash Free** (`opencode/deepseek-v4.1-flash-free`) |
| Effort | **`max`** sesuai konfirmasi Lead; runner tidak mengekspos setelan effort, jadi tidak diklaim sebagai verifikasi runtime |
| Verifikasi effort di runner | Tidak terekspos di env/CLI sesi ini |

Model tersedia di runner (`opencode models opencode` menampilkan `opencode/deepseek-v4.1-flash-free`). Effort `max` dicatat sebagai konfigurasi yang dikonfirmasi Lead, bukan hasil pembacaan setelan runner.

## 2. APK yang tersedia

Batas perubahan tema: `RekapTheme.kt` terakhir diubah **2026-12-05 19:50:38**.

| Artefak | Waktu | Ukuran | Status |
|---|---|---:|---|
| `app/build/outputs/apk/debug/app-debug.apk` | 2026-12-05 21:23:05 | 59.303.468 byte | **I2 Outline, APK aktif**; SHA-256 `40699139055EFB8F7632940F3D38FD611CB5B05025791A338DAEE080C7E168D0` |
| APK I2 Hairline | 2026-12-05 21:11:42 | 59.303.468 byte | Build pertama; screenshot disimpan; APK tertimpa build Outline |
| `app/build/outputs/apk/debug/app-debug.apk` | 2026-12-04 17:52:03 | 58.429.667 byte | **Pre-I2**; baseline lama |
| `app/build/intermediates/apk/debug/app-debug.apk` | 2026-12-03 22:46:37 | 28.792.575 byte | **Pre-I2**; artefak lama |

Build dijalankan dari worktree Android:

```text
.\gradlew.bat :app:assembleDebug --console=plain
```

| Build | Hasil |
|---|---|
| I2 Hairline | `BUILD SUCCESSFUL in 42s`, exit 0 |
| I2 Outline | `BUILD SUCCESSFUL in 5s`, exit 0 |

APK I2 terpasang di emulator dengan `adb install -r`. Build berikutnya menimpa APK Hairline; bukti visualnya tetap tersimpan sebagai screenshot.

## 3. Perangkat, akun, dan harness

| Item | Nilai |
|---|---|
| Emulator | `Pixel_8a`, API 33 |
| ADB serial | `onhmfiqc75k7uwkv` |
| Resolusi | 1080x2340, density 440 |
| Akun Google | `shahkyputra2@gmail.com` |
| Akun uji aplikasi | **Usaha Uji** (dibuat oleh backend demo untuk sesi ini) |
| Backend | `go run .` mode demo, penyimpanan memori, `127.0.0.1:8080` |
| Jembatan emulator | `adb reverse tcp:8080 tcp:8080` |

**Catatan harness.** `HEAD` memiliki `signInWithGoogle(idToken, businessName)` dan mengirim `businessName`; working tree mengubahnya menjadi `signInWithGoogle(idToken)` tanpa field itu. Backend tetap menolak pendaftaran akun Google baru tanpa `businessName`. Untuk mencapai Beranda pada pengujian visual ini, dipakai proxy uji lokal di luar source aplikasi yang menambahkan `businessName: "Usaha Uji"` pada `/v1/auth/google` bila kosong. Proxy hanya alat uji; bukan perubahan source, bukan perbaikan produk. Setelah akun pertama dibuat, login berikutnya memakai identitas Google yang sudah tersimpan. Tidak ada token atau rahasia yang dicatat.

Temuan fungsional ini berada di luar cakupan visual I2: perubahan working tree menghilangkan `businessName` yang masih diwajibkan backend untuk akun Google baru. Perubahan pengguna dipertahankan; perbaikan perlu keputusan Lead pada irisan tersendiri.

## 4. Screenshot

Semua screenshot diambil dari APK I2 di emulator, bukan simulasi dan bukan APK lama.

| Layar | `Hairline` | `Outline` | Catatan |
|---|---|---|---|
| Masuk | `docs/frontend-design/qa-preview/i2-masuk-hairline.png` | `docs/frontend-design/qa-preview/i2-masuk-outline.png` | Kartu "Masuk atau buat akun"; border 1 dp |
| Beranda | `docs/frontend-design/qa-preview/i2-beranda-hairline.png` | `docs/frontend-design/qa-preview/i2-beranda-outline.png` | Akun "Usaha Uji"; empty state; belum ada draf/transaksi |

Baseline pre-I2 tetap tersedia:

| Layar | Path | Catatan |
|---|---|---|
| Masuk | `docs/frontend-design/qa-preview/pre-i2-masuk-apk-lama.png` | Tema lama; kartu putih di atas latar terang |
| Beranda | `docs/frontend-design/qa-preview/pre-i2-beranda-apk-lama.png` | Hero/nav hijau gelap; 3 draf; label tab lama "Bukti" |

Beranda I2 memakai akun sintetis dan empty state. Karena tidak ada draf atau transaksi, kartu `CompositionTile` dan kartu draf tidak tampil; perubahan border pada `CompositionTile` belum diuji secara visual.

## 5. Hasil visual

### 5.1 Masuk

| Aspek | Temuan |
|---|---|
| Latar | `#F8F7FC` |
| Permukaan kartu | `#F8F7FC` — **sama dengan latar** |
| Border `Hairline` | `#CDC8D9`, 3 px pada screenshot 1080x2340; kontras vs latar **1,53:1** |
| Border `Outline` | `#827C93`, 3 px; kontras vs latar **3,75:1** |
| Teks utama | `Ink #24213E` vs latar **14,46:1** |
| Teks sekunder | `MutedText #625D75` vs latar **5,90:1** |
| Tombol utama | `inverseSurface #24213E` dengan teks terang; kontras tinggi dan terbaca |
| Struktur | Kartu ringkas; belum memakai hero gelap seperti Stitch. Perbedaan layout ini tidak diubah pada I2 |

Pengukuran piksel pada baris `y=500`:

| Versi | `x=43` | `x=44` | `x=45` | `x=46` | `x=47` |
|---|---|---|---|---|---|
| Hairline | `#F8F7FC` | `#CDC8D9` | `#CDC8D9` | `#CDC8D9` | `#F8F7FC` |
| Outline | `#F8F7FC` | `#827C93` | `#827C93` | `#827C93` | `#F8F7FC` |

`Hairline` terlihat sebagai garis tipis, tetapi permukaan kartu tidak berbeda dari latar dan kontrasnya di bawah 3:1. `Outline` membuat batas kartu jelas tanpa mengubah permukaan. **Keputusan: `Outline` dipakai hanya pada kartu terdampak.**

### 5.2 Beranda

| Aspek | Temuan |
|---|---|
| Hero | `inverseSurface #24213E`; nominal `Accent #D5FF40`; kontras **13,37:1** |
| CTA "Tambah bukti" | `inverseSurface` dengan teks terang; terbaca |
| Nav bar | Tetap gelap `inverseSurface`; empat tab: Beranda, Draf, Transaksi, Rekap |
| Label tab | Terbaca; ikon `TabGlyph` dipertahankan |
| Empty state | "Belum ada pemasukan bulan ini" dan CTA kontekstual; tidak ada kartu ber-border |
| Stitch | Stitch memakai nav bar terang `surface-container`; Lead memutuskan tetap gelap pada I3. Perbedaan ini diterima, bukan cacat I2 |

## 6. Perbandingan dengan Stitch

| Elemen | Stitch | APK I2 | Status |
|---|---|---|---|
| Warna dasar | `#F8F7FC`, `#24213E`, `#D5FF40` | Sama | **Lulus** |
| Tombol utama | Primer gelap | `inverseSurface` gelap | **Lulus** untuk kontras; bentuk/posisi belum identik |
| Batas kartu Masuk | Kartu dengan pemisah permukaan | `surface` sama dengan latar; `Hairline` 1,53:1 | **Diperbaiki** dengan `Outline` 3,75:1 |
| Nav bar | Terang `surface-container` | Gelap `inverseSurface` | **Diterima Lead** untuk I3 |
| Hero Masuk | Kartu identitas gelap | Judul + kartu ringkas | **Di luar cakupan I2**; tidak diubah |
| Teks | Kontras tinggi | `Ink` 14,46:1; `MutedText` 5,90:1 | **Lulus** |

## 7. Kondisi yang diamati

| Kondisi | Masuk | Beranda | Catatan |
|---|---|---|---|
| Normal | Diamati pada APK I2 | Diamati pada APK I2 | Bukti utama |
| Loading | Belum diuji | Belum diuji | Tidak ada screenshot loading |
| Error | Teramati saat harness | Teramati saat harness | "Koneksi ke API gagal", "Masuk dengan Google belum tersedia", "Isi nama usaha..." — disebabkan backend/harness, bukan penilaian visual I2 |
| Disabled | Belum diuji | Belum diuji | Tidak ada screenshot disabled |

## 8. Checklist status

| Pemeriksaan | Status |
|---|---|
| APK setelah perubahan `RekapTheme.kt` tersedia | **Lulus** — build 5 Des 2026 |
| Asal dan waktu build APK dapat ditelusuri | **Lulus** — 21:11:42 dan 21:23:05 |
| Emulator `Pixel_8a` API 33 dan ADB | **Lulus** |
| Akun uji dapat masuk | **Lulus dengan catatan harness** — akun Google + proxy uji |
| Screenshot Masuk I2 | **Lulus** — Hairline dan Outline |
| Screenshot Beranda I2 | **Lulus dengan batas** — akun sintetis, empty state |
| Bandingkan dengan referensi Stitch | **Lulus dengan batas** — token/kontras; perbedaan layout diterima/di luar I2 |
| Keterbacaan batas kartu | **Lulus setelah Outline** — 3,75:1 |
| Normal | **Lulus** |
| Loading | **Belum diuji** |
| Error | **Teramati pada harness**; bukan verdict visual I2 |
| Disabled | **Belum diuji** |
| `CompositionTile` dengan border Outline | **Belum diuji visual** — tidak tampil pada Beranda kosong |
| Inspeksi routing source | **Lulus** — lihat `PETA_NAVIGASI_IRISAN3.md` |
| SRS tidak disentuh | **Lulus** |
| HEAD tidak berubah | **Lulus** — `da4aa37` |
| Commit/push | **Tidak dilakukan** |

## 9. Kesimpulan

Preview I2 **tersedia** dan gate visual Masuk/Beranda sudah diambil. `Hairline` dipertahankan untuk `LedgerRule` dan border non-kartu; `Outline` dipakai hanya pada dua kartu yang memakai `surface` sama dengan latar:

- `AccountScreen.kt:94` — kartu Masuk.
- `DesignComponents.kt:200` — `CompositionTile`.

Irisan 2 tetap **`PASS WITH LIMITS`**, kini karena cakupan preview (hanya Masuk/Beranda, Beranda sintetis dan kosong) serta temuan alur Google akun baru, bukan karena APK belum ada.

Temuan fungsional yang perlu ditindaklanjuti di luar I2: working tree mengubah `RekapRepository.signInWithGoogle` menjadi hanya `idToken`, sedangkan `HEAD` masih mengirim `businessName` dan backend tetap mewajibkannya untuk akun Google baru. Proxy uji hanya dipakai untuk mengambil screenshot; perubahan pengguna dipertahankan dan aplikasi belum diperbaiki.

Langkah berikutnya: Lead meninjau bukti ini dan memberi izin implementasi I3. Tidak ada perubahan navigasi, commit, atau push pada langkah ini.
