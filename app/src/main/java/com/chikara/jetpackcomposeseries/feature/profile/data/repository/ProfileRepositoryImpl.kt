package com.chikara.jetpackcomposeseries.feature.profile.data.repository

import com.chikara.jetpackcomposeseries.core.common.Logger
import com.chikara.jetpackcomposeseries.core.network.NetworkResult
import com.chikara.jetpackcomposeseries.feature.auth.domain.repository.AuthRepository
import com.chikara.jetpackcomposeseries.feature.profile.data.local.UserProfileLocalDataSource
import com.chikara.jetpackcomposeseries.feature.profile.domain.model.UserProfile
import com.chikara.jetpackcomposeseries.feature.profile.domain.repository.ProfileRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ProfileRepositoryImpl(
    private val localDataSource: UserProfileLocalDataSource,
    private val authRepository: AuthRepository
) : ProfileRepository {

    override suspend fun getUserProfile(): NetworkResult<UserProfile> =
        withContext(Dispatchers.IO) {
            try {
                val currentEmail = authRepository.getCurrentUser()?.email
                NetworkResult.Success(localDataSource.getProfile(currentEmail))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Logger.e("ProfileRepositoryImpl", "Failed to load user profile", e)
                NetworkResult.Error(message = e.localizedMessage)
            }
        }
}
