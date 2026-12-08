package com.chikara.jetpackcomposeseries.feature.profile.presentation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chikara.jetpackcomposeseries.R
import com.chikara.jetpackcomposeseries.core.designsystem.components.CommonButton
import com.chikara.jetpackcomposeseries.core.designsystem.components.LoadingIndicator
import com.chikara.jetpackcomposeseries.core.designsystem.components.toDisplayMessage
import com.chikara.jetpackcomposeseries.core.designsystem.theme.AppTypography

@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel,
    onSignOut: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.Start
    ) {
        Text(
            text = stringResource(R.string.profile_info),
            style = AppTypography.headlineLarge[28]!!,
            color = colorResource(R.color.purple_700),
        )
        Spacer(modifier = Modifier.height(16.dp))

        when {
            uiState.isLoading -> LoadingIndicator()
            uiState.error != null -> Text(
                text = uiState.error!!.toDisplayMessage(),
                style = AppTypography.bodyMedium[14]!!,
                color = colorResource(R.color.gray_700)
            )
            else -> {
                val profile = uiState.profile
                Text(
                    text = profile?.let { stringResource(R.string.profile_name_format, it.name) }
                        ?: stringResource(R.string.sample_profile_name),
                    style = AppTypography.headlineMedium[16]!!
                )
                Text(
                    text = profile?.let { stringResource(R.string.profile_email_format, it.email) }
                        ?: stringResource(R.string.sample_profile_email),
                    style = AppTypography.headlineMedium[16]!!
                )
                Text(
                    text = profile?.let {
                        stringResource(R.string.profile_password_format, it.maskedPassword)
                    } ?: stringResource(R.string.sample_profile_password),
                    style = AppTypography.headlineMedium[16]!!
                )
            }
        }

        Spacer(modifier = Modifier.height(45.dp))

        CommonButton(
            textResId = R.string.loginOut,
            onClick = onSignOut
        )
    }
}
