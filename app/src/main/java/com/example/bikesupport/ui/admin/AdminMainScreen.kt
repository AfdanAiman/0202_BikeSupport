package com.example.bikesupport.ui.admin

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
import com.example.bikesupport.navigation.BikeSupportBottomBar
import com.example.bikesupport.navigation.Routes
import com.example.bikesupport.navigation.adminBottomNavItems
import com.example.bikesupport.ui.admin.dashboard.AdminDashboardScreen
import com.example.bikesupport.ui.admin.order.AdminOrderScreen
import com.example.bikesupport.ui.admin.product.AdminProductScreen
import com.example.bikesupport.ui.profile.ProfileScreen
import com.example.bikesupport.ui.theme.BikeBackgroundLight

/**
 * Wadah navigasi utama khusus peran Admin (memenuhi pemisahan rute peran REQ-AUTH-05).
 *
 * Cara kerja & konsep Nested Navigation di Jetpack Compose:
 * - Layar ini memiliki `tabNavController` sendiri yang terpisah dari NavController utama di
 *   `BikeSupportNavGraph`, sehingga pergantian 4 tab bawah (Dashboard, Produk, Pesanan, Profil)
 *   tidak menumpuk back stack layar penuh.
 * - Layar sekunder Admin yang membuka halaman penuh (Kategori, Stok, Pengguna, Berkas Tersimpan)
 *   diteruskan lewat callback ke NavController utama.
 */
@Composable
fun AdminMainScreen(
    userName: String,
    userEmail: String,
    userRole: String,
    onNavigateToCategories: () -> Unit,
    onNavigateToProducts: () -> Unit,
    onNavigateToStock: () -> Unit,
    onNavigateToUsers: () -> Unit,
    onNavigateToSavedFiles: () -> Unit,
    onLogout: () -> Unit
) {
    val tabNavController = rememberNavController()
    // Mengamati rute tab yang sedang aktif agar ikon & pil aktif pada BottomBar otomatis sinkron.
    val navBackStackEntry by tabNavController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Scaffold(
        containerColor = BikeBackgroundLight,
        bottomBar = {
            BikeSupportBottomBar(
                items = adminBottomNavItems,
                currentRoute = currentRoute,
                onItemClick = { item ->
                    navigateToAdminTab(tabNavController, item.route)
                }
            )
        }
    ) { innerPadding ->
        // Hanya memakai bottom padding karena setiap layar tab sudah memiliki TopBar sendiri.
        NavHost(
            navController = tabNavController,
            startDestination = Routes.ADMIN_DASHBOARD,
            modifier = Modifier.padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            composable(Routes.ADMIN_DASHBOARD) {
                AdminDashboardScreen(
                    adminName = userName,
                    onNavigateToCategories = onNavigateToCategories,
                    onNavigateToProducts = onNavigateToProducts,
                    onNavigateToStock = onNavigateToStock,
                    onNavigateToOrders = {
                        navigateToAdminTab(tabNavController, Routes.ADMIN_ORDERS)
                    },
                    onNavigateToUsers = onNavigateToUsers
                )
            }

            composable(Routes.ADMIN_PRODUCTS) {
                // `onNavigateBack = null` karena diakses sebagai tab utama, bukan halaman detail.
                AdminProductScreen(onNavigateBack = null)
            }

            composable(Routes.ADMIN_ORDERS) {
                AdminOrderScreen(onNavigateBack = null)
            }

            composable(Routes.PROFILE) {
                ProfileScreen(
                    fallbackName = userName,
                    fallbackEmail = userEmail,
                    fallbackRole = userRole,
                    onNavigateToSavedFiles = onNavigateToSavedFiles,
                    onLogout = onLogout
                )
            }
        }
    }
}

/**
 * Fungsi bantu untuk berpindah antar-tab pada Bottom Navigation Admin dengan perilaku standar Android:
 * - `popUpTo(startDestination) { saveState = true }`: mencegah penumpukan back stack berlebih
 *   sambil menyimpan posisi scroll/state tab yang ditinggalkan.
 * - `launchSingleTop = true`: mencegah layar yang sama dibuat ulang jika tab aktif diketuk lagi.
 * - `restoreState = true`: memulihkan state tab saat pengguna kembali ke tab tersebut.
 */
private fun navigateToAdminTab(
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