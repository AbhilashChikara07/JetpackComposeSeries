package com.chikara.jetpackcomposeseries.ui.composableWidget

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import com.chikara.jetpackcomposeseries.ui.theme.AppTypography
import com.chikara.jetpackcomposeseries.R

/**
 * Created by CHIKARA on 05/12/26.
 */
@Composable
fun CommonTextView(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = AppTypography.headlineLarge[30]!!,
    color: Color = colorResource(id = R.color.purple_700),
    textAlign: TextAlign = TextAlign.Start,
    maxLines: Int = 1
) {
    Text(
        text = text,
        modifier = modifier,
        style = style,
        color = color,
        textAlign = textAlign,
        maxLines = maxLines
    )
}