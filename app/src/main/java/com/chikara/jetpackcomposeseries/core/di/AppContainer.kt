package com.chikara.jetpackcomposeseries.core.di

import android.content.Context
import androidx.room.Room
import com.chikara.jetpackcomposeseries.core.database.AppDatabase
import com.chikara.jetpackcomposeseries.core.network.RetrofitClient
import com.chikara.jetpackcomposeseries.feature.auth.data.remote.FirebaseAuthRemoteDataSource
import com.chikara.jetpackcomposeseries.feature.auth.data.repository.AuthRepositoryImpl
import com.chikara.jetpackcomposeseries.feature.auth.domain.repository.AuthRepository
import com.chikara.jetpackcomposeseries.feature.chat.data.local.ChatLocalDataSource
import com.chikara.jetpackcomposeseries.feature.chat.data.repository.ChatRepositoryImpl
import com.chikara.jetpackcomposeseries.feature.chat.domain.repository.ChatRepository
import com.chikara.jetpackcomposeseries.feature.movies.data.local.MoviesLocalDataSource
import com.chikara.jetpackcomposeseries.feature.movies.data.remote.ApiService
import com.chikara.jetpackcomposeseries.feature.movies.data.remote.MoviesRemoteDataSource
import com.chikara.jetpackcomposeseries.feature.movies.data.repository.MoviesRepositoryImpl
import com.chikara.jetpackcomposeseries.feature.movies.domain.repository.MoviesRepository
import com.chikara.jetpackcomposeseries.feature.profile.data.local.UserProfileLocalDataSource
import com.chikara.jetpackcomposeseries.feature.profile.data.repository.ProfileRepositoryImpl
import com.chikara.jetpackcomposeseries.feature.profile.domain.repository.ProfileRepository

/**
 * Manual dependency container wiring database, network, repositories, and data sources
 * without a DI framework.
 */
class AppContainer(context: Context) {

    private val appContext = context.applicationContext

    private val database: AppDatabase by lazy {
        Room.databaseBuilder(
            appContext,
            AppDatabase::class.java,
            "jetpack_compose_series.db"
        )
            .fallbackToDestructiveMigration()
            .build()
    }

    private val authRemoteDataSource: FirebaseAuthRemoteDataSource by lazy {
        FirebaseAuthRemoteDataSource()
    }

    private val moviesRemoteDataSource: MoviesRemoteDataSource by lazy {
        MoviesRemoteDataSource(apiService = RetrofitClient.createService<ApiService>())
    }

    private val moviesLocalDataSource: MoviesLocalDataSource by lazy {
        MoviesLocalDataSource(movieDao = database.movieDao())
    }

    private val chatLocalDataSource: ChatLocalDataSource by lazy {
        ChatLocalDataSource()
    }

    private val userProfileLocalDataSource: UserProfileLocalDataSource by lazy {
        UserProfileLocalDataSource()
    }

    val authRepository: AuthRepository by lazy {
        AuthRepositoryImpl(remoteDataSource = authRemoteDataSource)
    }

    val moviesRepository: MoviesRepository by lazy {
        MoviesRepositoryImpl(
            remoteDataSource = moviesRemoteDataSource,
            localDataSource = moviesLocalDataSource
        )
    }

    val chatRepository: ChatRepository by lazy {
        ChatRepositoryImpl(localDataSource = chatLocalDataSource)
    }

    val profileRepository: ProfileRepository by lazy {
        ProfileRepositoryImpl(
            localDataSource = userProfileLocalDataSource,
            authRepository = authRepository
        )
    }
}
