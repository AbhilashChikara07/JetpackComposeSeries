package com.chikara.jetpackcomposeseries.feature.movies.data.local

import com.chikara.jetpackcomposeseries.feature.movies.data.local.dao.MovieDao
import com.chikara.jetpackcomposeseries.feature.movies.data.local.entity.MovieEntity

class MoviesLocalDataSource(
    private val movieDao: MovieDao
) {

    suspend fun getCachedPage(page: Int): List<MovieEntity> =
        movieDao.getMoviesByPage(page)

    suspend fun savePage(page: Int, movies: List<MovieEntity>) {
        movieDao.replaceMoviesForPage(page, movies)
    }

    suspend fun seedFallbackPage1(): List<MovieEntity> {
        val fallbackEntities = MoviesFallbackData.getPopularMoviesPage1()
        movieDao.replaceMoviesForPage(page = 1, movies = fallbackEntities)
        return fallbackEntities
    }
}
