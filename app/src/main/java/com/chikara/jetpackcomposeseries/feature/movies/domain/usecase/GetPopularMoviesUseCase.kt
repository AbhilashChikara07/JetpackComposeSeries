package com.chikara.jetpackcomposeseries.feature.movies.domain.usecase

import com.chikara.jetpackcomposeseries.core.network.NetworkResult
import com.chikara.jetpackcomposeseries.feature.movies.domain.model.Movie
import com.chikara.jetpackcomposeseries.feature.movies.domain.repository.MoviesRepository

class GetPopularMoviesUseCase(
    private val repository: MoviesRepository
) {
    suspend operator fun invoke(
        page: Int = 1,
        language: String = "en-US"
    ): NetworkResult<List<Movie>> = repository.getPopularMovies(page = page, language = language)
}
