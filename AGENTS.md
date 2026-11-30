# WearTo

Multi-module Android and Wear OS application for adding items to Todoist with minimal effort.

## Build & Environment

- **Verify:** `./gradlew check` (Android lint with warnings as errors + unit tests)
- **Assemble:** `./gradlew assembleDebug` (mobile and Wear OS debug APKs)

## Terminology

- **Todoist connection:** WearTo holds the user's Todoist credential without guaranteeing Todoist still accepts it; describe this state as "Todoist connection".

## Read on demand

- **Architecture — [module seams & placement](docs/agents/architecture.md)**: when creating modules, placing features or shared code, or editing `gradle/build-logic` or `buildSrc`.
- **Conventions — [tech stack & storage](docs/agents/conventions.md)**: when implementing UI, DI, networking, sync, storage, or ViewModels.
- **Testing — [frameworks & legacy mocks](docs/agents/testing.md)**: when writing or reviewing unit tests.
- **Releasing — [publishing scripts & approval](docs/agents/releasing.md)**: when preparing or executing a Play Store release.
