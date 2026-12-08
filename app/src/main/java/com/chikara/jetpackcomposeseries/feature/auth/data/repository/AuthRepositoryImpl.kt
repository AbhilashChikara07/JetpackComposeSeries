package com.chikara.jetpackcomposeseries.feature.auth.data.repository

import com.chikara.jetpackcomposeseries.core.common.Logger
import com.chikara.jetpackcomposeseries.core.network.NetworkResult
import com.chikara.jetpackcomposeseries.feature.auth.data.remote.FirebaseAuthRemoteDataSource
import com.chikara.jetpackcomposeseries.feature.auth.domain.model.AuthUser
import com.chikara.jetpackcomposeseries.feature.auth.domain.repository.AuthRepository
import kotlinx.coroutines.CancellationException

class AuthRepositoryImpl(
    private val remoteDataSource: FirebaseAuthRemoteDataSource
) : AuthRepository {

    override fun getCurrentUser(): AuthUser? = remoteDataSource.getCurrentUser()

    override suspend fun login(email: String, password: String): NetworkResult<AuthUser> {
        return try {
            NetworkResult.Success(remoteDataSource.signIn(email, password))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Logger.e("AuthRepositoryImpl", "Login failed", e)
            NetworkResult.Error(message = e.message)
        }
    }

    override suspend fun createAccount(email: String, password: String): NetworkResult<AuthUser> {
        return try {
            NetworkResult.Success(remoteDataSource.signUp(email, password))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Logger.e("AuthRepositoryImpl", "Signup failed", e)
            NetworkResult.Error(message = e.message)
        }
    }

    override fun signOut() {
        remoteDataSource.signOut()
    }
}
