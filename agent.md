# Agent Rules & Working Guide

Follow these rules before planning or making any change in this repository.

---

## 1. Before Starting Any Work

1. **Read the architecture first:** Always read [architecture.md](architecture.md) and [README.md](README.md) before modifying code so you understand the Package-by-Feature Clean Architecture, `AppContainer`, navigation, and design system.
2. **Inspect target files before editing:** Read the specific screen, ViewModel, factory, use case, repository, and data source files involved.

---

## 2. Clean Architecture & No-DI Rules

- **Strict layer boundaries inside each `feature/<name>/`:**
  - `domain/` must remain pure Kotlin (zero Android, Compose, Retrofit, or Firebase imports). Return `NetworkResult<T>` (`Success` / `Error`) — never UI `Loading` states.
  - `presentation/` (Screens, `*UiState`, `ViewModel`, `ViewModelProvider.Factory`) must only depend on `domain/`, `core/common/`, `core/network/NetworkResult`, and `core/designsystem/` — never import `data/` or `NavController` directly into feature screens (pass navigation lambdas from `AppNavigation`).
  - `data/` implements `domain/repository/*` interfaces, owns remote DTOs (`*Dto.kt`), Room entities/DAOs (`*Entity.kt`, `*Dao.kt`), mappers (`toEntity()`, `toDomain()`), and coordinates remote/local data sources.
  - Shared networking (`RetrofitClient`, `ErrorInterceptor`, `ApiException`, `NetworkResult` in `core/network/`) and shared Room DB (`AppDatabase` in `core/database/`) belong in `core/` (never inside a specific `feature/` package); feature-specific Retrofit interfaces (`ApiService`) and Room DAOs/Entities stay inside `feature/<name>/data/`.
- **No DI frameworks (no Hilt/Koin) unless requested:** Wire dependencies manually in `core/di/AppContainer.kt` and `ViewModelProvider.Factory` classes.

---

## 3. Design System, Strings & Conventions

- **Use `core/designsystem/`:** Reuse `CommonOutlinedTextField`, `CommonButton`, `CommonTextView`, `LoadingIndicator`, `CommonBottomNavigationBar`, and `GlideImageView`.
- **Follow the color & typography system:** Use `colorResource(R.color.*)` and `AppTypography.<role>[<size>]` (sizes in `fontSizes`: `8, 12, 14, ..., 44`).
- **Centralize all strings in `strings.xml` (Single Source of Truth):**
  - **Never** hardcode UI text, labels, button titles, error messages, or `contentDescription` strings in Kotlin/Compose files.
  - Always define them in `app/src/main/res/values/strings.xml` and reference via `stringResource(R.string.<key>)` (or `R.string.<key>` for `CommonButton`).
- **Use `Logger` and `NavRoutes`:** Log via `com.chikara.jetpackcomposeseries.core.common.Logger` and define routes in `navigation/NavRoutes.kt`.

---

## 4. Coroutines, Networking & Compose Rules

- **Handle coroutine exceptions safely:** Attach `CoroutineExceptionHandler` to root `viewModelScope.launch` calls, and always rethrow `CancellationException` in `data/` `try/catch` blocks.
- **Preserve fallback, pagination & permissions:** Keep `MoviesLocalDataSource` / `MoviesFallbackData` page-1 fallback, `LazyColumn(state = listState)` pagination, and `INTERNET` / `ACCESS_NETWORK_STATE` permissions in `AndroidManifest.xml` intact.
- **Keep `@Preview` functions valid:** Import `androidx.compose.ui.tooling.preview.Preview` and provide all required domain model parameters.

---

## 5. Verification Before Finishing

1. **Test & build:** Run `./gradlew testDebugUnitTest assembleDebug` after your final edit and verify `BUILD SUCCESSFUL` with zero errors.
2. **Device verification (when an Android device/emulator is attached):** Install `app-debug.apk`, launch `MainActivity`, and inspect `adb logcat`.
3. **Report only observed facts:** Cite only file paths, symbol names, and command/test outputs directly observed after your final edits.
