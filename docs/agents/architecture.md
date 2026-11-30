# Architecture & Modules

Feature-based multi-module architecture separating mobile, Wear OS, and shared infrastructure (see `settings.gradle.kts` for the full module list).

## Module Seams

- **App entry points (`:mobile:app`, `:wear:app`):** Application setup, navigation hosts, and Wearable `DataLayerListenerService` receivers.
- **Items & sync seam (`:mobile:data:items` ↔ `:wear:data:items`):** `:mobile:data:items` pushes preset items via `ItemsSyncPublisher`; `:wear:data:items` receives them via `ItemSyncClient`.
- **Task submission (`:mobile:data:item`):** Singular module that posts individual tasks to Todoist (`TasksEndpoint` / `ItemRepository`), separate from `:mobile:data:items`.
- **Shared mobile networking (`:mobile:common:network`):** Ktor client configuration and shared auth/network exceptions (`InvalidTokenException`, `NoTokenException`, `NetworkException`).
- **Build configuration:** `buildSrc/src/main/kotlin/Versions.kt` holds SDK and JVM versions and is compiled directly into `gradle/build-logic` (`convention/build.gradle.kts`), which defines the `libs.plugins.convention.*` plugins.
- **Test utilities (`:test:utils`):** Shared test helpers, wired into modules automatically by convention plugins.

## Placement Rules

- **Features:** Place under `mobile/feature/<name>` or `wear/feature/<name>`.
- **Data:** Place data sources and repositories under `mobile/data/<name>` or `wear/data/<name>`.
- **UI:** Place cross-platform components (such as `LoadingScreen`) in `:common:ui`; place platform-specific themes and components in `:mobile:common:design-system` or `:wear:common:design-system`.
- **Test helpers:** Place shared test helpers in `:test:utils`.
