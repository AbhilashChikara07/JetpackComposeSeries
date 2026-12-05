package com.example.app.ui.movies

import LoadingIndicator
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Card
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.chikara.jetpackcomposeseries.R
import com.chikara.jetpackcomposeseries.ui.composableWidget.CommonTextView
import com.chikara.jetpackcomposeseries.ui.theme.AppTypography
import com.example.app.data.remote.Movie
import com.example.app.ui.common.GlideImageView
import com.example.app.util.ResultState

@Composable
fun MoviesList(viewModel: MoviesViewModel = viewModel()) {
    val state by viewModel.moviesState.collectAsState(initial = ResultState.Loading)
    val listState = rememberLazyListState()

    LaunchedEffect(Unit) {
        if (viewModel.moviesState.value !is ResultState.Success) {
            viewModel.fetchPopularMovies()
        }
    }

    // 🔥 Detect end of list → Load next page
    LaunchedEffect(listState) {
        snapshotFlow { listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index }
            .collect { lastIndex ->
                val total = listState.layoutInfo.totalItemsCount

                if (total > 0 && lastIndex == total - 1) {
                    viewModel.loadNextPage()
                }
            }
    }

    when (state) {
        is ResultState.Loading -> {
            LoadingIndicator()
        }

        is ResultState.Success<*> -> {
            val movies = (state as ResultState.Success<List<Movie>>).data
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .background(color = colorResource(R.color.transparent)),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                contentPadding = PaddingValues(vertical = 6.dp)
            ) {
                items(movies) { movie ->
                    MovieItem(movie)
                }
            }
        }

        is ResultState.Error -> {
            val error = state as ResultState.Error
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CommonTextView(
                        text = stringResource(
                            R.string.error_with_code,
                            error.code?.toString().orEmpty(),
                            error.message ?: stringResource(R.string.unknown)
                        ),
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(16.dp)
                    )
                    Button(onClick = { viewModel.fetchPopularMovies(page = 1) }) {
                        CommonTextView(text = stringResource(R.string.retry))
                    }
                }
            }
        }
    }
}


@Composable
fun MovieItem(movie: Movie) {
    Card(
        shape = RoundedCornerShape(12.dp),
        elevation = 4.dp, // adds subtle shadow
        backgroundColor = colorResource(R.color.white),
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp) // Fixed height
            .padding(horizontal = 0.dp, vertical = 3.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize()
        ) {
            // LEFT: Image (50% width)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                GlideImageView(
                    imageUrl = movie.poster_path
                        ?.takeIf { it.isNotBlank() }
                        ?.let { "https://image.tmdb.org/t/p/w500$it" },
                    modifier = Modifier.fillMaxSize(),
                    size = 180.dp,
                    cornerRadius = 12.dp
                )
            }

            // RIGHT: Text (50% width)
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
                        movie.release_date ?: stringResource(R.string.unknown)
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
        release_date = "2010-07-16",
        poster_path = "/qmDpIHrmpJINaRKAfWQfftjCdyi.jpg"
    )

    MovieItem(movie = sampleMovie)
}