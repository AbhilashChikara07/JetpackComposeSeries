package com.chikara.jetpackcomposeseries.feature.movies.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chikara.jetpackcomposeseries.core.common.DomainError
import com.chikara.jetpackcomposeseries.core.common.DomainResult
import com.chikara.jetpackcomposeseries.core.common.Logger
import com.chikara.jetpackcomposeseries.feature.movies.domain.model.Movie
import com.chikara.jetpackcomposeseries.feature.movies.domain.usecase.GetPopularMoviesUseCase
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MoviesViewModel(
    private val getPopularMoviesUseCase: GetPopularMoviesUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(MoviesUiState())
    val uiState: StateFlow<MoviesUiState> = _uiState.asStateFlow()

    private val movieList = mutableListOf<Movie>()
    private var currentPage = 1
    private var isRequestInFlight = false

    private val exceptionHandler = CoroutineExceptionHandler { _, throwable ->
        Logger.e("MoviesViewModel", "Unhandled coroutine exception", throwable)
        isRequestInFlight = false
        _uiState.update { state ->
            if (movieList.isEmpty()) {
                state.copy(
                    isLoading = false,
                    error = DomainError.Unknown(throwable.localizedMessage)
                )
            } else {
                state.copy(isLoading = false, isLastPage = true)
            }
        }
    }

    init {
        fetchPopularMovies(page = 1)
    }

    fun fetchPopularMovies(page: Int = 1) {
        if (isRequestInFlight || _uiState.value.isLastPage) return

        isRequestInFlight = true
        if (page == 1) {
            _uiState.update { it.copy(isLoading = true, error = null) }
        }

        viewModelScope.launch(exceptionHandler) {
            when (val result = getPopularMoviesUseCase(page = page)) {
                is DomainResult.Success -> {
                    val newMovies = result.data
                    if (newMovies.isEmpty()) {
                        _uiState.update { it.copy(isLoading = false, isLastPage = true) }
                    } else {
                        movieList.addAll(newMovies)
                        currentPage = page
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                movies = movieList.toList(),
                                error = null
                            )
                        }
                    }
                }

                is DomainResult.Error -> {
                    _uiState.update { state ->
                        if (movieList.isEmpty()) {
                            state.copy(isLoading = false, error = result.error)
                        } else {
                            state.copy(isLoading = false, isLastPage = true)
                        }
                    }
                }
            }
            isRequestInFlight = false
        }
    }

    fun loadNextPage() {
        if (!isRequestInFlight && !_uiState.value.isLastPage) {
            fetchPopularMovies(currentPage + 1)
        }
    }
}
