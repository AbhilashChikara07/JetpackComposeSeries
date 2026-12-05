# JetpackComposeSeries

An Android application built with **Kotlin** and **Jetpack Compose** featuring Firebase email/password authentication, Compose Navigation, a TMDB popular movies feed with pagination and image caching, and a custom Material 3 design system using the Outfit font family.

---

## Features

- **Splash & Auth Routing:** Animated splash screen that checks the current Firebase session and routes to either the Home screen or Login screen.
- **Email/Password Authentication:** Login and Signup flows backed by Firebase Authentication (`FirebaseAuth`) with loading indicators and Snackbar error feedback.
- **Popular Movies Feed:** Fetches TMDB popular movies via Retrofit + OkHttp (`api_key`, `language=en-US`, `page`), supports end-of-list pagination, includes a bundled page-1 fallback response for unreachable/blocked networks, and loads posters via Glide with shimmer placeholders.
- **Bottom Navigation Tabs:** Three-tab home shell (**Movie**, **Chat**, **More**) with profile view and sign-out support.

---

## Tech Stack

| Area | Technology |
| --- | --- |
| Language & JVM | Kotlin `1.9.10`, Java `17` |
| Android SDK | `minSdk = 28`, `compileSdk = 35`, `targetSdk = 35` |
| Build Tooling | AGP `8.6.0`, Gradle `8.7`, Compose Compiler `1.5.3` |
| UI & Theme | Jetpack Compose (BOM `2025.04.01`), Material 3, Material (`1.5.0`), Accompanist System UI Controller (`0.32.0`) |
| Navigation | Navigation Compose `2.7.7` |
| Auth | Firebase Auth `21.2.0` (`com.google.gms.google-services`) |
| Networking | Retrofit `2.9.0`, Gson Converter, OkHttp `4.12.0` + Logging Interceptor |
| Async | Kotlin Coroutines `1.7.3`, `StateFlow`, `LiveData` |
| Images & Loading | Glide `4.16.0` (with `kapt` compiler), Compose Shimmer `1.3.1` |

---

## Project Documentation

- **[architecture.md](architecture.md)** — Detailed guide to the app's layers, navigation, network setup, fallback handling, resources (`strings.xml`, `colors.xml`), theme/typography, shared widgets, and utilities.
- **[agent.md](agent.md)** — Rules and workflow checklist for AI agents and contributors before modifying code.

---

## Getting Started

### Prerequisites

- Android Studio (with JDK 17 / embedded JBR)
- Android SDK 35
- `app/google-services.json` configured for your Firebase project (Email/Password sign-in enabled in Firebase Console)
- Android device or emulator running API 28+

### Build & Run

```bash
# Build debug APK
./gradlew assembleDebug

# Compile Kotlin sources only (fast check)
./gradlew compileDebugKotlin

# Install and launch on an attached device
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell am start -n com.chikara.jetpackcomposeseries/.MainActivity
```

> **Note:** On networks where `api.themoviedb.org` is unreachable or DNS-blocked, `MoviesRepository` automatically falls back to the bundled page-1 dataset in `MoviesFallbackData` so the Movie tab still renders data, while poster images load from `https://image.tmdb.org/t/p/w500`.
