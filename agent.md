# Agent Rules & Working Guide

Follow these rules before planning or making any change in this repository.

---

## 1. Before Starting Any Work

1. **Read the architecture first:** Always read [architecture.md](architecture.md) and [README.md](README.md) before modifying code so you understand the app's screens, network pipeline, theme, and known quirks.
2. **Understand the target area in code:** Before editing, inspect the actual files involved (screen, ViewModel, repository, API service, theme/resources) rather than assuming standard Android templates.
3. **Check `package` declarations:** Files in this repo use a mix of `com.chikara.jetpackcomposeseries.*`, `com.example.app.*`, and top-level (no `package`) declarations. Verify imports and package names before adding or referencing any composable, model, or utility.

---

## 2. Project Conventions & Reuse Rules

- **Use existing UI widgets:** Prefer `CommonOutlinedTextField`, `CommonButton`, `CommonTextView`, `LoadingIndicator`, `CommonBottomNavigationBar`, and `GlideImageView` instead of creating duplicate one-off wrappers.
- **Follow the color & typography system:**
  - Use `colorResource(R.color.*)` from `res/values/colors.xml` (`purple_100`, `purple_200`, `purple_400`, `purple_700`, etc.) to stay visually consistent with existing screens.
  - Use `AppTypography.<role>[<size>]` (from `ui/theme/Typography.kt`, sizes in `fontSizes`: `8, 12, 14, ..., 44`) for Outfit typography, and only use keys present in `fontSizes`.
- **Centralize all strings in `strings.xml` (Single Source of Truth):**
  - **Never** hardcode UI text, labels, button titles, error messages, or `contentDescription` strings directly in Kotlin/Compose files.
  - Always define strings in a single place in `app/src/main/res/values/strings.xml` and reference them using `stringResource(R.string.<key>)` (or `R.string.<key>` for `CommonButton`).
  - Before adding a new string, check `strings.xml` to reuse existing keys if one already exists.
- **Use `Logger` for logging:** Use `com.chikara.jetpackcomposeseries.utils.Logger` instead of raw `println` or ad-hoc `Log.*` calls where appropriate.
- **Use `NavRoutes` for navigation:** Always navigate with `NavRoutes.*.route` (`splash_screen`, `login_screen`, `signup_screen`, `home_screen`) rather than raw string literals.

---

## 3. Networking, Data & Permissions Rules

- **Follow the repository pattern:** Keep network calls inside `ApiService` → `MoviesRepository` (wrapped in `ResultState` on `Dispatchers.IO`, always rethrowing `CancellationException`) → `ViewModel` (`StateFlow`, with `CoroutineExceptionHandler` on root `viewModelScope.launch` calls) → Composable UI. Do not call `RetrofitClient.api` directly from composables.
- **Preserve fallback & pagination behavior:**
  - Keep `MoviesFallbackData` page-1 fallback intact in `MoviesRepository` unless explicitly asked to change/remove it.
  - Keep `state = listState` wired to `LazyColumn` in `MovieList.kt` and preserve `isLastPage` / `movieList` guards in `MoviesViewModel` so pagination does not wipe loaded items or loop infinitely on errors.
- **Keep Manifest permissions intact:** Ensure `android.permission.INTERNET` and `android.permission.ACCESS_NETWORK_STATE` remain declared in `app/src/main/AndroidManifest.xml`.
- **Keep `MoviesRepository()` zero-arg compatible** (or update `MoviesViewModel` / ViewModel factory accordingly) so `viewModel()` calls in composables do not crash at runtime.

---

## 4. Compose & Preview Rules

- Keep `@Preview` functions compiling: always include `import androidx.compose.ui.tooling.preview.Preview` and pass all required fields to data classes (`Movie`, etc.).
- Preserve safe keyboard and system-bar handling (`imePadding()`, `navigationBarsPadding()`, `BackHandler`) on auth and home screens.

---

## 5. Verification Before Finishing

1. **Build/compile check:** Run `./gradlew compileDebugKotlin` or `./gradlew assembleDebug` after your final edit and verify `BUILD SUCCESSFUL` with zero errors.
2. **Device verification (when an Android device/emulator is attached):**
   - Check `adb devices -l`
   - Install `app/build/outputs/apk/debug/app-debug.apk` and launch `com.chikara.jetpackcomposeseries/.MainActivity`
   - Check `adb logcat` for runtime exceptions, `OkHttpClient`, or `MoviesRepository` errors.
3. **Be accurate in reporting:** Only report file paths, symbol names, and build/test/device results that you directly observed after your final edits.
