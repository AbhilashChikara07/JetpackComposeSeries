package com.example.app.ui.common

import LoadingIndicator
import android.graphics.Bitmap
import android.graphics.drawable.Drawable
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.bumptech.glide.Glide
import com.bumptech.glide.load.DataSource
import com.bumptech.glide.load.engine.GlideException
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.bumptech.glide.request.RequestListener
import com.bumptech.glide.request.target.CustomTarget
import com.bumptech.glide.request.target.Target
import com.bumptech.glide.request.transition.Transition
import com.chikara.jetpackcomposeseries.R
import com.chikara.jetpackcomposeseries.ui.composableWidget.CommonTextView
import com.chikara.jetpackcomposeseries.ui.theme.AppTypography
import com.chikara.jetpackcomposeseries.utils.Logger
import com.valentinilk.shimmer.Shimmer
import com.valentinilk.shimmer.ShimmerBounds
import com.valentinilk.shimmer.rememberShimmer
import com.valentinilk.shimmer.shimmer
import kotlin.math.roundToInt

private const val TAG = "GlideImageView"

@Composable
fun GlideImageView(
    imageUrl: String?,
    modifier: Modifier = Modifier,
    size: Dp = 100.dp,
    cornerRadius: Dp = 8.dp,
    contentScale: ContentScale = ContentScale.FillBounds,
    shimmerColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    backgroundColor: Color = MaterialTheme.colorScheme.surface,
) {
    val context = LocalContext.current
    val isInspectionMode = LocalInspectionMode.current
    val cornerRadiusPx = with(LocalDensity.current) { cornerRadius.toPx().roundToInt() }

    var imageBitmap by remember(imageUrl) { mutableStateOf<ImageBitmap?>(null) }
    var isLoading by remember(imageUrl) { mutableStateOf(!imageUrl.isNullOrBlank()) }
    var isError by remember(imageUrl) { mutableStateOf(imageUrl.isNullOrBlank()) }
    var retryAttempt by remember(imageUrl) { mutableIntStateOf(0) }

    val shimmer: Shimmer = rememberShimmer(ShimmerBounds.View)

    DisposableEffect(imageUrl, retryAttempt) {
        if (isInspectionMode) {
            return@DisposableEffect onDispose {}
        }

        if (imageUrl.isNullOrBlank()) {
            imageBitmap = null
            isLoading = false
            isError = true
            return@DisposableEffect onDispose {}
        }

        imageBitmap = null
        isLoading = true
        isError = false

        val target = object : CustomTarget<Bitmap>() {
            override fun onLoadStarted(placeholder: Drawable?) {
                isLoading = true
                isError = false
            }

            override fun onResourceReady(
                resource: Bitmap,
                transition: Transition<in Bitmap>?
            ) {
                imageBitmap = resource.asImageBitmap()
                isLoading = false
                isError = false
            }

            override fun onLoadFailed(errorDrawable: Drawable?) {
                imageBitmap = null
                isLoading = false
                isError = true
            }

            override fun onLoadCleared(placeholder: Drawable?) {
                imageBitmap = null
            }
        }

        val requestManager = Glide.with(context.applicationContext)
        val requestBuilder = requestManager
            .asBitmap()
            .load(imageUrl)

        val configuredBuilder = if (cornerRadiusPx > 0) {
            requestBuilder.transform(CenterCrop(), RoundedCorners(cornerRadiusPx))
        } else {
            requestBuilder.transform(CenterCrop())
        }

        configuredBuilder
            .listener(object : RequestListener<Bitmap> {
                override fun onLoadFailed(
                    e: GlideException?,
                    model: Any?,
                    target: Target<Bitmap>,
                    isFirstResource: Boolean
                ): Boolean {
                    Logger.e(TAG, "Image load failed for URL: $imageUrl", e)
                    return false
                }

                override fun onResourceReady(
                    resource: Bitmap,
                    model: Any,
                    target: Target<Bitmap>?,
                    dataSource: DataSource,
                    isFirstResource: Boolean
                ): Boolean = false
            })
            .into(target)

        onDispose {
            runCatching { requestManager.clear(target) }
        }
    }

    Surface(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(cornerRadius))
            .background(backgroundColor),
        color = Color.Transparent
    ) {
        when {
            isError -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(colorResource(R.color.gray_200))
                        .clickable { retryAttempt++ }
                        .padding(8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = stringResource(R.string.image_load_failed_desc),
                            tint = colorResource(R.color.purple_700)
                        )
                        CommonTextView(
                            text = stringResource(R.string.image_load_failed),
                            style = AppTypography.bodySmall[12]!!,
                            color = colorResource(R.color.gray_700),
                            textAlign = TextAlign.Center,
                            maxLines = 2
                        )
                    }
                }
            }

            isLoading || imageBitmap == null -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(cornerRadius))
                            .shimmer(shimmer)
                            .background(shimmerColor)
                    )
                    LoadingIndicator()
                }
            }

            else -> {
                Image(
                    painter = BitmapPainter(imageBitmap!!),
                    contentDescription = stringResource(R.string.loaded_image_desc),
                    contentScale = contentScale,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}
