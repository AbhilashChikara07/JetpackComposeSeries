package com.chikara.jetpackcomposeseries.feature.movies.data.mapper

import com.chikara.jetpackcomposeseries.feature.movies.data.local.entity.MovieEntity
import com.chikara.jetpackcomposeseries.feature.movies.data.remote.dto.MovieDto
import com.chikara.jetpackcomposeseries.feature.movies.domain.model.Movie

fun MovieDto.toEntity(page: Int, positionInPage: Int): MovieEntity = MovieEntity(
    id = id ?: (page * 10_000 + positionInPage),
    page = page,
    positionInPage = positionInPage,
    title = title,
    overview = overview,
    posterPath = poster_path,
    releaseDate = release_date
)

fun MovieEntity.toDomain(): Movie = Movie(
    id = id,
    title = title,
    overview = overview,
    posterPath = posterPath,
    releaseDate = releaseDate
)
