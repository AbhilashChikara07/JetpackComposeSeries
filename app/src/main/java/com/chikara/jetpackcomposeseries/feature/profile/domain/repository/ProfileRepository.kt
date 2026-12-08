package com.chikara.jetpackcomposeseries.feature.profile.domain.repository

import com.chikara.jetpackcomposeseries.core.common.DomainResult
import com.chikara.jetpackcomposeseries.feature.profile.domain.model.UserProfile

interface ProfileRepository {
    suspend fun getUserProfile(): DomainResult<UserProfile>
}
