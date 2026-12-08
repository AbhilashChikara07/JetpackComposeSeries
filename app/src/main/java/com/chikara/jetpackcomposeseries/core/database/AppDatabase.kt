package com.chikara.jetpackcomposeseries.core.database

import androidx.room.Database
import com.chikara.jetpackcomposeseries.feature.movies.data.local.dao.MovieDao
import com.chikara.jetpackcomposeseries.feature.movies.data.local.entity.MovieEntity

@Database(
    entities = [MovieEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : androidx.room.RoomDatabase() {
    abstract fun movieDao(): MovieDao
}
