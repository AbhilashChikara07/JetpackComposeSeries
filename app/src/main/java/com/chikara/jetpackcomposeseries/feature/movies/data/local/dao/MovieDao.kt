package com.chikara.jetpackcomposeseries.feature.movies.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.chikara.jetpackcomposeseries.feature.movies.data.local.entity.MovieEntity

@Dao
interface MovieDao {

    @Query("SELECT * FROM movies WHERE page = :page ORDER BY positionInPage ASC")
    suspend fun getMoviesByPage(page: Int): List<MovieEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMovies(movies: List<MovieEntity>)

    @Query("DELETE FROM movies WHERE page = :page")
    suspend fun deleteMoviesByPage(page: Int)

    @Transaction
    suspend fun replaceMoviesForPage(page: Int, movies: List<MovieEntity>) {
        deleteMoviesByPage(page)
        if (movies.isNotEmpty()) {
            insertMovies(movies)
        }
    }
}
