package com.chikara.jetpackcomposeseries.feature.auth.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.chikara.jetpackcomposeseries.feature.auth.domain.repository.AuthRepository
import com.chikara.jetpackcomposeseries.feature.auth.domain.usecase.CheckAuthStatusUseCase
import com.chikara.jetpackcomposeseries.feature.auth.domain.usecase.LoginUseCase
import com.chikara.jetpackcomposeseries.feature.auth.domain.usecase.SignOutUseCase
import com.chikara.jetpackcomposeseries.feature.auth.domain.usecase.SignupUseCase

class AuthViewModelFactory(
    private val repository: AuthRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AuthViewModel::class.java)) {
            return AuthViewModel(
                checkAuthStatusUseCase = CheckAuthStatusUseCase(repository),
                loginUseCase = LoginUseCase(repository),
                signupUseCase = SignupUseCase(repository),
                signOutUseCase = SignOutUseCase(repository)
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
