package com.chikara.jetpackcomposeseries.feature.profile.domain.repository

import com.chikara.jetpackcomposeseries.core.network.NetworkResult
import com.chikara.jetpackcomposeseries.feature.profile.domain.model.UserProfile

interface ProfileRepository {
    suspend fun getUserProfile(): NetworkResult<UserProfile>
}
