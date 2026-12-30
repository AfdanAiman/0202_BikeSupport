# BikeSupport — Aplikasi Android E-Commerce & Manajemen Inventori Suku Cadang Sepeda

Repositori resmi Proyek Akhir Mata Kuliah **Pengembangan Aplikasi Mobile (PAM) 2026** — Program Studi Teknologi Informasi, Universitas Muhammadiyah Yogyakarta.

## 1. Deskripsi Singkat
**BikeSupport** adalah aplikasi Android untuk operasional toko retail/UMKM suku cadang sepeda konvensional dan e-bike yang menggabungkan layanan pemesanan pelanggan (*Customer*) dengan manajemen stok dan penjualan (*Admin*) dalam 15 layar inti.

- **Mobile Repository:** `0202_BikeSupport`
- **API Repository:** `0202_API_BikeSupport`

## 2. Arsitektur & Teknologi
- **Mobile App:** Kotlin, 100% Jetpack Compose (Material Design 3), MVVM Architecture (`ViewModel` + `StateFlow`/`UiState`), Navigation Compose (Role-Based), Repository Pattern, Preferences DataStore, Retrofit & OkHttp (JWT Auto Refresh), Coil, Internal Storage (`context.filesDir`).
- **Backend & Database:** Node.js, Express.js, Sequelize ORM, JWT Authentication, dan PostgreSQL Lokal (tanpa Room/SQLite).

## 3. Konfigurasi Pengujian & Akun Bawaan

### Konfigurasi URL Endpoint REST API
> *Akan diperbarui detail pengujiannya pada Tahap 2 & Tahap 4.*
- Base URL Emulator Android: `http://10.0.2.2:3000/api/`
- Base URL Perangkat Fisik: `http://<IP_LOKAL_KOMPUTER>:3000/api/`
- Rute Utama REST API: `/auth`, `/categories`, `/products`, `/orders`, `/stock-movements`, `/users`

### Akun Pengujian Bawaan (*Default Credentials*)
> *Akan di-seed pada Tahap 4 (Persiapan Database & Backend).*
- **Admin:** `admin@bikesupport.id` / `admin123`
- **Customer:** `customer@bikesupport.id` / `customer123`

## 4. Progress Mingguan (Weekly Progress)

Berikut adalah linimasa pengembangan proyek **BikeSupport** yang direkonstruksi secara riil berdasarkan riwayat *git commit*:

📅 **Minggu 1 (5 Desember 2026 – 11 Desember 2026)**
- **Inisialisasi Repositori & Dokumentasi Awal** (`8aaec67`..`1dfbf21`): Initial commit repositori `0202_BikeSupport`, pemetaan 40 `REQ-ID` SRS, penyusunan deskripsi proyek, tabel progres, serta struktur dokumentasi progres mingguan pada `README.md`.
- **Setup Proyek Android, Dependensi Gradle, & Manifest** (`2e69c47`): Inisialisasi proyek Android Jetpack Compose (`com.example.bikesupport`), konfigurasi dependensi (Retrofit, OkHttp, Preferences DataStore, Navigation Compose, Coil, Material Icons), penyesuaian `minSdk 24`, serta penambahan izin jaringan dan `usesCleartextTraffic` pada `AndroidManifest.xml`.
- **Struktur Package MVVM & Berkas Fondasi** (`fc08c00`..`b90a961`): Penyusunan struktur package arsitektur MVVM (`data`, `navigation`, `ui`, `util`) serta implementasi 4 file fondasi bersama (`ApiResponse.kt` beserta `ErrorResponse`, `Constants.kt`, `FormatUtils.kt`, dan `UiState.kt`).
- **Lapisan Data Autentikasi, DataStore Token, & Auto Refresh JWT (Tahap 5A)** (`0a769f3`..`ccb8f20`): Implementasi penuh lapisan data autentikasi meliputi `TokenManager` berbasis Preferences DataStore (termasuk pemindahan ke package `data/local`), seluruh model `AuthDto`, kontrak endpoint `AuthApiService`, penyisipan Bearer token via `AuthInterceptor`, mekanisme *Auto Refresh Token* pada HTTP `401` melalui `TokenAuthenticator`, konfigurasi singleton `RetrofitClient`, serta `AuthRepository`.
- **Konfigurasi Resource UI Autentikasi (`strings.xml` & `dimens.xml`)** (`163026a`..`acbb0fd`): Penambahan seluruh teks antarmuka modul autentikasi (Splash, Login, Register, validasi form, dan aksesibilitas) pada `strings.xml` serta standar ukuran *padding* dan *spacing* pada `dimens.xml`.

📅 **Minggu 2 (12 Desember 2026 – 18 Desember 2026)**
- **Implementasi `AuthViewModel`, `SplashScreen`, & `LoginScreen` (Tahap 5B)** (`0594b90`): Pembangunan pengelola *state* autentikasi (`AuthViewModel`) berbasis `StateFlow` dan `ViewModelProvider.Factory`, layar pengecekan sesi otomatis (`SplashScreen`), serta layar masuk (`LoginScreen`) lengkap dengan validasi form lokal dan pemisahan navigasi peran.
- **Penyelesaian `RegisterScreen` & Integrasi Navigasi Autentikasi (Tahap 5B)** (`738d9f8`, `5e08b93`): Implementasi registrasi pelanggan (`RegisterScreen`), konfigurasi `Navigation Compose` (`Routes` & `BikeSupportNavGraph`), pemisahan rute peran Admin/Customer, serta pengujian penuh alur sesi hingga Logout.
- **Konfigurasi Tema Material 3 & Sanitasi Input Email (Tahap 6 — Langkah 1)** (`bf9c822`): Pembaruan skema warna identitas BikeSupport (`Color.kt` & `Theme.kt`) dengan `dynamicColor = false` serta penambahan sanitasi karakter spasi/Tab pada kolom email di `LoginScreen` dan `RegisterScreen`.
- **Penyelesaian Komponen UI Bersama & Kerangka Bottom Navigation Peran (Tahap 6)** (`8802ee9`): Implementasi komponen pakai ulang (`CommonComponents.kt`), kelengkapan pemetaan rute 15 layar (`Routes.kt` & `BottomNavItem.kt`), serta integrasi wadah navigasi terpisah `AdminMainScreen` dan `CustomerMainScreen` ke `BikeSupportNavGraph`.
- **Migrasi Serialisasi JSON ke `kotlinx.serialization`** (`b8b61db`): Penggantian pustaka Gson ke `kotlinx.serialization` pada konfigurasi Gradle (`libs.versions.toml` & `build.gradle.kts`), model DTO (`ApiResponse`, `AuthDto`), `RetrofitClient`, dan utilitas ekstraksi error (`FormatUtils`) untuk mendukung *null-safety* Kotlin secara ketat.
- **Lapisan Data Modul Kelola Kategori Admin (Tahap 7A — Langkah 1)** (`6086759`): Pembangunan fondasi data kategori meliputi `CategoryDto` (termasuk parsing kolom JSON `extra_attributes`), kontrak endpoint `CategoryApiService`, penambahan service pada `RetrofitClient`, `CategoryRepository`, serta pembaruan `minSdk` ke 36.
- **Penyelesaian CRUDS Kelola Kategori Admin & Komponen Dinamis (Tahap 7A)** (`a23d0e3`): Implementasi penuh CRUDS Kategori (`CategoryViewModel` dengan *debounce* pencarian 400ms, `AdminCategoryScreen`, konfirmasi hapus, integrasi rute `ADMIN_CATEGORIES`, dan pintasan di `AdminMainScreen`), penyesuaian format `extra_attributes` menjadi objek JSON *key-value* (`Map<String, String>`), serta pembuatan komponen pakai ulang `DynamicKeyValueInput` di `CommonComponents.kt`.

📅 **Minggu 3 (19 Desember 2026 – 26 Desember 2026)**
- **Penyelesaian CRUDS Kelola Produk Admin & Unggah Foto Lokal (Tahap 7B)** (`2eeadf4`): Implementasi `FileStorageHelper` (salin foto dari *Photo Picker* ke `context.filesDir`), lapisan data Produk (`ProductDto`, `ProductApiService` dengan `multipart/form-data`, `ProductRepository`, serta `resolveImageUrl` di `RetrofitClient`), `ProductViewModel` (*debounce* pencarian 400ms & pemuatan daftar kategori), `AdminProductScreen` (tampilan foto via Coil, badge indikator stok menipis, form Tambah/Edit dengan *Photo Picker* + pakai ulang `DynamicKeyValueInput` untuk `product_attributes`, dan konfirmasi hapus), serta integrasi penuh pada tab bawah `Produk`, pintasan Dashboard di `AdminMainScreen`, dan perbaikan rute di `BikeSupportNavGraph`.
- **Penyelesaian CRUDS Kelola Stok & Mutasi Gudang (Tahap 7C)** (`a79186d`): Implementasi lapisan data mutasi stok (`StockMovementDto` dengan deteksi `isOrderLinked`, `StockApiService`, `StockRepository`, dan `getStockApiService` di `RetrofitClient`), `StockViewModel` (sinkronisasi paralel daftar stok produk & riwayat mutasi, pengurutan stok menipis ke atas, *debounce* pencarian 400ms, dan filter tipe `MASUK`/`KELUAR`), `AdminStockScreen` (2 tab internal **Status Stok** & **Riwayat Mutasi**, ubah batas `min_stock`, form catat/edit mutasi dengan validasi stok `KELUAR` + pakai ulang `DynamicKeyValueInput`, proteksi mutasi terkait pesanan, serta konfirmasi hapus yang mengembalikan stok), dan integrasi rute `ADMIN_STOCK` di `BikeSupportNavGraph` serta pintasan Dashboard di `AdminMainScreen`.
- **Penyelesaian CRUDS Kelola Pesanan & Verifikasi Pembayaran (Tahap 7D)** (`b96fdf2`): Implementasi lapisan data pesanan (`OrderDto`, `OrderItemDto`, `OrderStatus`, `OrderApiService` termasuk `@Multipart` `payment_proof` untuk Tahap 8, `OrderRepository`, dan `getOrderApiService` di `RetrofitClient`), `AdminOrderViewModel` (*debounce* pencarian 400ms & filter 5 status pesanan), `AdminOrderScreen` (pencarian nama/email/alamat/ID, filter status horizontal `LazyRow`, dialog detail & ubah status dengan pratinjau/zoom bukti transfer via Coil, info sinkronisasi stok otomatis, pakai ulang `DynamicKeyValueInput`, penguncian status final `Selesai`/`Dibatalkan`, serta konfirmasi hapus khusus pesanan `Dibatalkan`), dan integrasi penuh menggantikan *placeholder* pada tab bawah **Pesanan** di `AdminMainScreen`.
- **Penyelesaian CRUDS Kelola Akun Pengguna (Tahap 7E)** (`6ebc99b`): Implementasi lapisan data pengguna (`UserManagementDto` berisi `UserAccountDto`, `UserRole`, `UserStatus`, dan pemisahan `UpdateUserStatusRequest`, `UserApiService` termasuk `/users/me`, `UserRepository`, dan `getUserApiService` di `RetrofitClient`), `AdminUserViewModel` (deteksi `currentUserId` via `/users/me`, *debounce* pencarian 400ms, serta filter peran & status), `AdminUserScreen` (proteksi badge `Akun Anda` agar akun sendiri tidak bisa dinonaktifkan/dihapus, form tambah/ubah akun dengan validasi email & panjang sandi min. 6 karakter, konfirmasi ubah status `Aktif`/`Nonaktif`, serta konfirmasi hapus), dan integrasi rute `ADMIN_USERS` di `BikeSupportNavGraph` beserta pintasan **Kelola Pengguna** di Dashboard pada `AdminMainScreen`.
- **Implementasi Katalog Produk, Detail Produk, & `CartManager` Customer (Tahap 8A)** (`85fcfca`): Implementasi pengelola keranjang belanja lokal reaktif (`CartManager` & `CartItem` berbasis `StateFlow` dengan validasi batas stok serta pembersihan keranjang otomatis saat *logout*), `CustomerCatalogViewModel` (*debounce* pencarian 400ms & pemuatan filter kategori), `CustomerProductDetailViewModel`, `CustomerCatalogScreen` (tampilan grid 2 kolom `LazyVerticalGrid`, filter kategori horizontal `LazyRow`, foto via Coil, serta badge status stok), `CustomerProductDetailScreen` (foto produk, deskripsi, tabel spesifikasi dinamis `product_attributes`, pemilih jumlah beli, dan tombol **Tambah ke Keranjang** yang otomatis terkunci saat stok 0), serta integrasi penuh pada tab bawah **Katalog** di `CustomerMainScreen` dan rute berparameter `CUSTOMER_PRODUCT_DETAIL` di `BikeSupportNavGraph`.
- **Implementasi Keranjang Belanja & Checkout Customer (Tahap 8B)** (`53ca6ac`): Implementasi `CustomerCartViewModel` (sinkronisasi reaktif `CartManager` & `OrderRepository.createOrder` dengan pembersihan keranjang otomatis pasca-*checkout*), `CustomerCartScreen` (atur jumlah `+`/`-`, hapus item & kosongkan keranjang, hitung total Rupiah otomatis, kartu info metode Transfer Bank, form alamat wajib + pakai ulang `DynamicKeyValueInput` untuk `extra_attributes` pengiriman, serta dialog sukses *checkout*), dan integrasi penuh menggantikan *placeholder* pada tab bawah **Keranjang** di `CustomerMainScreen`.
- **Penyelesaian Riwayat Pesanan, Detail Pesanan, & Unggah Bukti Transfer Customer (Tahap 8C)** (`598d59b`): Implementasi `CustomerOrderViewModel`, `CustomerOrderDetailViewModel`, `CustomerOrderScreen` (filter status horizontal `LazyRow`, ringkasan kartu pesanan, serta sinkronisasi otomatis saat kembali via `Lifecycle.Event.ON_RESUME`), `CustomerOrderDetailScreen` (rincian barang, alamat & `extra_attributes`, pratinjau/zoom bukti bayar via Coil, serta unggah/ganti bukti transfer melalui *Photo Picker* $\rightarrow$ salin lokal ke `context.filesDir` via `FileStorageHelper` $\rightarrow$ `PUT /api/orders/:id` khusus status `Menunggu Konfirmasi`), dan integrasi tab **Pesanan** di `CustomerMainScreen` beserta rute `CUSTOMER_ORDER_DETAIL` di `Routes` & `BikeSupportNavGraph`.

📅 **Minggu 4 (27 Desember 2026 – 29 Desember 2026)**
- **Penyelarasan Penuh 100% terhadap SRS & Pengujian E2E (Tahap 10–11)** (`687b695`): Penyelarasan status pesanan menjadi 4 status SRS (`Menunggu Konfirmasi`, `Diproses`, `Selesai`, `Dibatalkan`) tanpa status `Dikirim` beserta aturan transisi status ketat (`REQ-ORD-02`, `REQ-ORD-04`), penyesuaian kontrak endpoint SRS (`GET /orders/my`, `POST /orders/:id/payment-proof`, `PUT /orders/:id/status`), penambahan pencarian riwayat pesanan berdasarkan nama produk dan status di sisi Customer (`REQ-CUST-04`), penyederhanaan Kelola Pengguna Admin dengan kunci peran otomatis `Admin` dan fokus perubahan status `Aktif`/`Nonaktif` (`REQ-USR-03`, `REQ-USR-04`), serta pelaksanaan pengujian *end-to-end* (Sesi 1–6) terhadap seluruh 40 `REQ-ID`.
- **Perombakan Sistem Desain Global & Modul Autentikasi Sesuai Figma** (`1f43a9b`): Pembaruan palet warna Navy/Blue (`Color.kt`, `Theme.kt`), tipografi (`Type.kt`), komponen UI pakai ulang (`NavyConcentricHero`, `BikeSectionHeader`, `BikeCard`, `BikeLabeledTextField`, `BikeSearchField`, `BikeFilterChip`, `BikeInfoBanner`, `ConfirmActionDialog`, dan `CatalogSkeletonGrid`), serta penyesuaian tampilan, validasi per-kolom, dan komentar pembelajaran pada `SplashScreen`, `LoginScreen`, dan `RegisterScreen`.
- **Penyelarasan UI Navigasi Bawah, Profil, & Berkas Tersimpan** (`aad9087`, `128f5c1`): Pembaruan `BikeSupportBottomBar` dengan indikator kapsul biru lembut, penyesuaian `AdminMainScreen` dan `CustomerMainScreen`, pembedaan tata letak `ProfileScreen` untuk peran Customer dan Admin, serta perombakan daftar dan modal pratinjau penuh pada `SavedFilesScreen`.
- **Perombakan UI Modul Customer (Katalog, Keranjang 2-Langkah, & Pesanan)** (`ee40595`): Penyelarasan `CustomerCatalogScreen` (banner hero, *skeleton loading*, dan grid 2 kolom) serta `CustomerProductDetailScreen` (peringatan stok habis), pembaruan `CustomerCartScreen` dengan alur 2 langkah (`01 / Keranjang` → `02 / Checkout` → layar konfirmasi `Pesanan Dibuat`), serta pembaruan tampilan `CustomerOrderScreen` dan `CustomerOrderDetailScreen` lengkap dengan dialog *zoom* bukti transfer.
- **Perombakan Antarmuka Seluruh Layar Admin & Validasi Formulir** (`efaf8fb`): Penyelarasan penuh 6 layar operasional Admin (`AdminDashboardScreen`, `AdminCategoryScreen`, `AdminProductScreen`, `AdminStockScreen`, `AdminOrderScreen`, dan `AdminUserScreen`) beserta seluruh dialog formulir, validasi input lokal murni, serta komentar pembelajaran di setiap fungsi mengikuti sistem desain Figma dengan tetap mematuhi 100% aturan SRS.

## 5. Tabel Pembaruan Progres Fitur

| Tahap | Modul / Pekerjaan | Status | Keterangan |
| :--- | :--- | :--- | :--- |
| 1 | Analisis SRS, Checklist 40 REQ-ID, & Inisiasi Repo | Selesai | Pemetaan 15 layar, 7 tabel, & `README.md` |
| 2 | Persiapan Project Android Studio & Dependensi | Selesai | Setup Compose, Retrofit, DataStore, Coil |
| 3 | Struktur Folder & Package MVVM | Selesai | `data`, `ui`, `navigation`, `util` |
| 4 | Database PostgreSQL & Backend REST API | Selesai | 7 tabel relasional + 6 rute utama SRS |
| 5 | Autentikasi & Otorisasi Berbasis Peran | Selesai | `REQ-AUTH-01` s.d. `REQ-AUTH-05` |
| 6 | UI Dasar & Grafik Navigasi (15 Layar) | Selesai | Customer Graph & Admin Graph |
| 7 | Implementasi 5 Modul CRUDS Admin | Selesai | Kategori, Produk, Pesanan, Stok, Pengguna |
| 8 | Implementasi Fitur Customer E-Commerce | Selesai | Katalog, Detail, Keranjang, Checkout, Riwayat |
| 9 | Dashboard, Profil, & Berkas Tersimpan (`filesDir`) | Selesai | `REQ-DASH-01`, `REQ-PROF-01`, `REQ-FILE-01` |
| 10 | Integrasi Menyeluruh & Validasi Keamanan | Selesai | Pengujian alur *end-to-end* |
| 11 | Pengujian Fungsional Berdasarkan 40 REQ-ID | Selesai | Verifikasi bebas *bug* fatal |
| 12 | Persiapan Demo & Wawancara Teknis | Belum | Skenario demo & catatan arsitektur |
