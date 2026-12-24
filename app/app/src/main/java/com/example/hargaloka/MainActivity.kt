package com.example.hargaloka

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.hargaloka.ui.screens.HomeScreen
import com.example.hargaloka.ui.screens.LoginScreen
import com.example.hargaloka.ui.screens.ProductDetailScreen
import com.example.hargaloka.ui.screens.RegisterScreen
import com.example.hargaloka.ui.screens.WatchlistScreen
import com.example.hargaloka.ui.theme.HargalokaTheme
import com.example.hargaloka.ui.viewmodel.AuthViewModel
import com.example.hargaloka.ui.viewmodel.ProductViewModel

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

                    val startRoute = if (authState.isLoggedIn) "home" else "login"

                    NavHost(
                        navController = navController,
                        startDestination = startRoute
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
                    }
                }
            }
        }
    }
}