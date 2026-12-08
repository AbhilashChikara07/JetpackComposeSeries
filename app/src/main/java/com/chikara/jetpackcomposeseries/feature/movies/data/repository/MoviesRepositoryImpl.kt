package com.chikara.jetpackcomposeseries.feature.movies.data.repository

import com.chikara.jetpackcomposeseries.core.common.Logger
import com.chikara.jetpackcomposeseries.core.network.ApiException
import com.chikara.jetpackcomposeseries.core.network.NetworkResult
import com.chikara.jetpackcomposeseries.feature.movies.data.local.MoviesLocalDataSource
import com.chikara.jetpackcomposeseries.feature.movies.data.mapper.toDomain
import com.chikara.jetpackcomposeseries.feature.movies.data.mapper.toEntity
import com.chikara.jetpackcomposeseries.feature.movies.data.remote.MoviesRemoteDataSource
import com.chikara.jetpackcomposeseries.feature.movies.domain.model.Movie
import com.chikara.jetpackcomposeseries.feature.movies.domain.repository.MoviesRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import java.io.IOException

class MoviesRepositoryImpl(
    private val remoteDataSource: MoviesRemoteDataSource,
    private val localDataSource: MoviesLocalDataSource
) : MoviesRepository {

    override suspend fun getPopularMovies(
        page: Int,
        language: String
    ): NetworkResult<List<Movie>> = withContext(Dispatchers.IO) {
        try {
            val response = remoteDataSource.fetchPopularMovies(page = page, language = language)
            val entities = response.results.orEmpty().mapIndexed { index, dto ->
                dto.toEntity(page = page, positionInPage = index)
            }
            localDataSource.savePage(page, entities)
            NetworkResult.Success(entities.map { it.toDomain() })
        } catch (e: CancellationException) {
            throw e
        } catch (e: ApiException) {
            Logger.e("MoviesRepositoryImpl", "API Error (${e.code}): ${e.message}", e)
            localCacheOrError(page, e.message, e.code)
        } catch (e: HttpException) {
            Logger.e("MoviesRepositoryImpl", "HTTP ${e.code()}: ${e.message()}", e)
            localCacheOrError(page, e.message(), e.code())
        } catch (e: IOException) {
            Logger.e("MoviesRepositoryImpl", "Network Error: ${e.localizedMessage}", e)
            localCacheOrError(page, e.localizedMessage ?: "Network error", null)
        } catch (e: Exception) {
            Logger.e("MoviesRepositoryImpl", "Unexpected Error: ${e.localizedMessage}", e)
            localCacheOrError(page, e.localizedMessage ?: "Something went wrong", null)
        }
    }

    private suspend fun localCacheOrError(
        page: Int,
        message: String?,
        code: Int?
    ): NetworkResult<List<Movie>> {
        val cachedEntities = localDataSource.getCachedPage(page)
        if (cachedEntities.isNotEmpty()) {
            Logger.w("MoviesRepositoryImpl", "Returning Room cached movies for page $page")
            return NetworkResult.Success(cachedEntities.map { it.toDomain() })
        }
        return if (page == 1) {
            Logger.w("MoviesRepositoryImpl", "Seeding Room DB with bundled page 1 fallback movies")
            val seededEntities = localDataSource.seedFallbackPage1()
            NetworkResult.Success(seededEntities.map { it.toDomain() })
        } else {
            NetworkResult.Error(message = message, code = code)
        }
    }
}
