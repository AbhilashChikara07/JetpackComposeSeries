package com.chikara.jetpackcomposeseries

import com.chikara.jetpackcomposeseries.core.network.ApiException
import com.chikara.jetpackcomposeseries.core.network.ErrorInterceptor
import com.chikara.jetpackcomposeseries.core.network.NetworkResult
import com.chikara.jetpackcomposeseries.feature.auth.domain.model.AuthUser
import com.chikara.jetpackcomposeseries.feature.auth.domain.repository.AuthRepository
import com.chikara.jetpackcomposeseries.feature.auth.domain.usecase.LoginUseCase
import com.chikara.jetpackcomposeseries.feature.auth.domain.usecase.SignupUseCase
import com.chikara.jetpackcomposeseries.feature.chat.data.local.ChatLocalDataSource
import com.chikara.jetpackcomposeseries.feature.chat.data.repository.ChatRepositoryImpl
import com.chikara.jetpackcomposeseries.feature.chat.domain.usecase.GetChatMessagesUseCase
import com.chikara.jetpackcomposeseries.feature.movies.data.local.MoviesLocalDataSource
import com.chikara.jetpackcomposeseries.feature.movies.data.local.dao.MovieDao
import com.chikara.jetpackcomposeseries.feature.movies.data.local.entity.MovieEntity
import com.chikara.jetpackcomposeseries.feature.movies.data.remote.ApiService
import com.chikara.jetpackcomposeseries.feature.movies.data.remote.MoviesRemoteDataSource
import com.chikara.jetpackcomposeseries.feature.movies.data.remote.dto.MovieDto
import com.chikara.jetpackcomposeseries.feature.movies.data.remote.dto.MoviesResponseDto
import com.chikara.jetpackcomposeseries.feature.movies.data.repository.MoviesRepositoryImpl
import com.chikara.jetpackcomposeseries.feature.movies.domain.model.Movie
import com.chikara.jetpackcomposeseries.feature.movies.domain.repository.MoviesRepository
import com.chikara.jetpackcomposeseries.feature.movies.domain.usecase.GetPopularMoviesUseCase
import com.chikara.jetpackcomposeseries.feature.profile.data.local.UserProfileLocalDataSource
import com.chikara.jetpackcomposeseries.feature.profile.data.repository.ProfileRepositoryImpl
import com.chikara.jetpackcomposeseries.feature.profile.domain.usecase.GetUserProfileUseCase
import kotlinx.coroutines.runBlocking
import okhttp3.Call
import okhttp3.Connection
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException
import java.net.SocketTimeoutException
import java.util.concurrent.TimeUnit

class CleanArchitectureUseCasesTest {

    private class FakeMovieDao : MovieDao {
        private val stored = mutableListOf<MovieEntity>()

        override suspend fun getMoviesByPage(page: Int): List<MovieEntity> =
            stored.filter { it.page == page }.sortedBy { it.positionInPage }

        override suspend fun insertMovies(movies: List<MovieEntity>) {
            val incomingIds = movies.map { it.id }.toSet()
            stored.removeAll { it.id in incomingIds }
            stored.addAll(movies)
        }

        override suspend fun deleteMoviesByPage(page: Int) {
            stored.removeAll { it.page == page }
        }
    }

    private fun fakeChain(onProceed: (Request) -> Response): Interceptor.Chain {
        val request = Request.Builder().url("https://api.themoviedb.org/3/movie/popular").build()
        return object : Interceptor.Chain {
            override fun request(): Request = request
            override fun proceed(request: Request): Response = onProceed(request)
            override fun connection(): Connection? = null
            override fun call(): Call = throw UnsupportedOperationException()
            override fun connectTimeoutMillis(): Int = 5000
            override fun withConnectTimeout(timeout: Int, unit: TimeUnit): Interceptor.Chain = this
            override fun readTimeoutMillis(): Int = 15000
            override fun withReadTimeout(timeout: Int, unit: TimeUnit): Interceptor.Chain = this
            override fun writeTimeoutMillis(): Int = 15000
            override fun withWriteTimeout(timeout: Int, unit: TimeUnit): Interceptor.Chain = this
        }
    }

    @Test
    fun `errorInterceptor maps HTTP error json status_message to ApiException`() {
        val interceptor = ErrorInterceptor()
        val chain = fakeChain { req ->
            Response.Builder()
                .request(req)
                .protocol(Protocol.HTTP_1_1)
                .code(401)
                .message("Unauthorized")
                .body("""{"status_message":"Invalid API key: You must be granted a valid key."}""".toResponseBody("application/json".toMediaType()))
                .build()
        }

        val thrown = try {
            interceptor.intercept(chain)
            null
        } catch (e: ApiException) {
            e
        }

        assertEquals(401, thrown?.code)
        assertEquals("Error 401: Invalid API key: You must be granted a valid key.", thrown?.message)
    }

    @Test
    fun `errorInterceptor maps SocketTimeoutException to custom ApiException`() {
        val interceptor = ErrorInterceptor()
        val chain = fakeChain { throw SocketTimeoutException("timeout") }

        val thrown = try {
            interceptor.intercept(chain)
            null
        } catch (e: ApiException) {
            e
        }

        assertEquals("Request timed out. Please try again.", thrown?.message)
    }

    @Test
    fun `getPopularMoviesUseCase returns repository movies`() = runBlocking {
        val sampleMovies = listOf(
            Movie(
                id = 1,
                title = "Inception",
                overview = "Dream heist",
                posterPath = "/poster.jpg",
                releaseDate = "2010-07-16"
            )
        )
        val fakeRepository = object : MoviesRepository {
            override suspend fun getPopularMovies(page: Int, language: String): NetworkResult<List<Movie>> {
                return NetworkResult.Success(sampleMovies)
            }
        }

        val result = GetPopularMoviesUseCase(fakeRepository)(page = 1)
        assertTrue(result is NetworkResult.Success)
        assertEquals(sampleMovies, (result as NetworkResult.Success).data)
    }

    @Test
    fun `moviesRepositoryImpl caches remote movies in local dao and serves cache on network error`() = runBlocking {
        val fakeDao = FakeMovieDao()
        var shouldFail = false
        val fakeApi = object : ApiService {
            override suspend fun getPopularMovies(language: String, page: Int): MoviesResponseDto {
                if (shouldFail) throw IOException("Offline")
                return MoviesResponseDto(
                    page = page,
                    results = listOf(
                        MovieDto(
                            id = 101,
                            title = "Live Movie",
                            overview = "From network",
                            poster_path = "/live.jpg",
                            release_date = "2026-12-08"
                        )
                    ),
                    total_pages = 1,
                    total_results = 1
                )
            }
        }

        val repository = MoviesRepositoryImpl(
            remoteDataSource = MoviesRemoteDataSource(fakeApi),
            localDataSource = MoviesLocalDataSource(fakeDao)
        )

        val liveResult = repository.getPopularMovies(page = 1, language = "en-US")
        assertTrue(liveResult is NetworkResult.Success)
        assertEquals("Live Movie", (liveResult as NetworkResult.Success).data.first().title)
        assertEquals(1, fakeDao.getMoviesByPage(1).size)

        shouldFail = true
        val cachedResult = repository.getPopularMovies(page = 1, language = "en-US")
        assertTrue(cachedResult is NetworkResult.Success)
        assertEquals("Live Movie", (cachedResult as NetworkResult.Success).data.first().title)
    }

    @Test
    fun `moviesRepositoryImpl seeds fallback into local dao when network and cache are empty`() = runBlocking {
        val fakeDao = FakeMovieDao()
        val failingApi = object : ApiService {
            override suspend fun getPopularMovies(language: String, page: Int): MoviesResponseDto {
                throw IOException("Offline")
            }
        }

        val repository = MoviesRepositoryImpl(
            remoteDataSource = MoviesRemoteDataSource(failingApi),
            localDataSource = MoviesLocalDataSource(fakeDao)
        )

        val result = repository.getPopularMovies(page = 1, language = "en-US")
        assertTrue(result is NetworkResult.Success)
        assertEquals(20, (result as NetworkResult.Success).data.size)
        assertEquals(20, fakeDao.getMoviesByPage(1).size)
        assertEquals("Avengers: Doomsday", fakeDao.getMoviesByPage(1).first().title)
    }

    @Test
    fun `getChatMessagesUseCase loads local chat messages`() = runBlocking {
        val result = GetChatMessagesUseCase(ChatRepositoryImpl(ChatLocalDataSource()))()

        assertTrue(result is NetworkResult.Success)
        val messages = (result as NetworkResult.Success).data
        assertEquals(4, messages.size)
        assertEquals("John", messages.first().sender)
    }

    @Test
    fun `getUserProfileUseCase uses authenticated email when signed in`() = runBlocking {
        val fakeAuthRepo = object : AuthRepository {
            override fun getCurrentUser(): AuthUser = AuthUser("uid-1", "chikara@example.com")
            override suspend fun login(email: String, password: String): NetworkResult<AuthUser> =
                NetworkResult.Success(getCurrentUser())
            override suspend fun createAccount(email: String, password: String): NetworkResult<AuthUser> =
                NetworkResult.Success(getCurrentUser())
            override fun signOut() = Unit
        }

        val result = GetUserProfileUseCase(
            ProfileRepositoryImpl(UserProfileLocalDataSource(), fakeAuthRepo)
        )()

        assertTrue(result is NetworkResult.Success)
        assertEquals("chikara@example.com", (result as NetworkResult.Success).data.email)
    }

    @Test
    fun `login and signup use cases return Error on blank input`() = runBlocking {
        val fakeAuthRepo = object : AuthRepository {
            override fun getCurrentUser(): AuthUser? = null
            override suspend fun login(email: String, password: String): NetworkResult<AuthUser> =
                NetworkResult.Success(AuthUser("1", email))
            override suspend fun createAccount(email: String, password: String): NetworkResult<AuthUser> =
                NetworkResult.Success(AuthUser("1", email))
            override fun signOut() = Unit
        }

        val loginResult = LoginUseCase(fakeAuthRepo)("   ", "123456")
        val signupResult = SignupUseCase(fakeAuthRepo)("user@test.com", "")

        assertTrue(loginResult is NetworkResult.Error)
        assertEquals("Email and password are required", (loginResult as NetworkResult.Error).message)
        assertTrue(signupResult is NetworkResult.Error)
        assertEquals("Email and password are required", (signupResult as NetworkResult.Error).message)
    }
}
