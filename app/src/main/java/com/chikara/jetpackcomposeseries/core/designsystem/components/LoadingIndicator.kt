package com.chikara.jetpackcomposeseries.core.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.unit.dp
import com.chikara.jetpackcomposeseries.R

@Composable
fun LoadingIndicator() {
    CircularProgressIndicator(
        modifier = Modifier
            .size(45.dp)
            .background(color = colorResource(R.color.transparent)),
        color = colorResource(R.color.purple_700)
    )
}
