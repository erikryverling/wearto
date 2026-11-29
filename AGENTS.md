# WearTo

Multi-module Android and Wear OS application for adding items to Todoist with minimal effort.

## Build & Environment

- **Verify:** `./gradlew check` (Android lint with warnings as errors + unit tests)
- **Assemble:** `./gradlew assembleDebug` (mobile and Wear OS debug APKs)

## Terminology

- **Todoist connection:** WearTo holds the user's Todoist credential; it does not guarantee Todoist still accepts it. Use "Todoist connection" rather than "verified Todoist login".

## Read on demand

- **Architecture — [module layout & seams](docs/agents/architecture.md)**: when creating modules, adding features, placing shared UI/data, or modifying `gradle/build-logic` or `buildSrc`.
- **Conventions — [tech stack & storage](docs/agents/conventions.md)**: when implementing UI, DI, networking, storage, or ViewModel state.
- **Testing — [frameworks & legacy mocks](docs/agents/testing.md)**: when writing or reviewing unit tests.
- **Releasing — [publishing scripts & approval](docs/agents/releasing.md)**: when preparing or executing a Play Store release.
