package com.chikara.jetpackcomposeseries.feature.auth.domain.usecase

import com.chikara.jetpackcomposeseries.feature.auth.domain.repository.AuthRepository

class SignOutUseCase(
    private val repository: AuthRepository
) {
    operator fun invoke() {
        repository.signOut()
    }
}
