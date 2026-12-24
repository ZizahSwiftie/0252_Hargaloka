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
import com.example.hargaloka.ui.screens.RegisterScreen
import com.example.hargaloka.ui.theme.HargalokaTheme
import com.example.hargaloka.ui.viewmodel.AuthViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            HargalokaTheme {
                Surface(color = MaterialTheme.colorScheme.background) {
                    val navController = rememberNavController()
                    val authViewModel: AuthViewModel = viewModel()
                    val uiState by authViewModel.uiState.collectAsState()

                    val startRoute = if (uiState.isLoggedIn) "home" else "login"

                    NavHost(
                        navController = navController,
                        startDestination = startRoute
                    ) {
                        composable("login") {
                            LoginScreen(
                                uiState = uiState,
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
                                uiState = uiState,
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
                                user = uiState.currentUser,
                                onLogoutClick = { authViewModel.logout() }
                            )
                        }
                    }
                }
            }
        }
    }
}