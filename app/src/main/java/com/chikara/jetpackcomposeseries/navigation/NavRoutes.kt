package com.chikara.jetpackcomposeseries.navigation

sealed class NavRoutes(val route: String) {
    data object SplashScreen : NavRoutes("splash_screen")
    data object LoginScreen : NavRoutes("login_screen")
    data object SignupScreen : NavRoutes("signup_screen")
    data object HomeScreen : NavRoutes("home_screen")
}
