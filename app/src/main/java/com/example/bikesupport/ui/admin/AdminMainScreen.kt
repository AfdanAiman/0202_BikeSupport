package com.example.bikesupport.ui.admin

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
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.ReceiptLong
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
import com.example.bikesupport.navigation.BikeSupportBottomBar
import com.example.bikesupport.navigation.Routes
import com.example.bikesupport.navigation.adminBottomNavItems
import com.example.bikesupport.ui.admin.product.AdminProductScreen
import com.example.bikesupport.ui.common.BadgeType
import com.example.bikesupport.ui.common.BikeSupportTopBar
import com.example.bikesupport.ui.common.ConfirmActionDialog
import com.example.bikesupport.ui.common.EmptyStateView
import com.example.bikesupport.ui.common.StatusBadge
import androidx.compose.material.icons.filled.SwapVert
import com.example.bikesupport.ui.admin.order.AdminOrderScreen
import androidx.compose.material.icons.filled.People

@Composable
fun AdminMainScreen(
    userName: String,
    userEmail: String,
    userRole: String,
    onNavigateToCategories: () -> Unit,
    onNavigateToProducts: () -> Unit,
    onNavigateToStock: () -> Unit,
    onNavigateToUsers: () -> Unit,
    onLogout: () -> Unit
) {
    val tabNavController = rememberNavController()
    val navBackStackEntry by tabNavController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val currentTitle = when (currentRoute) {
        Routes.ADMIN_PRODUCTS -> stringResource(R.string.nav_products)
        Routes.ADMIN_ORDERS -> stringResource(R.string.nav_orders)
        Routes.PROFILE -> stringResource(R.string.nav_profile)
        else -> stringResource(R.string.nav_dashboard)
    }

    val hasOwnTopBar = currentRoute == Routes.ADMIN_PRODUCTS || currentRoute == Routes.ADMIN_ORDERS

    Scaffold(
        topBar = {
            if (!hasOwnTopBar) {
                BikeSupportTopBar(title = currentTitle)
            }
        },
        bottomBar = {
            BikeSupportBottomBar(
                items = adminBottomNavItems,
                currentRoute = currentRoute,
                onItemClick = { item ->
                    tabNavController.navigate(item.route) {
                        popUpTo(tabNavController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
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
            startDestination = Routes.ADMIN_DASHBOARD,
            modifier = navHostModifier
        ) {
            composable(Routes.ADMIN_DASHBOARD) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(dimensionResource(R.dimen.padding_large)),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Dashboard Admin",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_small)))
                    Text(
                        text = "Pintasan Manajemen Toko",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_large)))
                    OutlinedButton(
                        onClick = onNavigateToCategories,
                        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius_medium)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(dimensionResource(R.dimen.button_height))
                    ) {
                        Icon(imageVector = Icons.Default.Category, contentDescription = null)
                        Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_small)))
                        Text(text = stringResource(R.string.title_admin_categories))
                    }
                    Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_small)))
                    OutlinedButton(
                        onClick = onNavigateToProducts,
                        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius_medium)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(dimensionResource(R.dimen.button_height))
                    ) {
                        Icon(imageVector = Icons.Default.Inventory2, contentDescription = null)
                        Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_small)))
                        Text(text = stringResource(R.string.title_admin_products))
                    }
                    Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_small)))
                    OutlinedButton(
                        onClick = onNavigateToStock,
                        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius_medium)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(dimensionResource(R.dimen.button_height))
                    ) {
                        Icon(imageVector = Icons.Default.SwapVert, contentDescription = null)
                        Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_small)))
                        Text(text = stringResource(R.string.title_admin_stock))
                    }

                    Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_small)))
                    OutlinedButton(
                        onClick = onNavigateToUsers,
                        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius_medium)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(dimensionResource(R.dimen.button_height))
                    ) {
                        Icon(imageVector = Icons.Default.People, contentDescription = null)
                        Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_small)))
                        Text(text = stringResource(R.string.title_admin_users))
                    }
                }
            }

            composable(Routes.ADMIN_PRODUCTS) {
                AdminProductScreen(onNavigateBack = null)
            }

            composable(Routes.ADMIN_ORDERS) {
                AdminOrderScreen(onNavigateBack = null)
            }

            composable(Routes.PROFILE) {
                AdminProfilePlaceholder(
                    userName = userName,
                    userEmail = userEmail,
                    userRole = userRole,
                    onLogout = onLogout
                )
            }
        }
    }
}

@Composable
private fun AdminProfilePlaceholder(
    userName: String,
    userEmail: String,
    userRole: String,
    onLogout: () -> Unit
) {
    var showLogoutDialog by rememberSaveable { mutableStateOf(false) }

    if (showLogoutDialog) {
        ConfirmActionDialog(
            title = "Keluar dari Akun?",
            message = "Sesi Admin Anda akan dihapus dari perangkat ini.",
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
        StatusBadge(text = userRole, type = BadgeType.INFO)

        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_xl)))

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