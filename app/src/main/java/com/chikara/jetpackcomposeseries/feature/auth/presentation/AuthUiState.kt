package com.chikara.jetpackcomposeseries.feature.auth.presentation

import com.chikara.jetpackcomposeseries.core.common.DomainError
import com.chikara.jetpackcomposeseries.feature.auth.domain.model.AuthUser

sealed interface AuthUiState {
    data object Loading : AuthUiState
    data class Authenticated(val user: AuthUser?) : AuthUiState
    data object Unauthenticated : AuthUiState
    data class Error(val error: DomainError) : AuthUiState
}
