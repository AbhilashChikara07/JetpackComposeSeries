package com.chikara.jetpackcomposeseries.feature.movies.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.chikara.jetpackcomposeseries.feature.movies.domain.repository.MoviesRepository
import com.chikara.jetpackcomposeseries.feature.movies.domain.usecase.GetPopularMoviesUseCase

class MoviesViewModelFactory(
    private val repository: MoviesRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MoviesViewModel::class.java)) {
            return MoviesViewModel(
                getPopularMoviesUseCase = GetPopularMoviesUseCase(repository)
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
