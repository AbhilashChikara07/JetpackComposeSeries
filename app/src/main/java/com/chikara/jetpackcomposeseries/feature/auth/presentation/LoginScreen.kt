package com.chikara.jetpackcomposeseries.feature.auth.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chikara.jetpackcomposeseries.R
import com.chikara.jetpackcomposeseries.core.common.Logger
import com.chikara.jetpackcomposeseries.core.designsystem.components.CommonButton
import com.chikara.jetpackcomposeseries.core.designsystem.components.CommonOutlinedTextField
import com.chikara.jetpackcomposeseries.core.designsystem.components.CommonTextView
import com.chikara.jetpackcomposeseries.core.designsystem.components.LoadingIndicator
import com.chikara.jetpackcomposeseries.core.designsystem.components.toDisplayMessage
import com.chikara.jetpackcomposeseries.core.designsystem.theme.AppTypography

private const val TAG = "LoginScreen"

@Composable
fun LoginScreen(
    authViewModel: AuthViewModel,
    onNavigateToHome: () -> Unit,
    onNavigateToSignup: () -> Unit
) {
    val statusBarColor = colorResource(R.color.purple_100)
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val snackBarHostState = remember { SnackbarHostState() }
    val uiState by authViewModel.uiState.collectAsStateWithLifecycle()
    val scrollState = rememberScrollState()

    val errorMessage = (uiState as? AuthUiState.Error)?.error?.toDisplayMessage()

    LaunchedEffect(uiState) {
        when (uiState) {
            is AuthUiState.Authenticated -> onNavigateToHome()
            is AuthUiState.Error -> {
                errorMessage?.let { snackBarHostState.showSnackbar(message = it) }
            }
            else -> Unit
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(statusBarColor)
            .imePadding()
            .navigationBarsPadding()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .verticalScroll(scrollState)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(R.string.login),
                style = AppTypography.headlineLarge[30]!!,
                color = colorResource(R.color.purple_700)
            )

            CommonOutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = stringResource(R.string.email),
                keyboardType = KeyboardType.Email
            )

            CommonOutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = stringResource(R.string.password),
                keyboardType = KeyboardType.Password
            )

            Spacer(modifier = Modifier.height(45.dp))

            CommonButton(
                textResId = R.string.login,
                onClick = { authViewModel.login(email, password) }
            )

            CommonTextView(
                text = stringResource(R.string.or),
                style = AppTypography.headlineLarge[12]!!,
                color = colorResource(R.color.purple_700)
            )

            CommonTextView(
                text = stringResource(R.string.signup),
                style = AppTypography.headlineLarge[16]!!,
                color = colorResource(R.color.purple_700),
                modifier = Modifier.clickable {
                    Logger.d(TAG, "Navigate to Signup")
                    onNavigateToSignup()
                }
            )
        }

        SnackbarHost(
            hostState = snackBarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 16.dp)
        )

        if (uiState is AuthUiState.Loading) {
            LoadingIndicator()
        }
    }
}
