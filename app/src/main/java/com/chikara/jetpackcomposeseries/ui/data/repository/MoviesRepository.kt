package com.example.app.data.repository

import com.chikara.jetpackcomposeseries.utils.Logger
import com.example.app.data.remote.MoviesResponse
import com.example.app.data.remote.RetrofitClient
import com.example.app.util.ResultState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import java.io.IOException

class MoviesRepository {

    private val api = RetrofitClient.api

    suspend fun getPopularMovies(
        page: Int = 1,
        language: String = "en-US"
    ): ResultState<MoviesResponse> {
        return withContext(Dispatchers.IO) {
            try {
                val response = api.getPopularMovies(language = language, page = page)
                ResultState.Success(response)
            } catch (e: CancellationException) {
                throw e
            } catch (e: HttpException) {
                Logger.e("MoviesRepository", "HTTP ${e.code()}: ${e.message()}", e)
                fallbackOrError(page, e.code(), e.message())
            } catch (e: IOException) {
                Logger.e("MoviesRepository", "Network Error: ${e.localizedMessage}", e)
                fallbackOrError(page, null, "Network Error: ${e.localizedMessage}")
            } catch (e: Exception) {
                Logger.e("MoviesRepository", "Unexpected Error: ${e.localizedMessage}", e)
                fallbackOrError(page, null, "Unexpected Error: ${e.localizedMessage}")
            }
        }
    }

    private fun fallbackOrError(
        page: Int,
        code: Int?,
        message: String?
    ): ResultState<MoviesResponse> {
        return if (page == 1) {
            Logger.w("MoviesRepository", "Falling back to bundled page 1 movies response")
            ResultState.Success(MoviesFallbackData.getPopularMoviesPage1())
        } else {
            ResultState.Error(code, message)
        }
    }
}
