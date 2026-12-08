package com.chikara.jetpackcomposeseries.feature.movies.data.remote

import com.chikara.jetpackcomposeseries.core.network.RetrofitClient
import com.chikara.jetpackcomposeseries.feature.movies.data.remote.dto.MoviesResponseDto

class MoviesRemoteDataSource(
    private val apiService: ApiService = RetrofitClient.createService()
) {
    suspend fun fetchPopularMovies(page: Int, language: String): MoviesResponseDto {
        return apiService.getPopularMovies(language = language, page = page)
    }
}
