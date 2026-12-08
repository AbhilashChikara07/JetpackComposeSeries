package com.chikara.jetpackcomposeseries.feature.movies.presentation

import com.chikara.jetpackcomposeseries.core.common.DomainError
import com.chikara.jetpackcomposeseries.feature.movies.domain.model.Movie

data class MoviesUiState(
    val isLoading: Boolean = true,
    val movies: List<Movie> = emptyList(),
    val error: DomainError? = null,
    val isLastPage: Boolean = false
)
