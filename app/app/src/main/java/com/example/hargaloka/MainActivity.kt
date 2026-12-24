package com.example.hargaloka

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.hargaloka.ui.screens.HomeScreen
import com.example.hargaloka.ui.screens.LoginScreen
import com.example.hargaloka.ui.screens.ProductDetailScreen
import com.example.hargaloka.ui.screens.ProfileScreen
import com.example.hargaloka.ui.screens.RegisterScreen
import com.example.hargaloka.ui.screens.WatchlistScreen
import com.example.hargaloka.ui.theme.HargalokaTheme
import com.example.hargaloka.ui.viewmodel.AuthViewModel
import com.example.hargaloka.ui.viewmodel.ProductViewModel

data class BottomNavItem(
    val route: String,
    val label: String,
    val icon: ImageVector
)

val bottomNavItems = listOf(
    BottomNavItem("home", "Beranda", Icons.Default.Home),
    BottomNavItem("reports", "Laporan", Icons.Default.List),
    BottomNavItem("watchlist", "Watchlist", Icons.Default.Favorite),
    BottomNavItem("profile", "Profil", Icons.Default.Person)
)

@Composable
fun HargalokaBottomBar(
    navController: NavHostController,
    currentRoute: String?
) {
    NavigationBar {
        bottomNavItems.forEach { item ->
            val selected = currentRoute == item.route
            NavigationBarItem(
                selected = selected,
                onClick = {
                    if (currentRoute != item.route) {
                        navController.navigate(item.route) {
                            popUpTo("home") { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },
                icon = { Icon(item.icon, contentDescription = item.label) },
                label = { Text(item.label) }
            )
        }
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            HargalokaTheme {
                Surface(color = MaterialTheme.colorScheme.background) {
                    val navController = rememberNavController()
                    val authViewModel: AuthViewModel = viewModel()
                    val productViewModel: ProductViewModel = viewModel()

                    val authState by authViewModel.uiState.collectAsState()
                    val productState by productViewModel.uiState.collectAsState()

                    val navBackStackEntry by navController.currentBackStackEntryAsState()
                    val currentRoute = navBackStackEntry?.destination?.route
                    val showBottomBar = currentRoute in listOf("home", "reports", "watchlist", "profile")

                    val startRoute = if (authState.isLoggedIn) "home" else "login"

                    Scaffold(
                        bottomBar = {
                            if (showBottomBar) {
                                HargalokaBottomBar(
                                    navController = navController,
                                    currentRoute = currentRoute
                                )
                            }
                        }
                    ) { innerPadding ->
                        NavHost(
                            navController = navController,
                            startDestination = startRoute,
                            modifier = Modifier.padding(innerPadding)
                        ) {
                            composable("login") {
                                LoginScreen(
                                    uiState = authState,
                                    onLoginClick = { email, password ->
                                        authViewModel.login(email, password)
                                    },
                                    onNavigateToRegister = {
                                        authViewModel.clearMessages()
                                        navController.navigate("register")
                                    }
                                )
                            }
                            composable("register") {
                                RegisterScreen(
                                    uiState = authState,
                                    onRegisterClick = { name, email, password ->
                                        authViewModel.register(name, email, password) {
                                            navController.popBackStack()
                                        }
                                    },
                                    onNavigateToLogin = {
                                        authViewModel.clearMessages()
                                        navController.popBackStack()
                                    }
                                )
                            }
                            composable("home") {
                                HomeScreen(
                                    user = authState.currentUser,
                                    productState = productState,
                                    onSearchChange = { productViewModel.onSearchChange(it) },
                                    onCategorySelect = { productViewModel.onCategorySelected(it) },
                                    onProductClick = { product ->
                                        productViewModel.loadProductDetail(product)
                                        navController.navigate("product_detail")
                                    },
                                    onWatchlistClick = {
                                        productViewModel.loadWatchlist()
                                        navController.navigate("watchlist")
                                    },
                                    onCreateProduct = { name, brand, sizeLabel, categoryId, onSuccess ->
                                        productViewModel.createProduct(name, brand, sizeLabel, categoryId, onSuccess)
                                    },
                                    onCreateStore = { name, address, onSuccess ->
                                        productViewModel.createStore(name, address, onSuccess)
                                    },
                                    onLogoutClick = { authViewModel.logout() }
                                )
                            }
                            composable("product_detail") {
                                ProductDetailScreen(
                                    productState = productState,
                                    onBackClick = { navController.popBackStack() },
                                    onToggleWatchlist = { productId ->
                                        productViewModel.toggleWatchlist(productId)
                                    },
                                    onSubmitReport = { productId, storeId, price, onSuccess ->
                                        productViewModel.submitPriceReport(productId, storeId, price, onSuccess)
                                    }
                                )
                            }
                            composable("watchlist") {
                                WatchlistScreen(
                                    watchlist = productState.watchlist,
                                    onBackClick = { navController.popBackStack() },
                                    onItemClick = { productId ->
                                        val product = productState.products.find { it.id == productId }
                                        if (product != null) {
                                            productViewModel.loadProductDetail(product)
                                            navController.navigate("product_detail")
                                        }
                                    },
                                    onRemoveClick = { productId ->
                                        productViewModel.toggleWatchlist(productId)
                                    }
                                )
                            }
                            composable("profile") {
                                ProfileScreen(
                                    user = authState.currentUser,
                                    onManageStoresClick = { navController.navigate("stores") },
                                    onManageCategoriesClick = { navController.navigate("categories") },
                                    onLogoutClick = {
                                        authViewModel.logout()
                                        navController.navigate("login") {
                                            popUpTo(0) { inclusive = true }
                                        }
                                    }
                                )
                            }
                            composable("reports") {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("Daftar Laporan (segera hadir)")
                                }
                            }
                            composable("stores") {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("Daftar Toko (segera hadir)")
                                }
                            }
                            composable("categories") {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("Daftar Kategori (segera hadir)")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}