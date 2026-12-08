package com.chikara.jetpackcomposeseries.core.designsystem.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.chikara.jetpackcomposeseries.R
import com.chikara.jetpackcomposeseries.core.common.DomainError

@Composable
fun DomainError.toDisplayMessage(): String = when (this) {
    DomainError.EmptyCredentials -> stringResource(R.string.empty_credentials_error)
    is DomainError.Http -> stringResource(
        R.string.error_with_code,
        code.toString(),
        message ?: stringResource(R.string.unknown)
    )
    is DomainError.Network -> message ?: stringResource(R.string.something_went_wrong)
    is DomainError.Auth -> message ?: stringResource(R.string.something_went_wrong)
    is DomainError.Unknown -> message ?: stringResource(R.string.something_went_wrong)
}
