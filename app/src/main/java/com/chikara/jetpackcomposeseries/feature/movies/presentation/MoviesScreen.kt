package com.chikara.jetpackcomposeseries.feature.movies.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Card
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chikara.jetpackcomposeseries.R
import com.chikara.jetpackcomposeseries.core.designsystem.components.CommonTextView
import com.chikara.jetpackcomposeseries.core.designsystem.components.GlideImageView
import com.chikara.jetpackcomposeseries.core.designsystem.components.LoadingIndicator
import com.chikara.jetpackcomposeseries.core.designsystem.components.toDisplayMessage
import com.chikara.jetpackcomposeseries.core.designsystem.theme.AppTypography
import com.chikara.jetpackcomposeseries.feature.movies.domain.model.Movie

@Composable
fun MoviesScreen(
    viewModel: MoviesViewModel
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()

    LaunchedEffect(listState) {
        snapshotFlow { listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index }
            .collect { lastIndex ->
                val total = listState.layoutInfo.totalItemsCount
                if (total > 0 && lastIndex == total - 1) {
                    viewModel.loadNextPage()
                }
            }
    }

    when {
        uiState.isLoading && uiState.movies.isEmpty() -> {
            LoadingIndicator()
        }

        uiState.error != null && uiState.movies.isEmpty() -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CommonTextView(
                        text = uiState.error!!.toDisplayMessage(),
                        style = MaterialTheme.typography.bodyLarge,
                        maxLines = 4,
                        modifier = Modifier.padding(16.dp)
                    )
                    Button(onClick = { viewModel.fetchPopularMovies(page = 1) }) {
                        CommonTextView(text = stringResource(R.string.retry))
                    }
                }
            }
        }

        else -> {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .background(color = colorResource(R.color.transparent)),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                contentPadding = PaddingValues(vertical = 6.dp)
            ) {
                items(
                    items = uiState.movies,
                    key = { it.id ?: it.title.orEmpty() }
                ) { movie ->
                    MovieItem(movie)
                }
            }
        }
    }
}

@Composable
fun MovieItem(movie: Movie) {
    Card(
        shape = RoundedCornerShape(12.dp),
        elevation = 4.dp,
        backgroundColor = colorResource(R.color.white),
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
            .padding(horizontal = 0.dp, vertical = 3.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                GlideImageView(
                    imageUrl = movie.posterPath
                        ?.takeIf { it.isNotBlank() }
                        ?.let { "https://image.tmdb.org/t/p/w500$it" },
                    modifier = Modifier.fillMaxSize(),
                    size = 180.dp,
                    cornerRadius = 12.dp
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(12.dp),
                verticalArrangement = Arrangement.Center
            ) {
                CommonTextView(
                    style = AppTypography.headlineLarge[14]!!,
                    color = colorResource(id = R.color.gray_900),
                    text = movie.title ?: stringResource(R.string.no_title),
                    maxLines = 2
                )

                Spacer(modifier = Modifier.height(6.dp))

                CommonTextView(
                    style = AppTypography.headlineLarge[16]!!,
                    text = stringResource(
                        R.string.release_date_format,
                        movie.releaseDate ?: stringResource(R.string.unknown)
                    ),
                    maxLines = 2
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewMovieItem() {
    val sampleMovie = Movie(
        id = 1,
        title = "Inception",
        overview = "A thief who steals corporate secrets through dream-sharing technology.",
        releaseDate = "2010-07-16",
        posterPath = "/qmDpIHrmpJINaRKAfWQfftjCdyi.jpg"
    )

    MovieItem(movie = sampleMovie)
}
