package com.chikara.jetpackcomposeseries.feature.movies.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "movies")
data class MovieEntity(
    @PrimaryKey val id: Int,
    val page: Int,
    val positionInPage: Int,
    val title: String?,
    val overview: String?,
    val posterPath: String?,
    val releaseDate: String?
)
