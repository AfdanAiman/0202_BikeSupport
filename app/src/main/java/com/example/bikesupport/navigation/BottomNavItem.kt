package com.example.bikesupport.navigation

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bikesupport.R
import com.example.bikesupport.ui.theme.BikeBluePrimary
import com.example.bikesupport.ui.theme.BikeBlueSoft
import com.example.bikesupport.ui.theme.BikeBorderLight
import com.example.bikesupport.ui.theme.BikeOnSurfaceVariantLight
import com.example.bikesupport.ui.theme.BikePlaceholderLight
import com.example.bikesupport.ui.theme.BikeSurfaceLight
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Model konfigurasi untuk satu item pada Bottom Navigation Bar.
 *
 * Penjelasan properti:
 * - `route`: alamat rute Navigation Compose yang dituju saat tab ditekan.
 * - `labelRes`: ID string di `strings.xml` (dijaga `@StringRes` agar type-safe dan mudah diterjemahkan).
 * - `selectedIcon` & `unselectedIcon`: pasangan ikon solid (aktif) dan outline (tidak aktif)
 *   agar status tab aktif mudah dikenali secara visual.
 */
data class BottomNavItem(
    val route: String,
    @StringRes val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

/**
 * Daftar 4 tab navigasi utama khusus peran Admin.
 * Dipakai oleh `AdminMainScreen` sehingga Admin hanya melihat modul operasional toko.
 */
val adminBottomNavItems = listOf(
    BottomNavItem(
        route = Routes.ADMIN_DASHBOARD,
        labelRes = R.string.nav_dashboard,
        selectedIcon = Icons.Filled.Dashboard,
        unselectedIcon = Icons.Outlined.Dashboard
    ),
    BottomNavItem(
        route = Routes.ADMIN_PRODUCTS,
        labelRes = R.string.nav_products,
        selectedIcon = Icons.Filled.Inventory2,
        unselectedIcon = Icons.Outlined.Inventory2
    ),
    BottomNavItem(
        route = Routes.ADMIN_ORDERS,
        labelRes = R.string.nav_orders,
        selectedIcon = Icons.Filled.ReceiptLong,
        unselectedIcon = Icons.Outlined.ReceiptLong
    ),
    BottomNavItem(
        route = Routes.PROFILE,
        labelRes = R.string.nav_profile,
        selectedIcon = Icons.Filled.Person,
        unselectedIcon = Icons.Outlined.Person
    )
)

/**
 * Daftar 4 tab navigasi utama khusus peran Customer.
 * Dipakai oleh `CustomerMainScreen` agar rute belanja terisolasi dari layar Admin (REQ-AUTH-05).
 */
val customerBottomNavItems = listOf(
    BottomNavItem(
        route = Routes.CUSTOMER_CATALOG,
        labelRes = R.string.nav_catalog,
        selectedIcon = Icons.Filled.Storefront,
        unselectedIcon = Icons.Outlined.Storefront
    ),
    BottomNavItem(
        route = Routes.CUSTOMER_CART,
        labelRes = R.string.nav_cart,
        selectedIcon = Icons.Filled.ShoppingCart,
        unselectedIcon = Icons.Outlined.ShoppingCart
    ),
    BottomNavItem(
        route = Routes.CUSTOMER_ORDERS,
        labelRes = R.string.nav_orders,
        selectedIcon = Icons.Filled.ReceiptLong,
        unselectedIcon = Icons.Outlined.ReceiptLong
    ),
    BottomNavItem(
        route = Routes.PROFILE,
        labelRes = R.string.nav_profile,
        selectedIcon = Icons.Filled.Person,
        unselectedIcon = Icons.Outlined.Person
    )
)

/**
 * Komponen Bottom Navigation Bar pakai ulang untuk Admin dan Customer.
 *
 * Cara kerja & penyesuaian visual Figma:
 * - Dibungkus `Column` dengan `HorizontalDivider` 1dp di sisi atas sebagai garis pembatas halus.
 * - `tonalElevation = 0.dp` mematikan warna tint otomatis Material 3 agar permukaan tetap putih bersih.
 * - `indicatorColor = BikeBlueSoft` membentuk kapsul biru muda di belakang ikon tab yang aktif.
 * - Menerima daftar `items` dan `currentRoute` (pattern state hoisting) sehingga komponen ini
 *   tidak terikat ke NavController tertentu dan mudah dipakai ulang.
 */
@Composable
fun BikeSupportBottomBar(
    items: List<BottomNavItem>,
    currentRoute: String?,
    onItemClick: (BottomNavItem) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        // Garis tipis pemisah antara konten layar dan navigasi bawah.
        HorizontalDivider(
            thickness = 1.dp,
            color = BikeBorderLight
        )

        NavigationBar(
            containerColor = BikeSurfaceLight,
            tonalElevation = 0.dp,
            windowInsets = NavigationBarDefaults.windowInsets
        ) {
            items.forEach { item ->
                val selected = currentRoute == item.route
                val label = stringResource(item.labelRes)

                NavigationBarItem(
                    selected = selected,
                    onClick = { onItemClick(item) },
                    icon = {
                        Icon(
                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                            contentDescription = label
                        )
                    },
                    label = {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 11.sp,
                                letterSpacing = 0.1.sp
                            ),
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = BikeBluePrimary,
                        selectedTextColor = BikeBluePrimary,
                        indicatorColor = BikeBlueSoft,
                        unselectedIconColor = BikePlaceholderLight,
                        unselectedTextColor = BikeOnSurfaceVariantLight
                    )
                )
            }
        }
    }
}