package com.example.bikesupport.ui.customer

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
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
        bottomBar = {
            BikeSupportBottomBar(
                items = customerBottomNavItems,
                currentRoute = currentRoute,
                onItemClick = { item -> navigateToTab(item.route) }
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
                ProfileScreen(
                    fallbackName = userName,
                    fallbackEmail = userEmail,
                    fallbackRole = userRole,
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