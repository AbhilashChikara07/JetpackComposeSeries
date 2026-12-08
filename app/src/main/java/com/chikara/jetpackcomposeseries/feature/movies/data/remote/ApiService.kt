package com.chikara.jetpackcomposeseries.feature.movies.data.remote

import com.chikara.jetpackcomposeseries.feature.movies.data.remote.dto.MoviesResponseDto
import retrofit2.http.GET
import retrofit2.http.Query

interface ApiService {

    @GET("movie/popular")
    suspend fun getPopularMovies(
        @Query("language") language: String = "en-US",
        @Query("page") page: Int = 1
    ): MoviesResponseDto
}
