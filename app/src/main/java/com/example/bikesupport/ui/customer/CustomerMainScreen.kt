package com.example.bikesupport.ui.customer

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.bikesupport.data.local.CartManager
import com.example.bikesupport.navigation.BikeSupportBottomBar
import com.example.bikesupport.navigation.Routes
import com.example.bikesupport.navigation.customerBottomNavItems
import com.example.bikesupport.ui.customer.cart.CustomerCartScreen
import com.example.bikesupport.ui.customer.catalog.CustomerCatalogScreen
import com.example.bikesupport.ui.customer.order.CustomerOrderScreen
import com.example.bikesupport.ui.profile.ProfileScreen
import com.example.bikesupport.ui.theme.BikeBackgroundLight

/**
 * Wadah navigasi utama khusus peran Customer (memenuhi isolasi rute peran REQ-AUTH-05).
 *
 * Cara kerja & keamanan sesi:
 * - Mengelola 4 tab inti pelanggan (Katalog, Keranjang, Pesanan, Profil) lewat `tabNavController`.
 * - Navigasi ke halaman detail (Detail Produk, Detail Pesanan, Berkas Tersimpan) didelegasikan
 *   ke NavController utama agar layar detail tampil penuh tanpa tertutup BottomBar.
 * - Saat Customer keluar akun, `CartManager.clearCart()` dipanggil sebelum `onLogout()` demi
 *   menjamin isolasi keranjang belanja antar-akun.
 */
@Composable
fun CustomerMainScreen(
    userName: String,
    userEmail: String,
    userRole: String,
    onProductClick: (Int) -> Unit,
    onOrderClick: (Int) -> Unit,
    onNavigateToSavedFiles: () -> Unit,
    onLogout: () -> Unit
) {
    val tabNavController = rememberNavController()
    val navBackStackEntry by tabNavController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Scaffold(
        containerColor = BikeBackgroundLight,
        bottomBar = {
            BikeSupportBottomBar(
                items = customerBottomNavItems,
                currentRoute = currentRoute,
                onItemClick = { item ->
                    navigateToCustomerTab(tabNavController, item.route)
                }
            )
        }
    ) { innerPadding ->
        NavHost(
            navController = tabNavController,
            startDestination = Routes.CUSTOMER_CATALOG,
            modifier = Modifier.padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            composable(Routes.CUSTOMER_CATALOG) {
                CustomerCatalogScreen(
                    onProductClick = onProductClick
                )
            }

            composable(Routes.CUSTOMER_CART) {
                CustomerCartScreen(
                    onExploreCatalog = {
                        navigateToCustomerTab(tabNavController, Routes.CUSTOMER_CATALOG)
                    },
                    onCheckoutSuccess = {
                        navigateToCustomerTab(tabNavController, Routes.CUSTOMER_ORDERS)
                    }
                )
            }

            composable(Routes.CUSTOMER_ORDERS) {
                CustomerOrderScreen(
                    onOrderClick = onOrderClick
                )
            }

            composable(Routes.PROFILE) {
                ProfileScreen(
                    fallbackName = userName,
                    fallbackEmail = userEmail,
                    fallbackRole = userRole,
                    onNavigateToSavedFiles = onNavigateToSavedFiles,
                    onLogout = {
                        // Membersihkan keranjang di memori agar tidak terbawa ke akun pelanggan lain.
                        CartManager.clearCart()
                        onLogout()
                    }
                )
            }
        }
    }
}

/**
 * Fungsi bantu perpindahan tab pada Bottom Navigation Customer.
 * Menyimpan dan memulihkan state tiap tab agar hasil pencarian atau posisi scroll tidak hilang
 * ketika pelanggan berpindah dari Katalog ke Keranjang lalu kembali ke Katalog.
 */
private fun navigateToCustomerTab(
    navController: NavHostController,
    route: String
) {
    navController.navigate(route) {
        popUpTo(navController.graph.findStartDestination().id) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}