package com.youkhainda.monetization.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.youkhainda.monetization.presentation.ui.auth.LoginScreen
import com.youkhainda.monetization.presentation.ui.auth.SignupScreen
import com.youkhainda.monetization.presentation.ui.home.DashboardScreen
import com.youkhainda.monetization.presentation.viewmodel.AuthStatusViewModel
import com.youkhainda.monetization.ui.theme.MonetizationTheme
import dagger.hilt.android.AndroidEntryPoint
import timber.log.Timber

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MonetizationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    val authStatusViewModel: AuthStatusViewModel = hiltViewModel()
                    val authStatus by authStatusViewModel.uiState

                    val startDestination = if (authStatus.isLoggedIn) {
                        NavDestination.Dashboard.route
                    } else {
                        NavDestination.Login.route
                    }

                    NavHost(
                        navController = navController,
                        startDestination = startDestination,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        // Authentication Routes
                        composable(NavDestination.Login.route) {
                            LoginScreen(
                                onLoginSuccess = {
                                    Timber.d("Login successful, navigating to dashboard")
                                    navController.navigate(NavDestination.Dashboard.route) {
                                        popUpTo(NavDestination.Login.route) {
                                            inclusive = true
                                        }
                                    }
                                },
                                onNavigateToSignup = {
                                    navController.navigate(NavDestination.Signup.route)
                                }
                            )
                        }

                        composable(NavDestination.Signup.route) {
                            SignupScreen(
                                onSignupSuccess = {
                                    Timber.d("Signup successful, navigating to dashboard")
                                    navController.navigate(NavDestination.Dashboard.route) {
                                        popUpTo(NavDestination.Signup.route) {
                                            inclusive = true
                                        }
                                    }
                                },
                                onNavigateToLogin = {
                                    navController.popBackStack()
                                }
                            )
                        }

                        // Main App Routes
                        composable(NavDestination.Dashboard.route) {
                            DashboardScreen(
                                onNavigateToTask = {
                                    navController.navigate(NavDestination.Tasks.route)
                                },
                                onNavigateToEarnings = {
                                    navController.navigate(NavDestination.Earnings.route)
                                },
                                onNavigateToPayouts = {
                                    navController.navigate(NavDestination.Payouts.route)
                                },
                                onNavigateToSettings = {
                                    navController.navigate(NavDestination.Settings.route)
                                }
                            )
                        }

                        composable(NavDestination.Tasks.route) {
                            // TODO: Implement tasks screen
                            TasksScreen(
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }

                        composable(NavDestination.Earnings.route) {
                            // TODO: Implement earnings screen
                            EarningsScreen(
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }

                        composable(NavDestination.Payouts.route) {
                            // TODO: Implement payouts screen
                            PayoutsScreen(
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }

                        composable(NavDestination.Settings.route) {
                            // TODO: Implement settings screen
                            SettingsScreen(
                                onNavigateBack = { navController.popBackStack() },
                                onLogout = {
                                    authStatusViewModel.logout()
                                    navController.navigate(NavDestination.Login.route) {
                                        popUpTo(NavDestination.Dashboard.route) {
                                            inclusive = true
                                        }
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

// Navigation Routes
sealed class NavDestination(val route: String) {
    object Login : NavDestination("login")
    object Signup : NavDestination("signup")
    object Dashboard : NavDestination("dashboard")
    object Tasks : NavDestination("tasks")
    object Earnings : NavDestination("earnings")
    object Payouts : NavDestination("payouts")
    object Settings : NavDestination("settings")
}

// Placeholder Screens
import androidx.compose.material3.TopAppBar
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.Icons
import androidx.compose.material3.IconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.Scaffold

@Composable
fun TasksScreen(onNavigateBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Available Tasks") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { _ ->
        // TODO: Implement tasks list
    }
}

@Composable
fun EarningsScreen(onNavigateBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Earnings") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { _ ->
        // TODO: Implement earnings details
    }
}

@Composable
fun PayoutsScreen(onNavigateBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Payouts") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { _ ->
        // TODO: Implement payout management
    }
}

@Composable
fun SettingsScreen(onNavigateBack: () -> Unit, onLogout: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { _ ->
        // TODO: Implement settings
    }
}

import androidx.compose.runtime.Composable
