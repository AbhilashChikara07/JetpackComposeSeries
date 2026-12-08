package com.chikara.jetpackcomposeseries.feature.auth.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chikara.jetpackcomposeseries.core.common.DomainError
import com.chikara.jetpackcomposeseries.core.common.DomainResult
import com.chikara.jetpackcomposeseries.core.common.Logger
import com.chikara.jetpackcomposeseries.feature.auth.domain.usecase.CheckAuthStatusUseCase
import com.chikara.jetpackcomposeseries.feature.auth.domain.usecase.LoginUseCase
import com.chikara.jetpackcomposeseries.feature.auth.domain.usecase.SignOutUseCase
import com.chikara.jetpackcomposeseries.feature.auth.domain.usecase.SignupUseCase
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel(
    private val checkAuthStatusUseCase: CheckAuthStatusUseCase,
    private val loginUseCase: LoginUseCase,
    private val signupUseCase: SignupUseCase,
    private val signOutUseCase: SignOutUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Unauthenticated)
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private val exceptionHandler = CoroutineExceptionHandler { _, throwable ->
        Logger.e("AuthViewModel", "Unhandled auth coroutine exception", throwable)
        _uiState.value = AuthUiState.Error(DomainError.Unknown(throwable.localizedMessage))
    }

    init {
        checkAuthStatus()
    }

    fun checkAuthStatus() {
        val currentUser = checkAuthStatusUseCase()
        _uiState.value = if (currentUser != null) {
            AuthUiState.Authenticated(currentUser)
        } else {
            AuthUiState.Unauthenticated
        }
    }

    fun login(email: String, password: String) {
        _uiState.value = AuthUiState.Loading
        viewModelScope.launch(exceptionHandler) {
            when (val result = loginUseCase(email, password)) {
                is DomainResult.Success -> _uiState.value = AuthUiState.Authenticated(result.data)
                is DomainResult.Error -> _uiState.value = AuthUiState.Error(result.error)
            }
        }
    }

    fun createSignup(email: String, password: String) {
        _uiState.value = AuthUiState.Loading
        viewModelScope.launch(exceptionHandler) {
            when (val result = signupUseCase(email, password)) {
                is DomainResult.Success -> _uiState.value = AuthUiState.Authenticated(result.data)
                is DomainResult.Error -> _uiState.value = AuthUiState.Error(result.error)
            }
        }
    }

    fun signOut() {
        _uiState.value = AuthUiState.Loading
        signOutUseCase()
        _uiState.value = AuthUiState.Unauthenticated
    }
}
