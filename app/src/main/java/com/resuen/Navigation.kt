package com.resuen

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.resuen.auth.AuthViewModel
import com.resuen.auth.LoginScreen
import com.resuen.auth.SignUpScreen
import com.resuen.auth.SplashScreen
import com.resuen.enhance.EnhanceViewModel
import com.resuen.enhance.ResultScreen
import com.resuen.history.HistoryScreen
import com.resuen.history.HistoryViewModel
import com.resuen.home.HomeScreen
import com.resuen.home.HomeViewModel
import com.resuen.profile.ProfileScreen
import com.resuen.profile.ProfileViewModel

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Login : Screen("login")
    object SignUp : Screen("signup")
    object Main : Screen("main")
    object Result : Screen("result")
}

sealed class TabScreen(val route: String, val title: String, val iconRes: Int) {
    object Home : TabScreen("home_tab", "Home", android.R.drawable.ic_menu_upload)
    object History : TabScreen("history_tab", "History", android.R.drawable.ic_menu_save)
    object Profile : TabScreen("profile_tab", "Profile", android.R.drawable.ic_menu_myplaces)
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    
    // Shared AuthViewModel at the root levels
    val authViewModel: AuthViewModel = hiltViewModel()
    
    // Shared EnhanceViewModel for matching upload with comparison results
    val enhanceViewModel: EnhanceViewModel = hiltViewModel()

    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route,
        enterTransition = {
            slideIntoContainer(
                AnimatedContentTransitionScope.SlideDirection.Left,
                animationSpec = tween(400)
            )
        },
        exitTransition = {
            slideOutOfContainer(
                AnimatedContentTransitionScope.SlideDirection.Left,
                animationSpec = tween(400)
            )
        },
        popEnterTransition = {
            slideIntoContainer(
                AnimatedContentTransitionScope.SlideDirection.Right,
                animationSpec = tween(400)
            )
        },
        popExitTransition = {
            slideOutOfContainer(
                AnimatedContentTransitionScope.SlideDirection.Right,
                animationSpec = tween(400)
            )
        }
    ) {
        composable(Screen.Splash.route) {
            SplashScreen(
                viewModel = authViewModel,
                onNavigateToHome = {
                    navController.navigate(Screen.Main.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                },
                onNavigateToLogin = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Login.route) {
            LoginScreen(
                viewModel = authViewModel,
                onNavigateToHome = {
                    navController.navigate(Screen.Main.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onNavigateToSignUp = {
                    navController.navigate(Screen.SignUp.route)
                }
            )
        }

        composable(Screen.SignUp.route) {
            SignUpScreen(
                viewModel = authViewModel,
                onNavigateToHome = {
                    navController.navigate(Screen.Main.route) {
                        popUpTo(Screen.SignUp.route) { inclusive = true }
                    }
                },
                onNavigateToLogin = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.SignUp.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Main.route) {
            MainTabsContainer(
                authViewModel = authViewModel,
                enhanceViewModel = enhanceViewModel,
                onNavigateToResult = {
                    navController.navigate(Screen.Result.route)
                },
                onSignOut = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Main.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Result.route) {
            ResultScreen(
                viewModel = enhanceViewModel,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}

@Composable
fun MainTabsContainer(
    authViewModel: AuthViewModel,
    enhanceViewModel: EnhanceViewModel,
    onNavigateToResult: () -> Unit,
    onSignOut: () -> Unit
) {
    val tabNavController = rememberNavController()
    
    val items = listOf(
        TabScreen.Home,
        TabScreen.History,
        TabScreen.Profile
    )

    Scaffold(
        bottomBar = {
            val navBackStackEntry by tabNavController.currentBackStackEntryAsState()
            val currentRoute = navBackStackEntry?.destination?.route
            
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp
            ) {
                items.forEach { item ->
                    NavigationBarItem(
                        icon = {
                            Icon(
                                painter = painterResource(id = item.iconRes),
                                contentDescription = item.title,
                                modifier = Modifier.size(24.dp)
                            )
                        },
                        label = {
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp)
                            )
                        },
                        selected = currentRoute == item.route,
                        onClick = {
                            if (currentRoute != item.route) {
                                tabNavController.navigate(item.route) {
                                    popUpTo(tabNavController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                            unselectedTextColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    )
                }
            }
        }
    ) { paddingValues ->
        val homeViewModel: HomeViewModel = hiltViewModel()
        val historyViewModel: HistoryViewModel = hiltViewModel()
        val profileViewModel: ProfileViewModel = hiltViewModel()

        NavHost(
            navController = tabNavController,
            startDestination = TabScreen.Home.route,
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            enterTransition = {
                slideIntoContainer(
                    AnimatedContentTransitionScope.SlideDirection.Up,
                    animationSpec = tween(300)
                )
            },
            exitTransition = {
                slideOutOfContainer(
                    AnimatedContentTransitionScope.SlideDirection.Down,
                    animationSpec = tween(300)
                )
            }
        ) {
            composable(TabScreen.Home.route) {
                HomeScreen(
                    homeViewModel = homeViewModel,
                    enhanceViewModel = enhanceViewModel,
                    onNavigateToResult = onNavigateToResult
                )
            }

            composable(TabScreen.History.route) {
                HistoryScreen(
                    historyViewModel = historyViewModel,
                    enhanceViewModel = enhanceViewModel,
                    onNavigateToResult = onNavigateToResult
                )
            }

            composable(TabScreen.Profile.route) {
                ProfileScreen(
                    profileViewModel = profileViewModel,
                    historyViewModel = historyViewModel,
                    authViewModel = authViewModel,
                    onSignOutSuccess = onSignOut
                )
            }
        }
    }
}
