package com.example.app.ui.movies

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chikara.jetpackcomposeseries.utils.Logger
import com.example.app.data.remote.Movie
import com.example.app.data.repository.MoviesRepository
import com.example.app.util.ResultState
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class MoviesViewModel(
    private val repository: MoviesRepository = MoviesRepository()
) : ViewModel() {

    private val _moviesState = MutableStateFlow<ResultState<List<Movie>>>(ResultState.Loading)
    val moviesState: StateFlow<ResultState<List<Movie>>> = _moviesState

    private val movieList = mutableListOf<Movie>()
    private var currentPage = 1
    private var isLoading = false
    private var isLastPage = false

    private val exceptionHandler = CoroutineExceptionHandler { _, throwable ->
        Logger.e("MoviesViewModel", "Unhandled coroutine exception", throwable)
        isLoading = false
        if (movieList.isEmpty()) {
            _moviesState.value = ResultState.Error(null, throwable.localizedMessage)
        } else {
            isLastPage = true
        }
    }

    fun fetchPopularMovies(page: Int = 1) {
        if (isLoading || isLastPage) return

        isLoading = true
        if (page == 1) {
            // Only show loading for VERY first call
            _moviesState.value = ResultState.Loading
        }

        viewModelScope.launch(exceptionHandler) {
            when (val result = repository.getPopularMovies(page)) {
                is ResultState.Success -> {
                    val newMovies = result.data.results ?: emptyList()

                    if (newMovies.isEmpty()) {
                        isLastPage = true
                        isLoading = false
                        return@launch
                    }

                    movieList.addAll(newMovies)
                    currentPage = page

                    _moviesState.value = ResultState.Success(movieList.toList())
                }

                is ResultState.Error -> {
                    if (movieList.isEmpty()) {
                        _moviesState.value = ResultState.Error(result.code, result.message)
                    } else {
                        isLastPage = true
                    }
                }

                else -> Unit
            }

            isLoading = false
        }
    }

    fun loadNextPage() {
        if (!isLoading && !isLastPage) {
            fetchPopularMovies(currentPage + 1)
        }
    }
}
