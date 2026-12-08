package com.chikara.jetpackcomposeseries.feature.splash.presentation

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chikara.jetpackcomposeseries.R
import com.chikara.jetpackcomposeseries.core.designsystem.components.toDisplayMessage
import com.chikara.jetpackcomposeseries.core.designsystem.theme.AppTypography
import com.chikara.jetpackcomposeseries.feature.auth.presentation.AuthUiState
import com.chikara.jetpackcomposeseries.feature.auth.presentation.AuthViewModel
import com.google.accompanist.systemuicontroller.rememberSystemUiController
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    authViewModel: AuthViewModel,
    onNavigateToHome: () -> Unit,
    onNavigateToLogin: () -> Unit
) {
    val scale = remember { Animatable(0.1f) }
    val statusBarColor = colorResource(R.color.purple_100)
    val systemUiController = rememberSystemUiController()
    val uiState by authViewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    val errorMessage = (uiState as? AuthUiState.Error)?.error?.toDisplayMessage()

    LaunchedEffect(Unit) {
        systemUiController.setStatusBarColor(
            color = statusBarColor,
            darkIcons = true
        )

        scale.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1200)
        )
        delay(1000)

        when (uiState) {
            is AuthUiState.Authenticated -> onNavigateToHome()
            is AuthUiState.Error -> errorMessage?.let { snackbarHostState.showSnackbar(message = it) }
            is AuthUiState.Unauthenticated -> onNavigateToLogin()
            AuthUiState.Loading -> Unit
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(statusBarColor),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = stringResource(R.string.jetpack_compose_text),
            color = colorResource(R.color.purple_700),
            style = AppTypography.headlineMedium[30]!!
        )
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 16.dp)
        )
    }
}
