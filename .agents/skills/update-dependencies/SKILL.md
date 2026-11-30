---
name: update-dependencies
description: Updates Gradle and library versions in the project.
disable-model-invocation: true
---

## Version policy

- **Target files:** `gradle/libs.versions.toml` (including inline library or plugin versions) and `gradle/wrapper/gradle-wrapper.properties`.
- **Stability order:** Prefer the latest stable release; if only pre-releases exist, prefer `rc` > `beta` > `alpha`.
- **Intentional pins:** Honor existing inline `#` comments documenting compatibility or coupling constraints. When holding a version back, add an inline `#` comment explaining why.

## Steps

### 1. Research and update versions

1. Check upstream releases for Gradle (`gradle.org`), Gradle plugins (`plugins.gradle.org`), Google Maven (`maven.google.com`), and Maven Central (`repo1.maven.org` or `mvnrepository.com`).
2. Update every version in both target files per the version policy.

Done when every version in both target files is either at its latest eligible release or annotated with an inline `#` comment explaining the pin.

### 2. Verify build, lint, and tests

1. Run `./gradlew check` (pass `--refresh-dependencies` if Gradle fails to resolve a confirmed upstream version).
2. Resolve compilation, lint, or test failures in production code or by pinning the breaking dependency with an inline `#` comment, keeping existing tests intact.

Done when `./gradlew check` passes with all existing tests intact.

### 3. Smoke-test both apps on emulators

1. Build both debug APKs with `./gradlew assembleDebug`.
2. Start `Pixel_9_Pro_API_36` (mobile) and `Wear_OS_Small_Round_API_36` (Wear OS). Pass `-s <serial>` to `adb` when multiple devices are attached.
3. Install each debug APK onto its matching emulator, launch `se.yverling.wearto.debug`, and confirm the process stays alive with clean `logcat` (no fatal exceptions).

Done when both apps launch on their emulators, `pidof se.yverling.wearto.debug` reports a running process on each, and `logcat` shows no fatal exceptions.

### 4. Summarize and land

1. Present a concise summary of all updated and newly pinned versions, then wait for explicit user approval.
2. Once approved, commit the changes with the title `Update dependencies` and push.

Done when the user has approved the summary and the `Update dependencies` commit is pushed.
