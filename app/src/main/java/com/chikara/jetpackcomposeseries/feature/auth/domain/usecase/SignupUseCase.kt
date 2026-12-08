package com.chikara.jetpackcomposeseries.feature.auth.domain.usecase

import com.chikara.jetpackcomposeseries.core.network.NetworkResult
import com.chikara.jetpackcomposeseries.feature.auth.domain.model.AuthUser
import com.chikara.jetpackcomposeseries.feature.auth.domain.repository.AuthRepository

class SignupUseCase(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(email: String, password: String): NetworkResult<AuthUser> {
        val trimmedEmail = email.trim()
        if (trimmedEmail.isEmpty() || password.isEmpty()) {
            return NetworkResult.Error(message = "Email and password are required")
        }
        return repository.createAccount(trimmedEmail, password)
    }
}
