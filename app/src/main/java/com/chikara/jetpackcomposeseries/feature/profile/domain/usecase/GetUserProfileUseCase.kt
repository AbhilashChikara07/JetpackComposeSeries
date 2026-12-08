package com.chikara.jetpackcomposeseries.feature.profile.domain.usecase

import com.chikara.jetpackcomposeseries.core.common.DomainResult
import com.chikara.jetpackcomposeseries.feature.profile.domain.model.UserProfile
import com.chikara.jetpackcomposeseries.feature.profile.domain.repository.ProfileRepository

class GetUserProfileUseCase(
    private val repository: ProfileRepository
) {
    suspend operator fun invoke(): DomainResult<UserProfile> = repository.getUserProfile()
}
