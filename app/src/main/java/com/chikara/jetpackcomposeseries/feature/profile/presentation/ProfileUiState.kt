package com.chikara.jetpackcomposeseries.feature.profile.presentation

import com.chikara.jetpackcomposeseries.core.common.DomainError
import com.chikara.jetpackcomposeseries.feature.profile.domain.model.UserProfile

data class ProfileUiState(
    val isLoading: Boolean = true,
    val profile: UserProfile? = null,
    val error: DomainError? = null
)
