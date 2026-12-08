package com.chikara.jetpackcomposeseries.feature.profile.data.local

import com.chikara.jetpackcomposeseries.feature.profile.domain.model.UserProfile

class UserProfileLocalDataSource {

    fun getProfile(emailOverride: String?): UserProfile = UserProfile(
        name = "Abhilash Chikara",
        email = emailOverride?.takeIf { it.isNotBlank() } ?: "abhilash@example.com",
        maskedPassword = "********"
    )
}
