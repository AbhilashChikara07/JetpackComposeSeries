package com.chikara.jetpackcomposeseries.core.designsystem.components

import androidx.compose.ui.graphics.vector.ImageVector

data class BottomNavItemDataClass(
    val title: String,
    val icon: ImageVector,
    val route: String = ""
)
