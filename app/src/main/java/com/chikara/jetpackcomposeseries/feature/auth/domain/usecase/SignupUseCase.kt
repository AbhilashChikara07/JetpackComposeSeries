package com.chikara.jetpackcomposeseries.feature.auth.domain.usecase

import com.chikara.jetpackcomposeseries.core.common.DomainError
import com.chikara.jetpackcomposeseries.core.common.DomainResult
import com.chikara.jetpackcomposeseries.feature.auth.domain.model.AuthUser
import com.chikara.jetpackcomposeseries.feature.auth.domain.repository.AuthRepository

class SignupUseCase(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(email: String, password: String): DomainResult<AuthUser> {
        val trimmedEmail = email.trim()
        if (trimmedEmail.isEmpty() || password.isEmpty()) {
            return DomainResult.Error(DomainError.EmptyCredentials)
        }
        return repository.createAccount(trimmedEmail, password)
    }
}
