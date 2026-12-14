package com.example.bikesupport.navigation

/**
 * Daftar seluruh alamat rute (route) untuk 15 layar BikeSupport.
 */
object Routes {
    // Modul Autentikasi
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val REGISTER = "register"

    // Wadah Utama Peran (menampung Bottom Navigation)
    const val ADMIN_HOME = "admin_home"
    const val CUSTOMER_HOME = "customer_home"

    // Tab Bottom Navigation — Admin
    const val ADMIN_DASHBOARD = "admin_dashboard"
    const val ADMIN_PRODUCTS = "admin_products"
    const val ADMIN_ORDERS = "admin_orders"

    // Sub-Layar Admin (diakses dari Dashboard / Produk)
    const val ADMIN_CATEGORIES = "admin_categories"
    const val ADMIN_STOCK = "admin_stock"
    const val ADMIN_USERS = "admin_users"
    const val ADMIN_PRODUCT_FORM = "admin_product_form?productId={productId}"

    // Tab Bottom Navigation — Customer
    const val CUSTOMER_CATALOG = "customer_catalog"
    const val CUSTOMER_CART = "customer_cart"
    const val CUSTOMER_ORDERS = "customer_orders"

    // Sub-Layar Customer
    const val CUSTOMER_PRODUCT_DETAIL = "customer_product_detail/{productId}"
    const val CUSTOMER_ORDER_DETAIL = "customer_order_detail/{orderId}"

    // Fitur Umum (Profil & Berkas Lokal)
    const val PROFILE = "profile"
    const val SAVED_FILES = "saved_files"

    // Helper pembentuk rute berparameter
    fun adminProductForm(productId: Int? = null): String {
        return if (productId != null) {
            "admin_product_form?productId=$productId"
        } else {
            "admin_product_form"
        }
    }

    fun customerProductDetail(productId: Int): String = "customer_product_detail/$productId"

    fun customerOrderDetail(orderId: Int): String = "customer_order_detail/$orderId"
}