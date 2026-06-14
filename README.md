# Hindcast

An Android weather app showing today's conditions and a 7-day forecast. Its
distinctive feature is a **now-vs-yesterday** comparison ("3° warmer than
yesterday"), surfaced in the signature **FeelsBlock** component. Two screens — a
**Main** screen (today + week for the selected location) and a **Locations** screen
(search / saved cities / current location).

## Features

- Today's weather for the selected location.
- 7-day forecast.
- Current location via IP geolocation (no runtime permission required).
- Search for and save other cities; switch between them.
- **Offline-first**: the last fetched weather is cached and shown (marked stale)
  when there's no connection; a persisted current location stays selectable offline.
- **Pull-to-refresh**, plus a silent background refresh when you open a city whose
  cached weather is older than 30 minutes.
- The signature **vs-yesterday delta** (`round(nowTemp − yesterdayTempSameHour)`).

All user-facing copy is in string resources (localizable). Units are Celsius (degree
sign only); daily ranges read low → high.

## Build & run

Requires **JDK 21** to run the build — the Gradle daemon is pinned to Java 21 in
`gradle/gradle-daemon-jvm.properties` (Gradle 9 needs 17+ at minimum). The app modules
still *target* Java 11 bytecode (`minSdk 26`); that's the produced class-file version,
independent of the JDK that runs Gradle.

```bash
./gradlew assembleDebug     # build the debug APK (also validates the full Hilt graph)
./gradlew installDebug      # build + install on a connected device/emulator
./gradlew test              # all modules' JVM + Robolectric unit tests
./gradlew detekt            # static analysis (Kotlin), with ktlint-based formatting rules
./gradlew lint              # Android lint

# a single module / test class:
./gradlew :data:testDebugUnitTest --tests "*WeatherAssemblerTest"
./gradlew :features:main:testDebugUnitTest --tests "*MainViewModelTest"
```

## Architecture

Follows the [Android Guide to App Architecture](https://developer.android.com/topic/architecture)
(MVVM, unidirectional state) with an explicit **domain layer** separating domain
entities from data representations. It is *not* full Clean Architecture — there are
**no use cases**; ViewModels call repository interfaces directly.

```
:app  →  :features:main, :features:locations, :core:designsystem, :data
:features:main / :features:locations  →  :domain, :core:designsystem   (features never depend on :data or each other)
:data  →  :domain          (DTOs, Room, repository impls, mappers, Hilt modules)
:domain                    (pure Kotlin JVM: entities + repository interfaces)
:core:designsystem         (Material 3 theme + weather iconography)
```

- **`:domain`** is a pure Kotlin JVM module (no Android on its classpath). It holds the
  domain entities (`City`, `WeatherSnapshot`, `ForecastDay`, `Condition`,
  `LocationSource`, `CachedWeather`) and the repository interfaces. Entities are pure
  (no serialization); the weather cache is persisted via a separate `@Serializable`
  mirror in `:data` with mappers.
- **`:data`** owns the Open-Meteo + IP-geolocation Retrofit DTOs, Room (`cities`,
  `app_state`, `weather_cache`), repository implementations, and mappers. Weather is
  **offline-first**: the UI observes the Room cache; a refresh fetches Open-Meteo and
  upserts the cache (failure leaves the cache intact).
- **Features** are independent Compose modules, each exposing a `NavGraphBuilder`
  extension; **`:app`** owns the single `NavHost` and aggregates the Hilt graph.
- **DI is multi-module Hilt**: `SingletonComponent` modules live in `:data`, aggregated
  at `@HiltAndroidApp` in `:app` (so the full graph is validated when `:app` compiles).

### Notable decisions

- **Domain vs data entities** are kept separate and enforced at the module boundary —
  features depend on `:domain`, never `:data`.
- **Current location is IP-based only** (no GPS / no location permission / no Play
  Services), persisted so it survives relaunch and is selectable offline.
- **Open-Meteo is queried with `timezone=auto`** (naive-local timestamps) so the
  "same local hour yesterday" comparison that powers the delta is correct.
- **Tests are JVM + Robolectric only** (no instrumented suite), with hand-written fakes
  of the repository/DAO interfaces — fast and device-free.

## Tools & libraries

| Area | Choice |
|------|--------|
| Language / async | Kotlin 2.3.21, Coroutines + Flow |
| UI | Jetpack Compose (BOM 2026.05.01), Material 3, Navigation Compose |
| DI | Hilt 2.59.2 |
| Networking | Retrofit 3.0.0 + OkHttp 5.4.0, kotlinx.serialization (JSON) |
| Persistence | Room 2.8.4 |
| Weather data | [Open-Meteo](https://open-meteo.com/) (incl. `past_days=1` for yesterday) |
| Build | AGP 9.2.1 (built-in Kotlin), KSP, Gradle version catalog |
| Quality | detekt (+ ktlint formatting), Android lint |
| Testing | JUnit4, Robolectric 4.16.1, coroutines-test |

Toolchain: `compileSdk 36` / `minSdk 26`, Java 11. Versions are centralized in
`gradle/libs.versions.toml`.

## Project layout

```
app/                  application module: NavHost, MainActivity, Hilt @HiltAndroidApp, launcher icon
domain/               pure-Kotlin entities + repository interfaces
data/                 DTOs, Room, repository impls, mappers, Hilt modules
features/main/        Main screen (today + 7-day + FeelsBlock)
features/locations/   Locations screen (search / saved / current)
core/designsystem/    Material 3 theme + weather icons
```

## Development

This project was built with the help of **[Claude Code](https://claude.com/claude-code)**,
Anthropic's agentic coding tool.