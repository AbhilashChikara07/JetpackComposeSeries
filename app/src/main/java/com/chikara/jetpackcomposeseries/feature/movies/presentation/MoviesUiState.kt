package com.chikara.jetpackcomposeseries.feature.movies.presentation

import com.chikara.jetpackcomposeseries.feature.movies.domain.model.Movie

data class MoviesUiState(
    val isLoading: Boolean = true,
    val movies: List<Movie> = emptyList(),
    val errorMessage: String? = null,
    val isLastPage: Boolean = false
)
