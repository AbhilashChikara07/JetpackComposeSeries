package com.chikara.jetpackcomposeseries.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.chikara.jetpackcomposeseries.core.di.AppContainer
import com.chikara.jetpackcomposeseries.feature.auth.presentation.AuthViewModel
import com.chikara.jetpackcomposeseries.feature.auth.presentation.LoginScreen
import com.chikara.jetpackcomposeseries.feature.auth.presentation.SignupScreen
import com.chikara.jetpackcomposeseries.feature.home.presentation.HomeScreen
import com.chikara.jetpackcomposeseries.feature.splash.presentation.SplashScreen

@Composable
fun AppNavigation(
    appContainer: AppContainer,
    authViewModel: AuthViewModel
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = NavRoutes.SplashScreen.route
    ) {
        composable(
            route = NavRoutes.SplashScreen.route,
            enterTransition = {
                slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Left)
            },
            exitTransition = {
                slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Left)
            }
        ) {
            SplashScreen(
                authViewModel = authViewModel,
                onNavigateToHome = {
                    navController.navigate(NavRoutes.HomeScreen.route) {
                        popUpTo(NavRoutes.SplashScreen.route) { inclusive = true }
                    }
                },
                onNavigateToLogin = {
                    navController.navigate(NavRoutes.LoginScreen.route) {
                        popUpTo(NavRoutes.SplashScreen.route) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = NavRoutes.LoginScreen.route,
            enterTransition = {
                slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Left)
            },
            exitTransition = {
                slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Left)
            },
            popEnterTransition = {
                slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Right)
            },
            popExitTransition = {
                slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Right)
            }
        ) {
            LoginScreen(
                authViewModel = authViewModel,
                onNavigateToHome = {
                    navController.navigate(NavRoutes.HomeScreen.route) {
                        popUpTo(NavRoutes.LoginScreen.route) { inclusive = true }
                    }
                },
                onNavigateToSignup = {
                    navController.navigate(NavRoutes.SignupScreen.route)
                }
            )
        }

        composable(
            route = NavRoutes.SignupScreen.route,
            enterTransition = {
                slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Left)
            },
            exitTransition = {
                slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Left)
            },
            popEnterTransition = {
                slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Right)
            },
            popExitTransition = {
                slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Right)
            }
        ) {
            SignupScreen(
                authViewModel = authViewModel,
                onNavigateToHome = {
                    navController.navigate(NavRoutes.HomeScreen.route) {
                        popUpTo(NavRoutes.LoginScreen.route) { inclusive = true }
                    }
                },
                onNavigateToLogin = {
                    navController.navigate(NavRoutes.LoginScreen.route) {
                        popUpTo(NavRoutes.SignupScreen.route) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = NavRoutes.HomeScreen.route,
            enterTransition = {
                slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Left)
            },
            exitTransition = {
                slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Left)
            }
        ) {
            HomeScreen(
                appContainer = appContainer,
                authViewModel = authViewModel,
                onSignedOut = {
                    navController.navigate(NavRoutes.LoginScreen.route) {
                        popUpTo(NavRoutes.HomeScreen.route) { inclusive = true }
                    }
                }
            )
        }
    }
}
