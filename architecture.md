# Project Architecture — JetpackComposeSeries

This document is the architectural blueprint for **JetpackComposeSeries** (`applicationId = "com.chikara.jetpackcomposeseries"`), built with **Kotlin**, **Jetpack Compose**, **Room**, **Retrofit + OkHttp**, **Firebase Auth**, and **Full Package-by-Feature Clean Architecture (without Hilt/Koin)**.

---

## 1. Architectural Overview & Dependency Rule

Each major feature (`auth`, `movies`, `chat`, `profile`) is organized as a vertical slice containing **`data`**, **`domain`**, and **`presentation`** layers, supported by shared **`core`** infrastructure and **`navigation`**:

```text
Presentation (feature/*/presentation/)
  Compose Screens + Immutable *UiState + ViewModel (StateFlow) + ViewModelProvider.Factory
        │ invokes
        ▼
Domain (feature/*/domain/) — Pure Kotlin (no Android / Compose / Retrofit / Room / Firebase imports)
  Domain Models + Repository Interfaces + UseCases + NetworkResult (Success / Error)
        ▲ implements
        │
Data (feature/*/data/)
  RepositoryImpls + RemoteDataSources + LocalDataSources (Room DAO / Cache) + DTOs / Entities / Mappers
```

### Core Principles
- **Strict inward dependencies:** `domain/` has zero Android/framework imports. `presentation/` talks only to `domain/` UseCases and `core/`, never directly to `data/`.
- **Manual Dependency Wiring (No DI Framework):** `core/di/AppContainer.kt` wires the Room database, Retrofit service, data sources, and repositories once in `AppClass`, and `ViewModelProvider.Factory` classes inject UseCases into ViewModels.
- **Unidirectional Data Flow (UDF):** ViewModels expose immutable `StateFlow<*UiState>` collected via `collectAsStateWithLifecycle()`.

---

## 2. Package & File Structure

```text
app/src/main/java/com/chikara/jetpackcomposeseries/
├── AppClass.kt                                      # Initializes AppContainer
├── MainActivity.kt                                  # Creates AuthViewModel via AuthViewModelFactory; hosts AppNavigation
├── core/
│   ├── common/
│   │   └── Logger.kt                                # Safe Log.* wrapper (falls back to stdout in JVM unit tests)
│   ├── database/
│   │   └── AppDatabase.kt                           # Room @Database (entities = [MovieEntity], version = 1)
│   ├── di/
│   │   └── AppContainer.kt                          # Manual singleton dependency container (no Hilt/Koin)
│   ├── network/
│   │   ├── ApiException.kt                          # IOException subclass carrying HTTP code & custom message
│   │   ├── ErrorInterceptor.kt                      # OkHttp Interceptor mapping HTTP/network errors to ApiException
│   │   ├── NetworkResult.kt                         # sealed interface Success(data) / Error(message, code)
│   │   └── RetrofitClient.kt                        # Shared OkHttpClient + Retrofit + generic createService<T>()
│   └── designsystem/
│       ├── components/
│       │   ├── BottomNavItemDataClass.kt
│       │   ├── CommonBottomNavigationBar.kt
│       │   ├── CommonButton.kt
│       │   ├── CommonOutlinedTextField.kt
│       │   ├── CommonTextView.kt
│       │   ├── GlideImageView.kt                    # Glide + Shimmer + LoadingIndicator + tap-to-retry error UI
│       │   └── LoadingIndicator.kt
│       └── theme/
│           ├── Color.kt
│           ├── Theme.kt
│           ├── Type.kt
│           └── Typography.kt                        # OutfitFontFamily + AppTypography size maps
├── feature/
│   ├── auth/
│   │   ├── data/
│   │   │   ├── remote/FirebaseAuthRemoteDataSource.kt
│   │   │   └── repository/AuthRepositoryImpl.kt
│   │   ├── domain/
│   │   │   ├── model/AuthUser.kt
│   │   │   ├── repository/AuthRepository.kt
│   │   │   └── usecase/
│   │   │       ├── CheckAuthStatusUseCase.kt
│   │   │       ├── LoginUseCase.kt
│   │   │       ├── SignOutUseCase.kt
│   │   │       └── SignupUseCase.kt
│   │   └── presentation/
│   │       ├── AuthUiState.kt
│   │       ├── AuthViewModel.kt
│   │       ├── AuthViewModelFactory.kt
│   │       ├── LoginScreen.kt
│   │       └── SignupScreen.kt
│   ├── movies/
│   │   ├── data/
│   │   │   ├── local/
│   │   │   │   ├── dao/MovieDao.kt
│   │   │   │   ├── entity/MovieEntity.kt
│   │   │   │   ├── MoviesFallbackData.kt
│   │   │   │   └── MoviesLocalDataSource.kt
│   │   │   ├── mapper/MovieMappers.kt               # MovieDto.toEntity() & MovieEntity.toDomain()
│   │   │   ├── remote/
│   │   │   │   ├── ApiService.kt
│   │   │   │   ├── MoviesRemoteDataSource.kt
│   │   │   │   └── dto/MoviesResponseDto.kt
│   │   │   └── repository/MoviesRepositoryImpl.kt
│   │   ├── domain/
│   │   │   ├── model/Movie.kt
│   │   │   ├── repository/MoviesRepository.kt
│   │   │   └── usecase/GetPopularMoviesUseCase.kt
│   │   └── presentation/
│   │       ├── MoviesScreen.kt                      # MoviesScreen, MovieItem, PreviewMovieItem
│   │       ├── MoviesUiState.kt
│   │       ├── MoviesViewModel.kt
│   │       └── MoviesViewModelFactory.kt
│   ├── chat/
│   │   ├── data/
│   │   │   ├── local/
│   │   │   │   ├── ChatLocalDataSource.kt
│   │   │   │   ├── dao/ChatDao.kt                   # Scaffold placeholder for future Room expansion
│   │   │   │   ├── entity/ChatEntity.kt             # Scaffold placeholder for future Room expansion
│   │   │   │   └── remote/ChatDto.kt                # Scaffold placeholder for future remote expansion
│   │   │   └── repository/ChatRepositoryImpl.kt
│   │   ├── domain/
│   │   │   ├── model/ChatMessage.kt
│   │   │   ├── repository/ChatRepository.kt
│   │   │   └── usecase/GetChatMessagesUseCase.kt
│   │   └── presentation/
│   │       ├── ChatScreen.kt
│   │       ├── ChatUiState.kt
│   │       ├── ChatViewModel.kt
│   │       └── ChatViewModelFactory.kt
│   ├── profile/                                     # "More" tab
│   │   ├── data/
│   │   │   ├── local/
│   │   │   │   ├── UserProfileLocalDataSource.kt
│   │   │   │   ├── dao/ProfileDao.kt                # Scaffold placeholder for future Room expansion
│   │   │   │   └── entity/ProfileEntity.kt          # Scaffold placeholder for future Room expansion
│   │   │   ├── remote/
│   │   │   │   ├── UserProfileRemoteDataSource.kt   # Scaffold placeholder for future remote expansion
│   │   │   │   └── dto/UserProfileRespDto.kt        # Scaffold placeholder for future remote expansion
│   │   │   └── repository/ProfileRepositoryImpl.kt
│   │   ├── domain/
│   │   │   ├── model/UserProfile.kt
│   │   │   ├── repository/ProfileRepository.kt
│   │   │   └── usecase/GetUserProfileUseCase.kt
│   │   └── presentation/
│   │       ├── ProfileScreen.kt
│   │       ├── ProfileUiState.kt
│   │       ├── ProfileViewModel.kt
│   │       └── ProfileViewModelFactory.kt
│   ├── home/
│   │   └── presentation/HomeScreen.kt               # Bottom navigation shell (Movie, Chat, More)
│   └── splash/
│       └── presentation/SplashScreen.kt             # Startup auth check & animated routing
└── navigation/
    ├── AppNavigation.kt
    └── NavRoutes.kt
```

---

## 3. Navigation & App Startup Flow

```text
AppClass.onCreate() ──▶ AppContainer(context)
  └── MainActivity (AuthViewModel via AuthViewModelFactory)
        └── JetpackComposeSeriesTheme
              └── AppNavigation (NavHost, startDestination = splash_screen)
                    ├── SplashScreen ("splash_screen")
                    │     ├── Authenticated   ──▶ HomeScreen ("home_screen")
                    │     └── Unauthenticated ──▶ LoginScreen ("login_screen")
                    ├── LoginScreen ("login_screen") ◀──▶ SignupScreen ("signup_screen")
                    └── HomeScreen ("home_screen")
                          ├── Tab 0: MoviesScreen (MoviesViewModelFactory)
                          ├── Tab 1: ChatScreen   (ChatViewModelFactory)
                          └── Tab 2: ProfileScreen (ProfileViewModelFactory) + Sign Out
```

- **Decoupled Screens:** `AppNavigation` owns `rememberNavController()` and passes lambda callbacks (`onNavigateToHome`, `onNavigateToLogin`, `onNavigateToSignup`, `onSignedOut`) into screens so feature composables never depend directly on `NavController`.
- **Routes (`navigation/NavRoutes.kt`):** `SplashScreen` (`"splash_screen"`), `LoginScreen` (`"login_screen"`), `SignupScreen` (`"signup_screen"`), `HomeScreen` (`"home_screen"`).

---

## 4. Networking, Error Handling & Local Room Persistence

### Global Network Stack (`core/network/`)
1. **`RetrofitClient`:**
   - `BASE_URL = "https://api.themoviedb.org/3/"`
   - Interceptors attached in order:
     1. `ErrorInterceptor` — wraps downstream calls to convert `SocketTimeoutException`, `UnknownHostException`, `IOException`, and non-2xx HTTP responses (parsing TMDB's `status_message` / `message` JSON or status codes `401`/`403`/`404`/`5xx`) into `ApiException(code, message)`.
     2. `authInterceptor` — appends `?api_key=...` query parameter and `accept: application/json` header.
     3. `HttpLoggingInterceptor` (`Level.BODY`) — logs full request URL, headers, and response body.
   - Timeouts: `connectTimeout = 5s`, `readTimeout = 15s`, `writeTimeout = 15s`, `followRedirects(true)`.
   - Exposes `createService<T>()` for feature APIs.
2. **`NetworkResult<T>`:** `Success(data)` or `Error(message, code = null)`. No UI `Loading` state inside `NetworkResult`; loading is managed by each feature's `*UiState`.

### Three-Model Separation in `feature/movies/`
1. **`MovieDto` (`data/remote/dto/`):** Matches the TMDB JSON wire schema (`poster_path`, `release_date`) inside `MoviesResponseDto`.
2. **`MovieEntity` (`data/local/entity/`):** Room `@Entity(tableName = "movies")` storing `id`, `page`, `positionInPage`, `title`, `overview`, `posterPath`, and `releaseDate`.
3. **`Movie` (`domain/model/`):** Pure Kotlin domain model used by `GetPopularMoviesUseCase`, `MoviesViewModel`, and `MoviesScreen`.

### Caching & Fallback Policy (`MoviesRepositoryImpl`)
- **Online success:** Fetches `MoviesResponseDto` via `MoviesRemoteDataSource`, maps to `MovieEntity` via `toEntity(page, index)`, persists into Room via `MoviesLocalDataSource.savePage(page, entities)` (`@Transaction replaceMoviesForPage` on `MovieDao`), and returns `NetworkResult.Success(entities.map { it.toDomain() })`.
- **Network / HTTP error:** Rethrows `CancellationException`, logs via `Logger.e`, and checks Room via `localDataSource.getCachedPage(page)`.
  - If Room has cached rows for `page`, returns them mapped to `Movie`.
  - If Room is empty and `page == 1`, seeds `MoviesFallbackData` into Room via `localDataSource.seedFallbackPage1()` and returns `NetworkResult.Success`.
  - For `page > 1` with no cached rows, returns `NetworkResult.Error(message, code)` while `MoviesViewModel` sets `isLastPage = true` and preserves loaded items.

---

## 5. Feature Details (Auth, Chat, Profile)

- **Auth (`feature/auth/`):** `FirebaseAuthRemoteDataSource` wraps `FirebaseAuth` callbacks using `suspendCancellableCoroutine`. `LoginUseCase` and `SignupUseCase` validate non-empty credentials before calling `AuthRepository`. `AuthViewModel` emits `AuthUiState` (`Loading`, `Authenticated`, `Unauthenticated`, `Error`).
- **Chat (`feature/chat/`):** `ChatLocalDataSource` supplies chat messages through `ChatRepositoryImpl` → `GetChatMessagesUseCase` → `ChatViewModel` (`ChatUiState`) → `ChatScreen`.
- **Profile (`feature/profile/`):** `ProfileRepositoryImpl` combines `AuthRepository.getCurrentUser()?.email` with `UserProfileLocalDataSource` → `GetUserProfileUseCase` → `ProfileViewModel` (`ProfileUiState`) → `ProfileScreen`.
- **Coroutine Safety:** Every ViewModel attaches `CoroutineExceptionHandler` to `viewModelScope.launch`, and every repository rethrows `CancellationException` before catching general exceptions.

---

## 6. Resources, Design System & Image Loading

- **Manifest Permissions (`AndroidManifest.xml`):** Declares `INTERNET` and `ACCESS_NETWORK_STATE`.
- **Strings (`res/values/strings.xml`):** Single source of truth for all UI copy, formatted labels (`release_date_format`, `error_with_code`, `profile_*_format`, `chat_message_format`), and accessibility descriptions (`image_load_failed_desc`, `loaded_image_desc`).
- **Colors (`res/values/colors.xml` & `core/designsystem/theme/Color.kt`):** Screens primarily use `colorResource(R.color.*)` (`purple_100`, `purple_200`, `purple_400`, `purple_700`, `gray_*`, `white`, `transparent`).
- **Theme (`core/designsystem/theme/Theme.kt`, `res/values/themes.xml`):** `JetpackComposeSeriesTheme` wraps `MaterialTheme` with Android 12+ dynamic color support.
- **Typography (`core/designsystem/theme/Typography.kt`, `res/font/outfit_*.ttf`):** `OutfitFontFamily` (W100–W900) exposed via `AppTypography` size maps (`8, 12, 14, ..., 44` sp).
- **Image Loading (`core/designsystem/components/GlideImageView.kt`):** Loads `https://image.tmdb.org/t/p/w500...` via `Glide` inside `DisposableEffect(imageUrl, retryAttempt)` with `requestManager.clear(target)` cleanup, `LocalInspectionMode` preview safety, shimmer + centered `LoadingIndicator` until `CustomTarget.onResourceReady`, and a tap-to-retry error placeholder.

---

## 7. Unit Testing

Unit tests live in `app/src/test/java/com/chikara/jetpackcomposeseries/CleanArchitectureUseCasesTest.kt` and verify:
- `ErrorInterceptor` HTTP JSON `status_message` parsing (`401`) and `SocketTimeoutException` mapping to `ApiException`
- `GetPopularMoviesUseCase` and `MoviesRepositoryImpl` with a `FakeMovieDao` (caching live results, serving Room cache on offline errors, and seeding page-1 fallback into Room when empty)
- `GetChatMessagesUseCase`, `GetUserProfileUseCase`, and `LoginUseCase` / `SignupUseCase` validation
