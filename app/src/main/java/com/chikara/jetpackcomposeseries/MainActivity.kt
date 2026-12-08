package com.chikara.jetpackcomposeseries

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import com.chikara.jetpackcomposeseries.core.designsystem.theme.JetpackComposeSeriesTheme
import com.chikara.jetpackcomposeseries.feature.auth.presentation.AuthViewModel
import com.chikara.jetpackcomposeseries.feature.auth.presentation.AuthViewModelFactory
import com.chikara.jetpackcomposeseries.navigation.AppNavigation

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val appContainer = (application as AppClass).appContainer
        val authViewModel: AuthViewModel by viewModels {
            AuthViewModelFactory(appContainer.authRepository)
        }

        setContent {
            JetpackComposeSeriesTheme {
                AppNavigation(
                    appContainer = appContainer,
                    authViewModel = authViewModel
                )
            }
        }
    }
}
