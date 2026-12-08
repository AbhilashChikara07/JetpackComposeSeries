package com.chikara.jetpackcomposeseries.feature.profile.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.chikara.jetpackcomposeseries.feature.profile.domain.repository.ProfileRepository
import com.chikara.jetpackcomposeseries.feature.profile.domain.usecase.GetUserProfileUseCase

class ProfileViewModelFactory(
    private val repository: ProfileRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ProfileViewModel::class.java)) {
            return ProfileViewModel(
                getUserProfileUseCase = GetUserProfileUseCase(repository)
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
