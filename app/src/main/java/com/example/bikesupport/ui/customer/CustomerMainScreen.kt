package com.example.bikesupport.ui.customer

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.bikesupport.R
import com.example.bikesupport.data.local.CartManager
import com.example.bikesupport.navigation.BikeSupportBottomBar
import com.example.bikesupport.navigation.Routes
import com.example.bikesupport.navigation.customerBottomNavItems
import com.example.bikesupport.ui.common.BadgeType
import com.example.bikesupport.ui.common.BikeSupportTopBar
import com.example.bikesupport.ui.common.ConfirmActionDialog
import com.example.bikesupport.ui.common.StatusBadge
import com.example.bikesupport.ui.customer.cart.CustomerCartScreen
import com.example.bikesupport.ui.customer.catalog.CustomerCatalogScreen
import com.example.bikesupport.ui.customer.order.CustomerOrderScreen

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

    val currentTitle = when (currentRoute) {
        Routes.CUSTOMER_CART -> stringResource(R.string.nav_cart)
        Routes.CUSTOMER_ORDERS -> stringResource(R.string.nav_orders)
        Routes.PROFILE -> stringResource(R.string.nav_profile)
        else -> stringResource(R.string.nav_catalog)
    }

    val hasOwnTopBar = currentRoute == Routes.CUSTOMER_CATALOG ||
            currentRoute == Routes.CUSTOMER_CART ||
            currentRoute == Routes.CUSTOMER_ORDERS

    val navigateToTab: (String) -> Unit = { route ->
        tabNavController.navigate(route) {
            popUpTo(tabNavController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        topBar = {
            if (!hasOwnTopBar) {
                BikeSupportTopBar(title = currentTitle)
            }
        },
        bottomBar = {
            BikeSupportBottomBar(
                items = customerBottomNavItems,
                currentRoute = currentRoute,
                onItemClick = { item -> navigateToTab(item.route) }
            )
        }
    ) { innerPadding ->
        val navHostModifier = if (hasOwnTopBar) {
            Modifier.padding(bottom = innerPadding.calculateBottomPadding())
        } else {
            Modifier.padding(innerPadding)
        }

        NavHost(
            navController = tabNavController,
            startDestination = Routes.CUSTOMER_CATALOG,
            modifier = navHostModifier
        ) {
            composable(Routes.CUSTOMER_CATALOG) {
                CustomerCatalogScreen(
                    onProductClick = onProductClick
                )
            }

            composable(Routes.CUSTOMER_CART) {
                CustomerCartScreen(
                    onExploreCatalog = { navigateToTab(Routes.CUSTOMER_CATALOG) },
                    onCheckoutSuccess = { navigateToTab(Routes.CUSTOMER_ORDERS) }
                )
            }

            composable(Routes.CUSTOMER_ORDERS) {
                CustomerOrderScreen(
                    onOrderClick = onOrderClick
                )
            }

            composable(Routes.PROFILE) {
                CustomerProfilePlaceholder(
                    userName = userName,
                    userEmail = userEmail,
                    userRole = userRole,
                    onNavigateToSavedFiles = onNavigateToSavedFiles,
                    onLogout = {
                        CartManager.clearCart()
                        onLogout()
                    }
                )
            }
        }
    }
}

@Composable
private fun CustomerProfilePlaceholder(
    userName: String,
    userEmail: String,
    userRole: String,
    onNavigateToSavedFiles: () -> Unit,
    onLogout: () -> Unit
) {
    var showLogoutDialog by rememberSaveable { mutableStateOf(false) }

    if (showLogoutDialog) {
        ConfirmActionDialog(
            title = "Keluar dari Akun?",
            message = "Anda perlu masuk kembali untuk melihat keranjang dan riwayat pesanan.",
            confirmText = stringResource(R.string.btn_logout),
            isDestructive = true,
            onConfirm = {
                showLogoutDialog = false
                onLogout()
            },
            onDismiss = { showLogoutDialog = false }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(dimensionResource(R.dimen.padding_large)),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = userName,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_xs)))
        Text(
            text = userEmail,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_small)))
        StatusBadge(text = userRole, type = BadgeType.SUCCESS)

        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_xl)))

        OutlinedButton(
            onClick = onNavigateToSavedFiles,
            shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius_medium)),
            modifier = Modifier
                .fillMaxWidth()
                .height(dimensionResource(R.dimen.button_height))
        ) {
            Icon(imageVector = Icons.Default.FolderOpen, contentDescription = null)
            Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_small)))
            Text(text = stringResource(R.string.btn_open_saved_files))
        }

        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_small)))

        Button(
            onClick = { showLogoutDialog = true },
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.error
            ),
            shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius_medium)),
            modifier = Modifier
                .fillMaxWidth()
                .height(dimensionResource(R.dimen.button_height))
        ) {
            Text(
                text = stringResource(R.string.btn_logout),
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}