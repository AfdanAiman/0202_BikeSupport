# BikeSupport — Aplikasi Android E-Commerce & Manajemen Inventori Suku Cadang Sepeda

Repositori resmi Proyek Akhir Mata Kuliah **Pengembangan Aplikasi Mobile (PAM) 2026** — Program Studi Teknologi Informasi, Universitas Muhammadiyah Yogyakarta.

## Deskripsi Singkat
**BikeSupport** adalah aplikasi Android untuk operasional toko retail/UMKM suku cadang sepeda konvensional dan e-bike yang menggabungkan layanan pemesanan pelanggan (*Customer*) dengan manajemen stok dan penjualan (*Admin*) dalam 15 layar inti.

## Arsitektur & Teknologi
- **Mobile App:** Kotlin, 100% Jetpack Compose (Material Design 3), MVVM Architecture (`ViewModel` + `StateFlow`/`UiState`), Navigation Compose (Role-Based), Repository Pattern, Preferences DataStore, Retrofit & OkHttp (JWT Auto Refresh), Coil, Internal Storage (`context.filesDir`).
- **Backend & Database:** Node.js, Express.js, Sequelize ORM, JWT Authentication, dan PostgreSQL Lokal (tanpa Room/SQLite).

## Konfigurasi URL Endpoint REST API
> *Akan diperbarui detail pengujiannya pada Tahap 2 & Tahap 4.*
- Base URL Emulator Android: `http://10.0.2.2:3000/api/`
- Base URL Perangkat Fisik: `http://<IP_LOKAL_KOMPUTER>:3000/api/`
- Rute Utama REST API: `/auth`, `/categories`, `/products`, `/orders`, `/stock-movements`, `/users`

## Akun Pengujian Bawaan (*Default Credentials*)
> *Akan di-seed pada Tahap 4 (Persiapan Database & Backend).*
- **Admin:** `admin@bikesupport.id` / `admin123`
- **Customer:** `customer@bikesupport.id` / `customer123`

## Tabel Pembaruan Progres Mingguan

| Tahap | Modul / Pekerjaan | Status | Keterangan |
| :--- | :--- | :--- | :--- |
| 1 | Analisis SRS, Checklist 40 REQ-ID, & Inisiasi Repo | Selesai | Pemetaan 15 layar, 7 tabel, & `README.md` |
| 2 | Persiapan Project Android Studio & Dependensi | Belum | Setup Compose, Retrofit, DataStore, Coil |
| 3 | Struktur Folder & Package MVVM | Belum | `data`, `ui`, `navigation`, `util` |
| 4 | Database PostgreSQL & Backend REST API | Belum | 7 tabel relasional + 6 rute utama SRS |
| 5 | Autentikasi & Otorisasi Berbasis Peran | Belum | `REQ-AUTH-01` s.d. `REQ-AUTH-05` |
| 6 | UI Dasar & Grafik Navigasi (15 Layar) | Belum | Customer Graph & Admin Graph |
| 7 | Implementasi 5 Modul CRUDS Admin | Belum | Kategori, Produk, Pesanan, Stok, Pengguna |
| 8 | Implementasi Fitur Customer E-Commerce | Belum | Katalog, Detail, Keranjang, Checkout, Riwayat |
| 9 | Dashboard, Profil, & Berkas Tersimpan (`filesDir`) | Belum | `REQ-DASH-01`, `REQ-PROF-01`, `REQ-FILE-01` |
| 10 | Integrasi Menyeluruh & Validasi Keamanan | Belum | Pengujian alur *end-to-end* |
| 11 | Pengujian Fungsional Berdasarkan 40 REQ-ID | Belum | Verifikasi bebas *bug* fatal |
| 12 | Persiapan Demo & Wawancara Teknis | Belum | Skenario demo & catatan arsitektur |