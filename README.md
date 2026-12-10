# JetpackComposeSeries

An Android application built with **Kotlin**, **Jetpack Compose**, and **Full Package-by-Feature Clean Architecture (without DI / Hilt)** featuring Firebase email/password authentication, Compose Navigation, a TMDB popular movies feed with local caching/fallback, Chat and Profile tabs, and a shared Material 3 design system using the Outfit font family.

---

## Architecture

- **`core/`** — Shared logging (`Logger`), global networking + centralized error handling (`core/network/`: `RetrofitClient`, `ErrorInterceptor`, `ApiException`, `NetworkResult`), Room database (`core/database/AppDatabase.kt`), manual `AppContainer` (`core/di/AppContainer.kt`), and shared Compose design system (`core/designsystem/`)
- **`feature/auth/`** — `data`, `domain`, and `presentation` layers for Firebase Login & Signup
- **`feature/movies/`** — `data` (`MovieDto`, Room `MovieEntity` + `MovieDao`, mappers, repository), `domain`, and `presentation` layers for TMDB popular movies, pagination, Room caching, and page-1 fallback
- **`feature/chat/`** — `data`, `domain`, and `presentation` layers for Chat messages
- **`feature/profile/`** — `data`, `domain`, and `presentation` layers for Profile ("More") and Sign Out
- **`feature/home/` & `feature/splash/`** — Presentation shells for Bottom Navigation and Splash routing
- **`navigation/`** — Centralized `NavRoutes` and `AppNavigation`

---

## Project Documentation

- **[architecture.md](architecture.md)** — Full Clean Architecture blueprint across all feature slices, manual `AppContainer` wiring, `UiState` + `StateFlow`, resources, and theming.
- **[agent.md](agent.md)** — Rules and checklist for AI agents and contributors.

---

## Build & Test

```bash
# Run unit tests
./gradlew testDebugUnitTest

# Build debug APK
./gradlew assembleDebug

# Install and launch on an attached device
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell am start -n com.chikara.jetpackcomposeseries/.MainActivity
```

---

## CI/CD (GitHub Actions)

- **[.github/workflows/android-ci.yml](.github/workflows/android-ci.yml)** — Runs `testDebugUnitTest`, `lintDebug`, and `assembleDebug` on pushes and pull requests to `main`.
- **[.github/workflows/release-aab.yml](.github/workflows/release-aab.yml)** — Runs on `v*` tag pushes or manual `workflow_dispatch` to build and sign `app-release.aab`, upload the bundle and R8 `mapping.txt` as artifacts, and optionally publish to Google Play when `PLAY_STORE_SERVICE_ACCOUNT_JSON` is configured.

Required GitHub Actions secrets for release builds (`Settings -> Secrets and variables -> Actions`):
- `KEYSTORE_BASE64` — Base64 string of `app/upload-keystore.jks` (`base64 -i app/upload-keystore.jks`)
- `KEYSTORE_STORE_PASSWORD`
- `KEYSTORE_KEY_ALIAS`
- `KEYSTORE_KEY_PASSWORD`
- `PLAY_STORE_SERVICE_ACCOUNT_JSON` *(optional, for Google Play upload)*
