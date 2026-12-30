# Checklist konfigurasi dan uji perangkat — commit a9d1888

Dokumen ini disiapkan untuk pengujian APK debug di HP fisik. Semua task Gradle dan
pengujian perangkat dijalankan pengguna.

## 1. Properti lokal yang harus diisi

| Berkas | Properti | Nilai | Status saat checklist dibuat |
|---|---|---|---|
| `rekap-debug.local.properties` | `rekapDebugApiBaseUrl` | `http://127.0.0.1:8080` (dipakai bersama `adb reverse`) | sudah terisi |
| `gradle.properties` atau `~/.gradle/gradle.properties` | `rekapGoogleClientId` | OAuth **Web** client ID (`xxxx.apps.googleusercontent.com`) | **belum ada** |
| opsional | `rekapApiBaseUrl` | endpoint rilis; mengalahkan nilai debug | kosong |
| — | `rekapLocalOcr` | Tidak dipakai lagi; APK selalu ML Kit lokal sebelum fallback AI | — |

Tanpa `rekapGoogleClientId`, `BuildConfig.GOOGLE_WEB_CLIENT_ID` kosong dan tombol
"Masuk dengan Google" tampil nonaktif dengan catatan "belum aktif pada build ini".

## 2. Prasyarat Google Cloud

1. Buat OAuth consent screen (tipe External, tambahkan akun uji sebagai Test user).
2. Buat **OAuth client ID tipe Web application** → nilai untuk `rekapGoogleClientId`
   dan `REKAP_GOOGLE_CLIENT_IDS` (harus sama persis).
3. Buat **OAuth client ID tipe Android**: package `id.ac.rekaptf` + SHA-1 keystore debug.
   Cetak SHA-1 dengan `./gradlew :app:signingReport` (bagian `Variant: debug`).
4. Client ID Android tidak perlu dimasukkan ke aplikasi; Credential Manager memakainya
   lewat pencocokan package + sidik jari penandatangan.

## 3. Backend

```bash
cd backend
export REKAP_DEMO_MODE=true                     # mode demo, penyimpanan memori
export REKAP_GOOGLE_CLIENT_IDS="<web client id>"
go run .
```

- Mode demo hanya mau mengikat alamat loopback (`127.0.0.1:8080`); jangan pakai
  `0.0.0.0` atau IP LAN.
- Untuk data nyata: `REKAP_DEMO_MODE=false`, `DATABASE_URL=...`, `JWT_SECRET` ≥ 32 byte,
  plus `DEEPSEEK_API_KEY` untuk fallback potongan bidang/gambar utuh. Baidu tidak dipakai.
- Cek cepat: `curl http://127.0.0.1:8080/health` → `{"status":"ok","mode":"demo",...}`.

## 4. Jalur jaringan debug

`app/src/debug/res/xml/debug_network_security.xml` hanya mengizinkan cleartext untuk
`127.0.0.1` dan `10.0.2.2`. Di HP fisik gunakan terowongan USB:

```bash
adb reverse tcp:8080 tcp:8080
adb devices -l          # pastikan perangkat "device", bukan "unauthorized"
```

Tanpa `adb reverse`, `http://127.0.0.1:8080` akan menunjuk HP itu sendiri dan setiap
permintaan gagal. Memakai IP LAN (mis. `192.168.1.10`) **diblokir** network security
config debug; jika ingin jalur itu, tambahkan domainnya lebih dulu.

## 5. Build dan pasang

```bash
./gradlew :app:assembleDebug          # atau Run ▶ di Android Studio
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell am start -n id.ac.rekaptf/.MainActivity
adb logcat -c && adb logcat | grep -iE "rekaptf|AndroidRuntime|okhttp"
```

## 6. Skenario dan hasil yang diharapkan

| # | Skenario | Langkah | Hasil yang diharapkan |
|---|---|---|---|
| 1 | Konfigurasi kosong | Build tanpa `rekapGoogleClientId` | Tombol Google nonaktif + "Masuk dengan Google belum aktif pada build ini" |
| 2 | Daftar UMKM via Google | Layar Daftar → isi nama usaha → tombol Google → pilih akun | 201: masuk ke Beranda, nama usaha tampil, token tersimpan |
| 3 | Masuk ulang Google | Layar Masuk → tombol Google → akun yang sama | 200: langsung ke Beranda tanpa menanyakan nama usaha |
| 4 | Penautan akun lama | Akun email sudah ada → Masuk → Google → 409 | Muncul form "Tautkan akun ini" dengan email Google |
| 5 | Kata sandi salah lalu benar | Form penautan → kata sandi salah → koreksi | Pesan "Kata sandi RekapTF salah", form tetap terbuka, percobaan ulang berhasil tanpa memilih akun lagi |
| 6 | Input di atas batas | Kata sandi 73+ karakter saat penautan | Pesan "Email atau kata sandi terlalu panjang", form & token bertahan, setelah diperbaiki berhasil |
| 7 | Token kedaluwarsa/ditolak | Tunggu token Google kedaluwarsa (±1 jam) atau pakai akun yang tidak sah | Pesan "Sesi Google sudah kedaluwarsa. Pilih akun Google lagi", pemilih akun muncul saat tombol ditekan |
| 8 | Batal di pemilih akun | Tombol Google → tutup pemilih | Tidak ada pesan kesalahan, form tetap seperti semula |
| 9 | Jaringan terputus | Matikan Wi-Fi/data → coba tautkan | Pesan gangguan jaringan, identitas Google tetap disimpan, ulangi setelah jaringan pulih |
| 10 | Email/kata sandi tetap jalan | Masuk/Daftar dengan email + kata sandi | Sama seperti sebelum fitur Google, peran `UMKM_USER` |
| 11 | Rute bisnis | Setelah login: Beranda, kategori, pengirim, draf, rekap | Data termuat; tidak ada galat 404/405 |
| 12 | Unggah bukti (opsional) | Bukti → pilih gambar → proses | OCR lokal, draf muncul, teks terkirim ke backend, gambar tidak diunggah |

## 7. Jika ada kegagalan

Kumpulkan, tanpa token atau kredensial:

1. Langkah reproduksi berurutan (layar, tombol, isian) dan waktu kejadian.
2. Status HTTP + `code` dari backend (mis. `google_token_invalid`); jangan salin header
   `Authorization`, refresh token, atau isi `idToken`.
3. Potongan logcat yang relevan saja:
   `adb logcat -d -v time | grep -iE "id.ac.rekaptf|AndroidRuntime"` (hapus baris berisi token).
4. Tangkapan layar pesan galat pada aplikasi.
5. Nama model perangkat + versi Android, serta hash commit yang dipasang (`a9d1888`).
