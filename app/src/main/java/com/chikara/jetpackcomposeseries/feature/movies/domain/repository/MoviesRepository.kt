package com.chikara.jetpackcomposeseries.feature.movies.domain.repository

import com.chikara.jetpackcomposeseries.core.network.NetworkResult
import com.chikara.jetpackcomposeseries.feature.movies.domain.model.Movie

interface MoviesRepository {
    suspend fun getPopularMovies(
        page: Int = 1,
        language: String = "en-US"
    ): NetworkResult<List<Movie>>
}
