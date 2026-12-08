package com.chikara.jetpackcomposeseries.feature.auth.data.repository

import com.chikara.jetpackcomposeseries.core.common.DomainError
import com.chikara.jetpackcomposeseries.core.common.DomainResult
import com.chikara.jetpackcomposeseries.core.common.Logger
import com.chikara.jetpackcomposeseries.feature.auth.data.remote.FirebaseAuthRemoteDataSource
import com.chikara.jetpackcomposeseries.feature.auth.domain.model.AuthUser
import com.chikara.jetpackcomposeseries.feature.auth.domain.repository.AuthRepository
import kotlinx.coroutines.CancellationException

class AuthRepositoryImpl(
    private val remoteDataSource: FirebaseAuthRemoteDataSource
) : AuthRepository {

    override fun getCurrentUser(): AuthUser? = remoteDataSource.getCurrentUser()

    override suspend fun login(email: String, password: String): DomainResult<AuthUser> {
        return try {
            DomainResult.Success(remoteDataSource.signIn(email, password))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Logger.e("AuthRepositoryImpl", "Login failed", e)
            DomainResult.Error(DomainError.Auth(e.message))
        }
    }

    override suspend fun createAccount(email: String, password: String): DomainResult<AuthUser> {
        return try {
            DomainResult.Success(remoteDataSource.signUp(email, password))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Logger.e("AuthRepositoryImpl", "Signup failed", e)
            DomainResult.Error(DomainError.Auth(e.message))
        }
    }

    override fun signOut() {
        remoteDataSource.signOut()
    }
}
