package com.example.hargaloka.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.hargaloka.AppContainer
import com.example.hargaloka.ui.screens.CategoryScreen
import com.example.hargaloka.ui.screens.HomeScreen
import com.example.hargaloka.ui.screens.LoginScreen
import com.example.hargaloka.ui.screens.ProductDetailScreen
import com.example.hargaloka.ui.screens.ProfileScreen
import com.example.hargaloka.ui.screens.RegisterScreen
import com.example.hargaloka.ui.screens.ReportFormScreen
import com.example.hargaloka.ui.screens.ReportListScreen
import com.example.hargaloka.ui.screens.StoreScreen
import com.example.hargaloka.ui.screens.WatchlistScreen
import com.example.hargaloka.viewmodel.hasSession
import kotlinx.coroutines.launch

// Daftar rute (SRS subbab 4.1)
object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val HOME = "home"
    const val PRODUCT = "product/{id}"
    const val REPORTS = "reports"
    const val REPORT_FORM = "reports/form?id={id}"
    const val STORES = "stores"
    const val CATEGORIES = "categories"
    const val WATCHLIST = "watchlist"
    const val PROFILE = "profile"

    fun product(id: Int) = "product/$id"
    fun reportForm(id: Int = -1) = "reports/form?id=$id"
}

private data class Tab(val route: String, val label: String, val icon: ImageVector)

private val tabs = listOf(
    Tab(Routes.HOME, "Beranda", Icons.Default.Home),
    Tab(Routes.REPORTS, "Laporan", Icons.AutoMirrored.Filled.List),
    Tab(Routes.WATCHLIST, "Watchlist", Icons.Default.Favorite),
    Tab(Routes.PROFILE, "Profil", Icons.Default.Person)
)

@Composable
fun AppNavigation(container: AppContainer) {
    val navController = rememberNavController()
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var startDestination by remember { mutableStateOf<String?>(null) }

    // Sudah login -> langsung ke Beranda, belum -> Login (REQ-AUT-08)
    LaunchedEffect(Unit) {
        startDestination = if (hasSession(container.tokenStore)) Routes.HOME else Routes.LOGIN
    }
    // Refresh token gagal -> kembali ke Login (REQ-AUT-07)
    LaunchedEffect(startDestination) {
        if (startDestination != null) {
            container.sessionExpired.collect {
                navController.navigate(Routes.LOGIN) { popUpTo(0) { inclusive = true } }
                scope.launch { snackbar.showSnackbar("Sesi berakhir, silakan login kembali") }
            }
        }
    }

    val start = startDestination
    if (start == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        return
    }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = {
            if (tabs.any { it.route == currentRoute }) {
                NavigationBar {
                    tabs.forEach { tab ->
                        NavigationBarItem(
                            selected = currentRoute == tab.route,
                            onClick = {
                                navController.navigate(tab.route) {
                                    popUpTo(Routes.HOME) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) }
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(navController = navController, startDestination = start, modifier = Modifier.padding(padding)) {

            composable(Routes.LOGIN) {
                LoginScreen(
                    container = container,
                    onLoggedIn = {
                        navController.navigate(Routes.HOME) { popUpTo(Routes.LOGIN) { inclusive = true } }
                    },
                    onGoRegister = { navController.navigate(Routes.REGISTER) }
                )
            }
            composable(Routes.REGISTER) {
                RegisterScreen(
                    container = container,
                    onBack = { navController.popBackStack() },
                    onRegistered = {
                        navController.popBackStack()
                        scope.launch { snackbar.showSnackbar("Registrasi berhasil, silakan login") }
                    }
                )
            }
            composable(Routes.HOME) {
                HomeScreen(container, snackbar, onProductClick = { navController.navigate(Routes.product(it)) })
            }
            composable(Routes.PRODUCT, arguments = listOf(navArgument("id") { type = NavType.IntType })) { entry ->
                val id = entry.arguments?.getInt("id") ?: 0
                ProductDetailScreen(
                    container = container,
                    productId = id,
                    snackbar = snackbar,
                    onBack = { navController.popBackStack() },
                    onReport = { productId ->
                        navController.currentBackStackEntry?.savedStateHandle?.set("productId", productId)
                        navController.navigate(Routes.reportForm())
                    }
                )
            }
            composable(Routes.REPORTS) {
                ReportListScreen(
                    container = container,
                    snackbar = snackbar,
                    onAdd = { navController.navigate(Routes.reportForm()) },
                    onEdit = { navController.navigate(Routes.reportForm(it)) }
                )
            }
            composable(
                Routes.REPORT_FORM,
                arguments = listOf(navArgument("id") { type = NavType.IntType; defaultValue = -1 })
            ) { entry ->
                val id = entry.arguments?.getInt("id") ?: -1
                val preset = navController.previousBackStackEntry?.savedStateHandle?.get<Int>("productId")
                ReportFormScreen(
                    container = container,
                    reportId = id,
                    presetProductId = preset,
                    snackbar = snackbar,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Routes.STORES) { StoreScreen(container, snackbar, onBack = { navController.popBackStack() }) }
            composable(Routes.CATEGORIES) { CategoryScreen(container, snackbar, onBack = { navController.popBackStack() }) }
            composable(Routes.WATCHLIST) { WatchlistScreen(container, snackbar) }
            composable(Routes.PROFILE) {
                ProfileScreen(
                    container = container,
                    onStores = { navController.navigate(Routes.STORES) },
                    onCategories = { navController.navigate(Routes.CATEGORIES) },
                    onLoggedOut = {
                        navController.navigate(Routes.LOGIN) { popUpTo(0) { inclusive = true } }
                    }
                )
            }
        }
    }
}
