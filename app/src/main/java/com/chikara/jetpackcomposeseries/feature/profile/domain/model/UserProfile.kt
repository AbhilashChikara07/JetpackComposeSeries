package com.chikara.jetpackcomposeseries.feature.profile.domain.model

data class UserProfile(
    val name: String,
    val email: String,
    val maskedPassword: String
)
