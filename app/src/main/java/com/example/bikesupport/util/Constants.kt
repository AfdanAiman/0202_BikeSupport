package com.example.bikesupport.util

object Constants {
    // Base URL untuk Emulator Android mengakses localhost komputer (port 3000)
    // Jika menguji di perangkat fisik via USB, jalankan `adb reverse tcp:3000 tcp:3000`
    // lalu ganti ke "http://127.0.0.1:3000" atau IP lokal komputer Anda.
    const val SERVER_HOST_URL = "http://10.0.2.2:3000"
    const val BASE_API_URL = "$SERVER_HOST_URL/api/"

    // Konstanta peran pengguna (harus persis dengan database PostgreSQL)
    const val ROLE_ADMIN = "Admin"
    const val ROLE_CUSTOMER = "Customer"

    // Konstanta status akun pengguna
    const val USER_STATUS_ACTIVE = "Aktif"
    const val USER_STATUS_INACTIVE = "Nonaktif"

    // Konstanta status pesanan sesuai alur SRS & backend /api/orders
    const val ORDER_STATUS_PENDING_PAYMENT = "Menunggu Pembayaran"
    const val ORDER_STATUS_PENDING_VERIFICATION = "Menunggu Verifikasi"
    const val ORDER_STATUS_PROCESSING = "Diproses"
    const val ORDER_STATUS_SHIPPED = "Dikirim"
    const val ORDER_STATUS_COMPLETED = "Selesai"
    const val ORDER_STATUS_CANCELLED = "Dibatalkan"

    val ALL_ORDER_STATUSES = listOf(
        ORDER_STATUS_PENDING_PAYMENT,
        ORDER_STATUS_PENDING_VERIFICATION,
        ORDER_STATUS_PROCESSING,
        ORDER_STATUS_SHIPPED,
        ORDER_STATUS_COMPLETED,
        ORDER_STATUS_CANCELLED
    )

    // Konstanta tipe mutasi stok (/api/stock-movements)
    const val STOCK_TYPE_IN = "MASUK"
    const val STOCK_TYPE_OUT = "KELUAR"

    // Informasi rekening resmi toko untuk metode Transfer Bank pada Checkout
    const val STORE_BANK_NAME = "Bank BCA"
    const val STORE_ACCOUNT_NUMBER = "1234-5678-90"
    const val STORE_ACCOUNT_HOLDER = "BikeSupport Store"

    // Nama subfolder penyimpanan gambar lokal pada context.filesDir
    const val LOCAL_IMAGE_DIR = "bikesupport_files"
}