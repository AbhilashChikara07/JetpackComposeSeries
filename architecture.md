# Project Architecture

This document describes the **Full Package-by-Feature Clean Architecture (without DI / Hilt)** of **JetpackComposeSeries** (`applicationId = "com.chikara.jetpackcomposeseries"`).

---

## 1. Clean Architecture Dependency Rule

Each feature (`auth`, `movies`, `chat`, `profile`) is organized as a vertical slice with its own **`data`**, **`domain`**, and **`presentation`** layers:

```text
Presentation (feature/*/presentation/)
  Composable Screens + Immutable *UiState + ViewModel (StateFlow) + ViewModelProvider.Factory
        │ invokes
        ▼
Domain (feature/*/domain/) — Pure Kotlin (no Android / Compose / Retrofit / Firebase imports)
  Domain Models + Repository Interfaces + UseCases + NetworkResult (Success / Error)
        ▲ implements
        │
Data (feature/*/data/)
  RepositoryImpls + RemoteDataSources + LocalDataSources + DTOs & toDomain() Mappers
```

Manual dependency wiring lives in **`core/di/AppContainer.kt`**, instantiated once in **`AppClass`** and passed into **`MainActivity`** and **`AppNavigation`** (zero Hilt/Koin).

---

## 2. Package & File Layout

```text
app/src/main/java/com/chikara/jetpackcomposeseries/
├── AppClass.kt
├── MainActivity.kt
├── core/
│   ├── common/
│   │   └── Logger.kt
│   ├── database/
│   │   └── AppDatabase.kt
│   ├── di/
│   │   └── AppContainer.kt
│   ├── network/
│   │   ├── ApiException.kt
│   │   ├── ErrorInterceptor.kt
│   │   ├── NetworkResult.kt
│   │   └── RetrofitClient.kt
│   └── designsystem/
│       ├── components/
│       │   ├── BottomNavItemDataClass.kt
│       │   ├── CommonBottomNavigationBar.kt
│       │   ├── CommonButton.kt
│       │   ├── CommonOutlinedTextField.kt
│       │   ├── CommonTextView.kt
│       │   ├── GlideImageView.kt
│       │   └── LoadingIndicator.kt
│       └── theme/
│           ├── Color.kt
│           ├── Theme.kt
│           ├── Type.kt
│           └── Typography.kt
├── feature/
│   ├── auth/
│   │   ├── data/ (remote/FirebaseAuthRemoteDataSource, repository/AuthRepositoryImpl)
│   │   ├── domain/ (model/AuthUser, repository/AuthRepository, usecase/*)
│   │   └── presentation/ (AuthUiState, AuthViewModel, AuthViewModelFactory, LoginScreen, SignupScreen)
│   ├── movies/
│   │   ├── data/ (local/{dao/MovieDao, entity/MovieEntity, MoviesLocalDataSource, MoviesFallbackData}, mapper/MovieMappers, remote/*, repository/MoviesRepositoryImpl)
│   │   ├── domain/ (model/Movie, repository/MoviesRepository, usecase/GetPopularMoviesUseCase)
│   │   └── presentation/ (MoviesUiState, MoviesViewModel, MoviesViewModelFactory, MoviesScreen)
│   ├── chat/
│   │   ├── data/ (local/ChatLocalDataSource, repository/ChatRepositoryImpl)
│   │   ├── domain/ (model/ChatMessage, repository/ChatRepository, usecase/GetChatMessagesUseCase)
│   │   └── presentation/ (ChatUiState, ChatViewModel, ChatViewModelFactory, ChatScreen)
│   ├── profile/
│   │   ├── data/ (local/ProfileLocalDataSource, repository/ProfileRepositoryImpl)
│   │   ├── domain/ (model/UserProfile, repository/ProfileRepository, usecase/GetUserProfileUseCase)
│   │   └── presentation/ (ProfileUiState, ProfileViewModel, ProfileViewModelFactory, ProfileScreen)
│   ├── home/
│   │   └── presentation/HomeScreen.kt
│   └── splash/
│       └── presentation/SplashScreen.kt
└── navigation/
    ├── AppNavigation.kt
    └── NavRoutes.kt
```

---

## 3. Navigation & State Flow

- **`navigation/AppNavigation.kt`:** Owns `rememberNavController()` and passes navigation callbacks (`onNavigateToHome`, `onNavigateToLogin`, `onNavigateToSignup`, `onSignedOut`) into screens so feature screens remain decoupled from `NavController`.
- **ViewModels:** All ViewModels (`AuthViewModel`, `MoviesViewModel`, `ChatViewModel`, `ProfileViewModel`) expose immutable `StateFlow<*UiState>` collected via `collectAsStateWithLifecycle()`, attach `CoroutineExceptionHandler` to `viewModelScope.launch`, and delegate business logic to domain UseCases.
- **Error Handling & `NetworkResult`:** `ErrorInterceptor` in `core/network/` converts HTTP status codes, TMDB error payloads, and network timeouts/host errors into `ApiException(code, message)`. Repositories and UseCases return `NetworkResult<T>` (`Success` / `Error(message, code)`), and ViewModels map errors into `*UiState` (`errorMessage: String?`).

---

## 4. Resources, Design System & Image Loading

- **Strings (`res/values/strings.xml`):** Single source of truth for all UI copy, formatted labels, error messages, and `contentDescription` strings.
- **Colors (`res/values/colors.xml` & `core/designsystem/theme/Color.kt`):** Screens use `colorResource(R.color.*)` (`purple_100`, `purple_200`, `purple_400`, `purple_700`, `gray_*`, `white`, `transparent`).
- **Typography (`core/designsystem/theme/Typography.kt`, `res/font/`):** `OutfitFontFamily` (W100–W900) exposed through `AppTypography` size maps (`8, 12, 14, ..., 44` sp).
- **Images (`core/designsystem/components/GlideImageView.kt`):** Uses `Glide` + `DisposableEffect` + `rememberShimmer` + `LoadingIndicator` until bitmap delivery, with tap-to-retry error UI via `stringResource(R.string.image_load_failed)`.
