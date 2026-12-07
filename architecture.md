# Project Architecture

This document describes the architecture, data flow, networking, resources, theming, shared components, and utilities of **JetpackComposeSeries** (`applicationId = "com.chikara.jetpackcomposeseries"`).

---

## 1. High-Level Structure & Screen Flow

The app follows a single-activity Compose architecture (`MainActivity`) with `NavHost` routing (`AppNavigation`) and ViewModel-backed state management:

```text
MainActivity (instantiates AuthViewModel)
  └── JetpackComposeSeriesTheme
        └── AppNavigation (NavHost, startDestination = splash_screen)
              ├── SplashScreen ("splash_screen")
              │     ├── Authenticated   ──▶ HomeScreen ("home_screen")
              │     └── UnAuthenticated ──▶ LoginScreen ("login_screen")
              ├── LoginScreen ("login_screen")  ◀──▶ SignupScreen ("signup_screen")
              └── HomeScreen ("home_screen")
                    ├── Tab 0: MoviesList()  ──▶ MoviesViewModel ──▶ MoviesRepository ──▶ RetrofitClient / MoviesFallbackData
                    ├── Tab 1: Chat()
                    └── Tab 2: More() (Profile & Sign Out)
```

### Key Entry Points

- `app/src/main/AndroidManifest.xml` — Registers `AppClass`, `MainActivity` (launcher), and declares `INTERNET` and `ACCESS_NETWORK_STATE` permissions.
- `app/src/main/java/com/chikara/jetpackcomposeseries/AppClass.kt` — `Application` subclass.
- `app/src/main/java/com/chikara/jetpackcomposeseries/MainActivity.kt` — Hosts `AuthViewModel` via `viewModels()` and renders `AppNavigation` inside `JetpackComposeSeriesTheme`.
- `app/src/main/java/com/chikara/jetpackcomposeseries/ui/navigation/NavRoutes.kt` & `AppNavigation.kt` — Defines `NavRoutes` (`splash_screen`, `login_screen`, `signup_screen`, `home_screen`) and slide transition animations.

---

## 2. Package & File Layout

> **Important quirk:** Some files use `package com.example.app.*` or no `package` declaration (top-level package) alongside `package com.chikara.jetpackcomposeseries.*`. Always check the top `package` line of a file before importing or moving symbols.

```text
app/src/main/java/com/chikara/jetpackcomposeseries/
├── AppClass.kt                              # pkg: com.chikara.jetpackcomposeseries
├── MainActivity.kt                          # pkg: com.chikara.jetpackcomposeseries
└── ui/
    ├── arguments/MainActivityArgument.kt    # Parcelable/Serializable nav argument model
    ├── auth/
    │   ├── login/LoginScreen.kt             # pkg: com.chikara.jetpackcomposeseries.ui.main
    │   ├── signup/SignupScreen.kt           # pkg: com.chikara.jetpackcomposeseries.ui.main
    │   └── viewModel/AuthViewModel.kt       # pkg: com.chikara.jetpackcomposeseries.ui.auth.viewModel
    ├── chat/Chat.kt                         # (no package declaration) static chat list UI
    ├── composableWidget/
    │   ├── CommonOutlinedTextField.kt       # (no package declaration)
    │   ├── CommonSolidButton.kt             # pkg: com.chikara.jetpackcomposeseries.ui.common (fun CommonButton)
    │   ├── CommonTextView.kt                # pkg: com.chikara.jetpackcomposeseries.ui.composableWidget
    │   ├── LoadingIndicator.kt              # (no package declaration)
    │   └── commponTab/
    │       ├── BottomNavItemDataClass.kt    # pkg: com.chikara.jetpackcomposeseries.ui.common
    │       └── CommonBottomNavigationBar.kt # pkg: com.chikara.jetpackcomposeseries.ui.common
    ├── data/
    │   ├── di/RetrofitClient.kt             # pkg: com.example.app.data.remote
    │   ├── remote/ApiService.kt             # pkg: com.example.app.data.remote (active)
    │   ├── remote/MovieApiService.kt        # pkg: com.chikara.jetpackcomposeseries.data.remote.api (unused)
    │   ├── repository/MoviesRepository.kt   # pkg: com.example.app.data.repository
    │   ├── repository/MoviesFallbackData.kt # pkg: com.example.app.data.repository
    │   └── util/ResultState.kt              # pkg: com.example.app.util
    ├── home/
    │   ├── HomeScreen.kt                    # pkg: com.chikara.jetpackcomposeseries.ui.main
    │   ├── MovieList.kt                     # pkg: com.example.app.ui.movies
    │   └── viewModel/
    │       ├── MoviesViewModel.kt           # pkg: com.example.app.ui.movies
    │       └── MoviesViewModelFactory.kt    # pkg: com.example.app.ui.movies
    ├── model/MoviesResponse.kt              # pkg: com.example.app.data.remote
    ├── more/More.kt                         # (no package declaration) fun More(...)
    ├── navigation/
    │   ├── AppNavigation.kt                 # pkg: com.chikara.jetpackcomposeseries.ui.navigation
    │   └── NavRoutes.kt                     # pkg: com.chikara.jetpackcomposeseries.ui.navigation
    ├── splash/SplashScreen.kt               # pkg: com.chikara.jetpackcomposeseries.ui.splash
    ├── theme/
    │   ├── Color.kt                         # pkg: com.chikara.jetpackcomposeseries.ui.theme
    │   ├── Theme.kt                         # pkg: com.chikara.jetpackcomposeseries.ui.theme
    │   ├── Type.kt                          # pkg: com.chikara.jetpackcomposeseries.ui.theme
    │   └── Typography.kt                    # pkg: com.chikara.jetpackcomposeseries.ui.theme
    └── utill/
        ├── GlideImageView.kt                # pkg: com.example.app.ui.common
        └── Logger.kt                        # pkg: com.chikara.jetpackcomposeseries.utils
```

---

## 3. Network Layer & Data Flow (Home Screen Movies)

### Request Stack

1. **Client (`ui/data/di/RetrofitClient.kt`):**
   - `BASE_URL`: `"https://api.themoviedb.org/3/"`
   - `API_KEY`: TMDB v3 API key (`d1b913d196c5bf34e8901b1a3cc4b959`) appended to every request URL as `?api_key=...` by `authInterceptor`, along with header `accept: application/json`.
   - `HttpLoggingInterceptor` set to `Level.BODY` for request/response visibility in Logcat.
   - Timeouts: `connectTimeout = 5s`, `readTimeout = 15s`, `writeTimeout = 15s`, `followRedirects(true)`.
   - Uses `GsonConverterFactory.create()`.
2. **Endpoint (`ui/data/remote/ApiService.kt`):**
   - `@GET("movie/popular")` with `@Query("language") language: String = "en-US"` and `@Query("page") page: Int = 1`.
   - Produces: `GET https://api.themoviedb.org/3/movie/popular?language=en-US&page=1&api_key=...`
   - Note: `MovieApiService.kt` is an older unused interface returning `Response<MoviesResponse>`.
3. **Models (`ui/model/MoviesResponse.kt`):**
   - `MoviesResponse(page, results, total_pages, total_results)`
   - `Movie(id, title, overview, poster_path, release_date)`
4. **State Wrapper (`ui/data/util/ResultState.kt`):**
   - `sealed class ResultState<out T>`: `Success(data)`, `Error(code, message)`, `Loading`.
5. **Repository & Offline/Blocked Fallback (`ui/data/repository/MoviesRepository.kt` & `MoviesFallbackData.kt`):**
   - Executes `api.getPopularMovies` on `Dispatchers.IO`.
   - Rethrows `CancellationException` and catches `HttpException`, `IOException`, and `Exception` (logged via `Logger.e("MoviesRepository", ...)`).
   - **Page-1 fallback:** If `page == 1` fails (for example when `api.themoviedb.org` is unreachable or DNS-blocked by an ISP), `MoviesRepository` logs a warning and returns `ResultState.Success(MoviesFallbackData.getPopularMoviesPage1())` parsed via `Gson`.
   - For `page > 1`, errors return `ResultState.Error(code, message)` so fallback items are not duplicated on scroll.
6. **ViewModel & Factory (`ui/home/viewModel/MoviesViewModel.kt`, `MoviesViewModelFactory.kt`):**
   - `MoviesViewModel` is instantiated through `MoviesViewModelFactory`.
   - Uses a `CoroutineExceptionHandler` attached to `viewModelScope.launch(exceptionHandler)` as a safety net for uncaught coroutine exceptions (logs via `Logger.e`, resets `isLoading`, and emits `ResultState.Error` if the list is empty).
   - Exposes `moviesState: StateFlow<ResultState<List<Movie>>>` starting at `ResultState.Loading`.
   - Maintains `movieList`, `currentPage`, `isLoading`, and `isLastPage`.
   - On `page > 1` failure when `movieList` is non-empty, sets `isLastPage = true` and preserves the loaded list.
7. **UI & Pagination (`ui/home/MovieList.kt`):**
   - Obtains `MoviesViewModel` via `viewModel(factory = MoviesViewModelFactory())` and calls `viewModel.fetchPopularMovies()` in `LaunchedEffect(Unit)` if not already `Success`.
   - Observes `listState = rememberLazyListState()` via `snapshotFlow` and passes `state = listState` to `LazyColumn` to trigger `viewModel.loadNextPage()` when the last item becomes visible.
   - Displays `LoadingIndicator()` during loading, `MovieItem` cards on success, and `CommonTextView` + a **Retry** `Button` on error.

---

## 4. Image Loading

- **`ui/utill/GlideImageView.kt`:**
  - Composable wrapper around `Glide.with(context.applicationContext).asBitmap().load(imageUrl)` managed via `DisposableEffect(imageUrl, retryAttempt)` with target cleanup on dispose (`requestManager.clear(target)`) and `LocalInspectionMode` safety for Compose `@Preview`.
  - Applies `CenterCrop()` and pixel-converted `RoundedCorners(...)` (`LocalDensity`).
  - Shows a full-size shimmer placeholder (`rememberShimmer(ShimmerBounds.View)`) plus centered `LoadingIndicator()` until `CustomTarget.onResourceReady` delivers the bitmap.
  - Handles `null`/blank URLs and Glide load failures by logging via `Logger.e` and displaying an error state (`Icons.Default.Warning` + `stringResource(R.string.image_load_failed)`) that supports tap-to-retry.
  - `MovieItem` builds poster URLs as `"https://image.tmdb.org/t/p/w500$it"` when `movie.poster_path` is non-blank (passing `null` otherwise).

---

## 5. Authentication Flow

- **`ui/auth/viewModel/AuthViewModel.kt`:**
  - Wraps `FirebaseAuth.getInstance()` configured via `app/google-services.json`.
  - Exposes `authState: MutableLiveData<AuthState>` (`Authenticated`, `UnAuthenticated`, `Loading`, `onError(error)`).
  - Supports `checkForAuth()`, `login(email, password)`, `createSignup(email, password)`, and `signOut()`.
- **Screens:**
  - `SplashScreen.kt`: Animates title scale, sets purple status bar color via `rememberSystemUiController()`, and navigates based on `authState`.
  - `LoginScreen.kt` & `SignupScreen.kt`: Use `CommonOutlinedTextField`, `CommonButton`, `LoadingIndicator`, and `SnackbarHost`.

---

## 6. Resources, Strings, Colors, Theme & Typography

### Strings (`app/src/main/res/values/strings.xml`)
- **Single source of truth for UI copy:** All user-facing labels, buttons, error messages, and accessibility descriptions live in `res/values/strings.xml` and are referenced in Compose via `stringResource(R.string.*)`.
- Defined keys include:
  - Auth & navigation: `app_name`, `jetpack_compose_text`, `email`, `password`, `login`, `signup`, `createAccount`, `alreadyHaveAnAccount`, `or`, `loginOut` (`"LogOut"`).
  - Errors, retries & image descriptions: `something_went_wrong`, `image_load_failed` (`"Failed to load\nTap to retry"`), `image_load_failed_desc`, `loaded_image_desc`, `retry`, `unknown`, `no_title`, `release_date_format`, `error_with_code`.
  - Tabs & screen copy: `tab_movie`, `tab_chat`, `tab_more`, `chats`, `profile_info`, `sample_profile_name`, `sample_profile_email`, `sample_profile_password`.
  - Legacy entry: `api_key` (bearer token string).

### Colors (`app/src/main/res/values/colors.xml` & `ui/theme/Color.kt`)
- **Primary resource palette (`colors.xml`)** — actively used across screens and widgets via `colorResource(R.color.*)`:
  - Purple scale: `purple_50` (`#F3E5F5`) through `purple_900` (`#4A148C`), plus accents `purple_A100`–`purple_A700`.
    - Commonly used: `purple_100` (`#E1BEE7`, screen backgrounds), `purple_200` (`#CE93D8`, bottom bar), `purple_400` (`#AB47BC`, text field borders/text), `purple_700` (`#7B1FA2`, primary buttons, headings, indicators).
  - Grays & basics: `gray_50`–`gray_900`, `gray_A100`–`gray_A700`, `teal_200`, `teal_700`, `black`, `white`, `transparent`.
- **Material 3 theme tokens (`ui/theme/Color.kt`):** `Purple80`, `PurpleGrey80`, `Pink80`, `Purple40`, `PurpleGrey40`, `Pink40`.

### Theme (`ui/theme/Theme.kt` & `res/values/themes.xml`)
- `themes.xml` defines `Theme.JetpackComposeSeries` (`parent="android:Theme.Material.Light.NoActionBar"`).
- `JetpackComposeSeriesTheme` wraps `MaterialTheme` with `DarkColorScheme` / `LightColorScheme` and enables Android 12+ dynamic colors (`dynamicColor = true`).

### Typography & Fonts (`ui/theme/Typography.kt`, `Type.kt`, `res/font/`)
- Bundled font files: `outfit_thin.ttf` (W100) through `outfit_black.ttf` (W900) mapped to `OutfitFontFamily`.
- `AppTypography` exposes size-indexed `Map<Int, TextStyle>` maps for `displayLarge/Medium/Small`, `headlineLarge/Medium/Small`, `bodyLarge/Medium/Small`, and `labelLarge/Medium/Small` across sizes `8, 12, 14, 16, 18, 20, 22, 24, 26, 28, 30, 32, 34, 36, 38, 40, 42, 44` (sp).
  - Example usage: `AppTypography.headlineLarge[16]!!`.
- `Type.kt` provides the fallback Material 3 `Typography` passed to `MaterialTheme`.

---

## 7. Shared UI Widgets & Utilities

| Component | File | Purpose |
| --- | --- | --- |
| `CommonOutlinedTextField` | `ui/composableWidget/CommonOutlinedTextField.kt` | Styled `OutlinedTextField` with purple palette and `PasswordVisualTransformation` for `KeyboardType.Password`. |
| `CommonButton` | `ui/composableWidget/CommonSolidButton.kt` | Full-width rounded `Button` backed by `stringResource(textResId)` and `colorResource`. |
| `CommonTextView` | `ui/composableWidget/CommonTextView.kt` | Styled `Text` wrapper defaulting to `AppTypography.headlineLarge[30]!!` and `R.color.purple_700`. |
| `LoadingIndicator` | `ui/composableWidget/LoadingIndicator.kt` | 45.dp `CircularProgressIndicator` styled with `R.color.purple_700`. |
| `CommonBottomNavigationBar` | `ui/composableWidget/commponTab/CommonBottomNavigationBar.kt` | 65.dp Material 3 `NavigationBar` using `BottomNavItemDataClass`. |
| `GlideImageView` | `ui/utill/GlideImageView.kt` | Async image composable using Glide + Shimmer placeholder + error icon. |
| `Logger` | `ui/utill/Logger.kt` | Thin wrapper around `android.util.Log` (`d`, `i`, `w`, `e`, `v`, `print`) with default tag `"AppLogger"`. |

---

## 8. Known Quirks & Tech Debt

- **Mixed package names:** `ui/home/`, `ui/data/`, `ui/model/`, and `GlideImageView.kt` use `com.example.app.*`, while `Chat.kt`, `Mode.kt`, `CommonOutlinedTextField.kt`, and `LoadingIndicator.kt` have no `package` declaration.
- **Unused / placeholder code:** `MovieApiService.kt` is unused; `More.kt` displays static profile info and calls `navController?.navigate("login")` / `popUpTo("home")` instead of `NavRoutes.LoginScreen.route` / `NavRoutes.HomeScreen.route`; `MainActivityArgument.kt` is commented out in `NavRoutes.kt` and `AppNavigation.kt`.
- **Hardcoded credentials in source:** `RetrofitClient.kt` embeds `API_KEY` directly (though `local.properties` also defines `TMDB_API_KEY`).
