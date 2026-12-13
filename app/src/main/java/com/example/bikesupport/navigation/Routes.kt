package com.example.bikesupport.navigation

/**
 * Daftar alamat rute (route) untuk Navigation Compose.
 * Dipusatkan di satu objek agar tidak terjadi salah ketik string rute antar layar.
 */
object Routes {
    // Modul Autentikasi
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val REGISTER = "register"

    // Layar Tujuan Berdasarkan Peran
    const val ADMIN_HOME = "admin_home"
    const val CUSTOMER_HOME = "customer_home"
}