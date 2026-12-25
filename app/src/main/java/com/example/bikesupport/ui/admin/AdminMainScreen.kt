package com.example.bikesupport.ui.admin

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
import com.example.bikesupport.navigation.BikeSupportBottomBar
import com.example.bikesupport.navigation.Routes
import com.example.bikesupport.navigation.adminBottomNavItems
import com.example.bikesupport.ui.admin.dashboard.AdminDashboardScreen
import com.example.bikesupport.ui.admin.order.AdminOrderScreen
import com.example.bikesupport.ui.admin.product.AdminProductScreen
import com.example.bikesupport.ui.profile.ProfileScreen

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
                items = adminBottomNavItems,
                currentRoute = currentRoute,
                onItemClick = { item -> navigateToTab(item.route) }
            )
        }
    ) { innerPadding ->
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
                    onNavigateToOrders = { navigateToTab(Routes.ADMIN_ORDERS) },
                    onNavigateToUsers = onNavigateToUsers
                )
            }

            composable(Routes.ADMIN_PRODUCTS) {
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