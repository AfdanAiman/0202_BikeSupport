package com.example.bikesupport.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.bikesupport.ui.admin.AdminMainScreen
import com.example.bikesupport.ui.admin.category.AdminCategoryScreen
import com.example.bikesupport.ui.admin.product.AdminProductScreen
import com.example.bikesupport.ui.admin.stock.AdminStockScreen
import com.example.bikesupport.ui.admin.user.AdminUserScreen
import com.example.bikesupport.ui.auth.AuthViewModel
import com.example.bikesupport.ui.auth.LoginScreen
import com.example.bikesupport.ui.auth.RegisterScreen
import com.example.bikesupport.ui.auth.SplashScreen
import com.example.bikesupport.ui.customer.CustomerMainScreen
import com.example.bikesupport.ui.customer.catalog.CustomerProductDetailScreen
import com.example.bikesupport.ui.customer.order.CustomerOrderDetailScreen
import com.example.bikesupport.ui.profile.SavedFilesScreen

@Composable
fun BikeSupportNavGraph(
    navController: NavHostController = rememberNavController()
) {
    val context = LocalContext.current
    val authViewModel: AuthViewModel = viewModel(
        factory = AuthViewModel.provideFactory(context)
    )

    NavHost(
        navController = navController,
        startDestination = Routes.SPLASH
    ) {
        composable(Routes.SPLASH) {
            SplashScreen(
                authViewModel = authViewModel,
                onNavigateToLogin = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onNavigateToAdminHome = {
                    navController.navigate(Routes.ADMIN_HOME) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onNavigateToCustomerHome = {
                    navController.navigate(Routes.CUSTOMER_HOME) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(Routes.LOGIN) {
            LoginScreen(
                authViewModel = authViewModel,
                onNavigateToRegister = {
                    navController.navigate(Routes.REGISTER) {
                        launchSingleTop = true
                    }
                },
                onNavigateToAdminHome = {
                    navController.navigate(Routes.ADMIN_HOME) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onNavigateToCustomerHome = {
                    navController.navigate(Routes.CUSTOMER_HOME) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(Routes.REGISTER) {
            RegisterScreen(
                authViewModel = authViewModel,
                onNavigateToLogin = {
                    navController.popBackStack()
                }
            )
        }

        composable(Routes.ADMIN_HOME) {
            val session by authViewModel.userSession.collectAsState()
            AdminMainScreen(
                userName = session.userName,
                userEmail = session.userEmail,
                userRole = session.userRole,
                onNavigateToCategories = {
                    navController.navigate(Routes.ADMIN_CATEGORIES) {
                        launchSingleTop = true
                    }
                },
                onNavigateToProducts = {
                    navController.navigate(Routes.ADMIN_PRODUCTS) {
                        launchSingleTop = true
                    }
                },
                onNavigateToStock = {
                    navController.navigate(Routes.ADMIN_STOCK) {
                        launchSingleTop = true
                    }
                },
                onNavigateToUsers = {
                    navController.navigate(Routes.ADMIN_USERS) {
                        launchSingleTop = true
                    }
                },
                onNavigateToSavedFiles = {
                    navController.navigate(Routes.SAVED_FILES) {
                        launchSingleTop = true
                    }
                },
                onLogout = {
                    authViewModel.logout {
                        navController.navigate(Routes.LOGIN) {
                            popUpTo(navController.graph.id) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                }
            )
        }

        composable(Routes.ADMIN_CATEGORIES) {
            AdminCategoryScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Routes.ADMIN_PRODUCTS) {
            AdminProductScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Routes.ADMIN_STOCK) {
            AdminStockScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Routes.ADMIN_USERS) {
            AdminUserScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Routes.CUSTOMER_HOME) {
            val session by authViewModel.userSession.collectAsState()
            CustomerMainScreen(
                userName = session.userName,
                userEmail = session.userEmail,
                userRole = session.userRole,
                onProductClick = { productId ->
                    navController.navigate(Routes.customerProductDetail(productId)) {
                        launchSingleTop = true
                    }
                },
                onOrderClick = { orderId ->
                    navController.navigate(Routes.customerOrderDetail(orderId)) {
                        launchSingleTop = true
                    }
                },
                onNavigateToSavedFiles = {
                    navController.navigate(Routes.SAVED_FILES) {
                        launchSingleTop = true
                    }
                },
                onLogout = {
                    authViewModel.logout {
                        navController.navigate(Routes.LOGIN) {
                            popUpTo(navController.graph.id) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                }
            )
        }

        composable(
            route = Routes.CUSTOMER_PRODUCT_DETAIL,
            arguments = listOf(
                navArgument("productId") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val productId = backStackEntry.arguments?.getInt("productId") ?: 0
            CustomerProductDetailScreen(
                productId = productId,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.CUSTOMER_ORDER_DETAIL,
            arguments = listOf(
                navArgument("orderId") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val orderId = backStackEntry.arguments?.getInt("orderId") ?: 0
            CustomerOrderDetailScreen(
                orderId = orderId,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Routes.SAVED_FILES) {
            SavedFilesScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}