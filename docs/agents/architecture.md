# Architecture & Modules

Feature-based multi-module architecture separating mobile, Wear OS, and shared infrastructure (see `settings.gradle.kts` for the full module list).

## Module Seams

- **App entry points (`:mobile:app`, `:wear:app`):** Application setup, navigation hosts, and Wearable `DataLayerListenerService` receivers.
- **Sync seam (`:mobile:data:items` ↔ `:wear:data:items`):** `:mobile:data:items` caches mobile items in Room and pushes presets via `ItemsSyncPublisher`; `:wear:data:items` receives them via `ItemSyncClient` and caches them in its own Room database.
- **Shared mobile networking (`:mobile:common:network`):** Ktor client configuration and shared auth/network exceptions (`InvalidTokenException`, `NoTokenException`, `NetworkException`).
- **UI modules:** Place cross-platform components (such as `LoadingScreen`) in `:common:ui`; place platform-specific themes and components in `:mobile:common:design-system` or `:wear:common:design-system`.
- **Build configuration:** `buildSrc/src/main/kotlin/Versions.kt` defines SDK and JVM versions (`minSdk`, `compileSdk`, `targetSdkMobile`, `targetSdkWear`, `jvm`); `gradle/build-logic` defines the `libs.plugins.convention.*` plugins applied in module `build.gradle.kts` files.
- **Test utilities (`:test:utils`):** Shared test helpers (such as `MainDispatcherExtension`), wired into modules by convention plugins.

## Placement Rules

- Add features under `mobile/feature/<name>` or `wear/feature/<name>`.
- Place data sources and repositories under `mobile/data/<name>` or `wear/data/<name>`.
