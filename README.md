## 📅Progres Pengerjaan

Pengembangan aplikasi KaryawanKu dilakukan secara bertahap selama 
7 minggu, mulai dari penyusunan dokumen SRS, pembuatan database, 
pengembangan backend, hingga implementasi aplikasi mobile Android.

### Fase 1: Penyusunan Dokumen SRS

#### Minggu 9: Penyusunan SRS Bab 1 dan Bab 2

- Bab 1 – Introduction.
- Bab 2 – Overall Description.

#### Minggu 10: Penyusunan SRS Bab 3

- Bab 3 – System Features.
  - 3.1 Role-Based Access Control (RBAC).
  - 3.2 Autentikasi dan Manajemen Sesi.
  - 3.3 Kelola Data Karyawan.
  - 3.4 Kelola Data Jabatan.
  - 3.5 Kelola Jenis Cuti.
  - 3.6 Absensi Harian.
  - 3.7 Pengajuan Cuti.
  - 3.8 Persetujuan Cuti.
  - 3.9 Rekap Absensi.
  - 3.10 Ekspor dan Laporan PDF.

#### Minggu 11: Penyempurnaan dan Finalisasi Dokumen SRS

- Bab 4 – External Interface Requirements.
- Bab 5 – Other Nonfunctional Requirements.
- Bab 6 – Other Requirements.
- Appendix A – Glossary.
- Appendix B – Analysis Models.
  - Daftar Use Case.
  - Entity Relationship Diagram (ERD).
  - Kamus Data.
  - Use Case Diagram.
  - Activity Diagram.
- Appendix C – Issues List.
- Finalisasi dokumen SRS KaryawanKu.

---

### Fase 2: Implementasi Database

#### Minggu 12: Pembuatan Database PostgreSQL

- Setup dan konfigurasi database PostgreSQL.
- Implementasi struktur database berdasarkan ERD pada SRS.
- Pembuatan 7 tabel database:
  - `users`
  - `refresh_tokens`
  - `karyawan`
  - `jabatan`
  - `jenis_cuti`
  - `absensi`
  - `pengajuan_cuti`
- Implementasi Primary Key dan Foreign Key.
- Implementasi relasi antar tabel.
- Implementasi constraint untuk menjaga validitas data.
- Implementasi aturan satu kali pencatatan absensi per karyawan dalam satu hari.
- Ekspor struktur database ke dalam file `schema.sql`.

---

### Fase 3: Pengembangan Backend

#### Minggu 13: Implementasi Backend dan REST API

- Setup project backend menggunakan Node.js dan Express.js.
- Konfigurasi koneksi backend dengan PostgreSQL menggunakan library `pg`.
- Pembuatan struktur folder backend yang terdiri dari `controllers`, `routes`, `middlewares`, `validators`, `config`, `seed`, dan `utils`.
- Implementasi endpoint Register, Login, Refresh Token, dan Logout.
- Implementasi autentikasi menggunakan JWT Access Token dan Refresh Token.
- Implementasi hashing password menggunakan bcrypt.
- Implementasi Role-Based Access Control (RBAC) untuk Admin dan Karyawan.
- Pembuatan seed akun Admin.
- Implementasi endpoint CRUDS data karyawan.
- Implementasi endpoint CRUDS data jabatan.
- Implementasi endpoint CRUDS jenis cuti.
- Implementasi endpoint absensi masuk, absensi pulang, izin, dan sakit.
- Implementasi penentuan status Hadir dan Terlambat secara otomatis berdasarkan batas jam masuk pukul 08.00 WIB.
- Implementasi endpoint pengelolaan dan riwayat absensi.
- Implementasi endpoint pengajuan cuti.
- Implementasi endpoint persetujuan dan penolakan cuti.
- Implementasi endpoint rekap absensi bulanan.
- Implementasi validasi input menggunakan express-validator.
- Implementasi middleware autentikasi dan otorisasi.
- Implementasi penanganan error pada REST API.

---

### Fase 4: Pengembangan Aplikasi Mobile Tahap I

#### Minggu 14: Setup Android Studio, Autentikasi, dan Master Data

- Setup project Android Studio menggunakan Kotlin.
- Konfigurasi dependensi Gradle.
- Implementasi Jetpack Compose dan Material 3.
- Pembuatan struktur project menggunakan arsitektur MVVM (Model-View-ViewModel).
- Implementasi ViewModel dan StateFlow untuk pengelolaan state.
- Implementasi Navigation Compose untuk navigasi antar halaman.
- Pembuatan Splash Screen.
- Pembuatan halaman Login dan Register beserta validasi form.
- Integrasi REST API menggunakan Retrofit dan OkHttp.
- Implementasi penyimpanan Access Token dan Refresh Token menggunakan DataStore.
- Implementasi refresh token otomatis.
- Implementasi fitur Logout dan penghapusan sesi pengguna.
- Pembuatan Dashboard Admin dan Dashboard Karyawan berdasarkan role.
- Pembuatan halaman daftar, tambah, ubah, hapus, dan pencarian data karyawan.
- Pembuatan halaman daftar, tambah, ubah, hapus, dan pencarian data jabatan.
- Pembuatan halaman daftar, tambah, ubah, hapus, dan pencarian jenis cuti.
- Integrasi seluruh fitur master data dengan backend REST API.

---

### Fase 5: Pengembangan Aplikasi Mobile Tahap II

#### Minggu 15: Implementasi Absensi, Cuti, Rekap, dan Laporan

- Implementasi fitur Absen Masuk dan Absen Pulang pada Dashboard Karyawan.
- Implementasi tampilan status absensi harian.
- Pembuatan halaman pencatatan Izin dan Sakit.
- Pembuatan halaman Riwayat Absensi Karyawan dengan filter bulan dan tahun.
- Pembuatan halaman Daftar Absensi untuk Admin.
- Implementasi fitur pencarian, koreksi, dan penghapusan data absensi.
- Pembuatan halaman Cuti Saya.
- Pembuatan Form Pengajuan Cuti.
- Implementasi fitur ubah dan pembatalan pengajuan cuti.
- Implementasi filter status pengajuan cuti.
- Pembuatan halaman Persetujuan Cuti untuk Admin.
- Implementasi fitur persetujuan dan penolakan pengajuan cuti.
- Pembuatan halaman Rekap Absensi Bulanan.
- Pembuatan halaman Detail Rekap Absensi Karyawan.
- Implementasi ekspor laporan absensi dalam format PDF menggunakan PdfDocument.
- Implementasi penyimpanan file PDF pada penyimpanan lokal perangkat.
- Pembuatan halaman Laporan Tersimpan.
- Implementasi fitur membuka dan menghapus file laporan PDF.
- Integrasi fitur absensi, pengajuan cuti, dan rekap absensi dengan backend REST API.
- Rencana pengujian keseluruhan fitur aplikasi.
- Rencana evaluasi akhir kesesuaian aplikasi dengan dokumen SRS.
