package com.chikara.jetpackcomposeseries.feature.auth.domain.repository

import com.chikara.jetpackcomposeseries.core.network.NetworkResult
import com.chikara.jetpackcomposeseries.feature.auth.domain.model.AuthUser

interface AuthRepository {
    fun getCurrentUser(): AuthUser?
    suspend fun login(email: String, password: String): NetworkResult<AuthUser>
    suspend fun createAccount(email: String, password: String): NetworkResult<AuthUser>
    fun signOut()
}
