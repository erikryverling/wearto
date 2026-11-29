---
name: update-dependencies
description: Updates Gradle and library versions in the project.
disable-model-invocation: true
---

## Version policy

- **Target files:** `gradle/libs.versions.toml` (including any inline library or plugin versions) and `gradle/wrapper/gradle-wrapper.properties`.
- **Stability order:** Prefer the latest stable release; if only pre-releases exist, prefer `rc` > `beta` > `alpha`.
- **Intentional pins:** Honor existing inline `#` comments documenting compatibility or coupling constraints. When holding a version back, add an inline `#` comment explaining why.
- **Registry cache:** If Gradle fails to resolve a newly published version confirmed upstream, pass `--refresh-dependencies` (for example, `./gradlew assembleDebug --refresh-dependencies`).

## Steps

### 1. Research and update versions

1. Check upstream releases for Gradle (`gradle.org`), Gradle plugins (`plugins.gradle.org`), Google Maven (`maven.google.com`), and Maven Central (`mvnrepository.com` or `repo1.maven.org`).
2. Update every version in both target files per the version policy.

Done when every version in both target files is either at its latest eligible release or annotated with an inline `#` comment explaining the pin.

### 2. Verify build, lint, and tests

1. Run `./gradlew check`.
2. Resolve compilation, lint, or test failures in production code or by pinning the breaking dependency with an inline `#` comment, keeping existing tests intact.

Done when `./gradlew check` passes with existing tests unmodified.

### 3. Smoke-test both apps on emulators

1. Build both debug APKs with `./gradlew assembleDebug`.
2. Start `Pixel_9_Pro_API_36` (mobile) and `Wear_OS_Small_Round_API_36` (Wear OS). Pass `-s <serial>` to `adb` when multiple devices are attached.
3. Install each debug APK onto its matching emulator, launch `se.yverling.wearto.debug`, and confirm the process stays alive with no fatal exception in `logcat`.

Done when both apps launch and remain running crash-free on their respective emulators.

### 4. Summarize and land

1. Present a concise summary of all updated and newly pinned versions, then wait for explicit user approval.
2. Once approved, commit the changes with the title `Update dependencies` and push.
