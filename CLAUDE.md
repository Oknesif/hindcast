# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this
repository.

## What this is

Hindcast is a two-screen Android weather app (Kotlin + Jetpack Compose + Material 3). Its *
*signature feature** is a now-vs-yesterday comparison ("3° warmer than yesterday"), surfaced in the
**FeelsBlock** component. Main screen (today + 7-day forecast for the selected location) ⇄ Locations
screen (search / saved cities / current location).

**The app is fully implemented and feature-complete** across 6 Gradle modules.

## Build & test

```bash
./gradlew assembleDebug          # build the debug APK (also validates the full Hilt graph)
./gradlew installDebug           # build + install on a connected device/emulator
./gradlew test                   # ALL modules' JVM + Robolectric unit tests
./gradlew lint                   # Android lint

# A single module's unit tests / a single test class:
./gradlew :data:testDebugUnitTest
./gradlew :data:testDebugUnitTest --tests "*WeatherAssemblerTest"
./gradlew :features:main:testDebugUnitTest --tests "*MainViewModelTest"
```

- **Tests are JVM + Robolectric only.** There is no instrumented/Compose-UI test suite running (no
  emulator was available during build-out); a `connectedAndroidTest` would need a device. The most
  valuable, fast tests live in `:data` (WMO mapper, `WeatherAssembler` delta logic, repositories)
  and the feature modules' ViewModel tests.
- Most logic is unit-tested with hand-written fakes of the repository/DAO interfaces (no mocking
  framework) + a `MainDispatcherRule` for `viewModelScope`.

## Architecture (the big picture)

Follows the **[Android Guide to app architecture](https://developer.android.com/topic/architecture)
** with an explicit **`:domain` layer** separating domain entities from data representations.
`:domain` is a **pure Kotlin JVM module** (no Android on its classpath) holding the domain
**entities** (`City`, `WeatherSnapshot`, `ForecastDay`, `Condition`, `LocationSource`,
`CachedWeather`) and the **repository interfaces** (`LocationRepository`, `WeatherRepository`).
Features depend on `:domain`, **not** `:data`; repository *implementations* live in `:data` and are
supplied via Hilt (aggregated in `:app`). This is *not* full Clean Architecture — there are **no use
cases**; ViewModels call the repository interfaces directly.

```
:app  →  :features:main, :features:locations, :core:designsystem, :data
:features:main / :features:locations  →  :domain, :core:designsystem   (features never depend on :data or each other)
:data  →  :domain      (api; source of truth: DTOs, Room, location, repository impls, mappers, Hilt modules)
:domain                (pure Kotlin: entities + repository interfaces; depends only on coroutines-core)
:core:designsystem     (theme ONLY — Color/Theme/Type/Shape + HindcastColors; Compose-only, no :data dep)
```

- **Domain entities are pure** (no `@Serializable`). The weather cache is stored as JSON via a
  separate `@Serializable` mirror, `data/local/model/WeatherSnapshotCache` (+ `toCache()`/`toDomain()`
  mappers); `condition` is persisted as the enum name, so existing cached rows still decode.
- **`:app` must depend on `:data` directly** — features no longer do, so `:data`'s Hilt modules would
  otherwise drop off the app's classpath and the DI graph would lose the repository bindings.

- **Hilt is multi-module.** The SingletonComponent modules live in `:data/di/`; they're aggregated
  at `@HiltAndroidApp` in `:app`. **The full DI graph is only validated when `:app` compiles** — a
  missing binding surfaces as an `:app:assembleDebug` failure, not a `:data` one.
- **`:app` owns the single `NavHost`.** Each feature exposes a `mainScreen(...)` /
  `locationsScreen(...)` `NavGraphBuilder` extension + a route constant; the app wires them
  together.
- **Per-feature UI lives in the feature** (`features/*/ui/`). Shared weather iconography
  (`weatherIcon` + the Material Symbols drawables) lives in `:core:designsystem`; only the small
  `DeltaTone` enum is still duplicated across the two features (no shared `:core:ui` yet).

### Data flow that spans files (read these together)

- **Selection is the hub.** `LocationRepository` exposes `observeSelectedLocationId()` (Room
  `app_state`, one row), `observeSavedCities()` (Room `cities`), and `observeCurrentLocation()`.
  `MainViewModel.activeCity` combines all three; selecting a city in Locations writes Room and Main
  recomposes reactively.
- **The current-location slot** has a fixed id `City.CURRENT_LOCATION_ID = "current"`, source `IP`
  (resolved via `ipwho.is`, no Android permission). It is **persisted in the `cities` table** under
  the `"current"` id (filtered out of `observeSavedCities()`, read back with `source = IP`), so it
  survives relaunch and is selectable **offline**. `MainViewModel`'s bootstrap re-resolves via IP
  when online (refreshing the persisted row) and falls back to the persisted row when offline — do
  not reintroduce a path that leaves it null offline (that was the "stuck on Empty" bug). There is
  **no GPS/precise-location path** — the location permission and Play Services dependency are gone.
- **Offline-first weather.** `WeatherRepository.observeWeather(cityId)` emits the Room
  `weather_cache` (a `WeatherSnapshot` stored as JSON); `refresh(cityId, lat, lon)` fetches
  Open-Meteo → `assembleWeatherSnapshot` → upserts the cache (failure leaves the cache untouched).
  Weather refreshes on bootstrap, on **pull-to-refresh** (Material3 `PullToRefreshBox`), and
  **silently when the user selects a city whose cache is > 30 min old**. `refresh()` is guarded by
  an `AtomicBoolean`; the `isRefreshing` `StateFlow` drives the pull indicator and is set **only for
  user-initiated** refreshes, so bootstrap/stale refreshes stay spinner-free. The footer's relative
  time ("x min ago") is kept current by an injected `Flow<Unit>` ticker (`FreshnessTickerModule`,
  co-located in `MainViewModel.kt`).
- **The signature delta** = `round(currentTemp − hourly_temp[yesterday, same local hour])`, computed
  in `WeatherAssembler`. **Open-Meteo is called with `timezone=auto`** (naive-local timestamps
  parsed with `LocalDateTime`) on purpose — the "same local hour" comparison requires it; do **not**
  switch to UTC.
- **Refresh failure is scoped per city** (`MainViewModel.failedCityId`, not a boolean) so a failed
  city's stale/Error state never bleeds onto a newly-selected city.

## Toolchain, conventions & gotchas

- **Multi-module**, modules declared in `settings.gradle.kts`. Each module's `build.gradle.kts` is
  near-identical; versions are centralized in `gradle/libs.versions.toml` (version catalog) — add
  libs there and reference via `libs.*`.
- **AGP 9.2.1 with built-in Kotlin**: the `org.jetbrains.kotlin.android` plugin is intentionally *
  *not applied** (AGP supplies Kotlin). Modules apply `kotlin-compose`/`kotlin-serialization`
  compiler plugins + `hilt` + `ksp` as needed. Kotlin 2.3.21, Compose BOM 2026.05.01,
  `compileSdk 36`/`minSdk 26`, Java 11.
- **KSP runs Hilt + Room codegen.** Its version **must track the Kotlin version** (committed: KSP
  `2.3.9`). Bumping Kotlin without a matching KSP build will fail the `:app`/`:data` KSP tasks.
  Known-good committed baseline is **Kotlin 2.3.21 / KSP 2.3.9**.
- **Non-obvious build requirements (don't remove these):**
    - `gradle.properties`: `android.disallowKotlinSourceSets=false` — required for KSP under AGP 9
      built-in Kotlin.
    - `:data` declares OkHttp **explicitly** (not just transitively via Retrofit) — `NetworkModule`
      uses `okhttp3.MediaType.toMediaType` at compile time.
    - Hilt is **2.59.2** (earlier versions use the AGP `BaseExtension` API removed in AGP 9).
    - Robolectric DAO tests use `@Config(sdk = [34])` (no SDK-36 shadow jar).
- Compose-only UI (no Views/XML layouts); the app launch theme is a small day/night XML theme in
  `:app/res` to avoid a dark-mode flash before Compose paints. Namespace/applicationId:
  `com.oknesif.hindcast`.

## Requirements baseline

Per `README.md` (the product requirements): Kotlin, Coroutines, Jetpack Compose, a clean layered
architecture, **Open-Meteo** for weather data, and **at least one feature module** (satisfied —
there are two). Units are **Celsius**, degree sign only; daily ranges read **low → high**.
