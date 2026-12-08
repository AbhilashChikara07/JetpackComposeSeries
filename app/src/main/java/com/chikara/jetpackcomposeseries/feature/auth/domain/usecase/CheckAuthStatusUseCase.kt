package com.chikara.jetpackcomposeseries.feature.auth.domain.usecase

import com.chikara.jetpackcomposeseries.feature.auth.domain.model.AuthUser
import com.chikara.jetpackcomposeseries.feature.auth.domain.repository.AuthRepository

class CheckAuthStatusUseCase(
    private val repository: AuthRepository
) {
    operator fun invoke(): AuthUser? = repository.getCurrentUser()
}
