# Login publik RekapTF

1. Di Google Auth Platform, pilih proyek yang sama dengan klien Web aplikasi. Atur Audience ke External. Lengkapi Branding, email dukungan, beranda dan kebijakan privasi. Pilih Publish app untuk produksi dan selesaikan verifikasi yang diminta Google.
2. Pertahankan akses identitas dasar saja. Sign in with Google dasar dikecualikan dari daftar pengguna uji. Periksa kebijakan Workspace jika hanya akun organisasi yang gagal.
3. Di Clients, daftarkan klien Android id.ac.rekaptf untuk setiap SHA-1 sertifikat distribusi. Untuk Google Play gunakan App signing key certificate. Untuk APK langsung gunakan sertifikat penandatangan APK.
4. Isi rekapGoogleClientId di Gradle pengguna dengan ID klien Web yang diizinkan GOOGLE_CLIENT_IDS pada Azure. Jangan simpan client secret atau kunci signing di repo.
5. Build dengan rekapApiBaseUrl HTTPS produksi. Tandatangani AAB dengan upload key atau APK dengan kunci rilis. Jangan bagikan build staging sebagai produksi.
6. Uji akun pribadi baru di luar daftar penguji, keluar, masuk kembali dan periksa isolasi data. Jalur pengujian tertutup Play tetap memerlukan akses penguji.
