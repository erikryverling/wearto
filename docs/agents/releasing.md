# Releasing

## Preconditions

- Obtain explicit user approval before running either release script.
- Confirm `git status` shows a clean working tree (each script runs `git commit -am`, committing all tracked modifications).
- Pass a semantic version `X.Y.Z` (e.g., `2.1.0`).

## Commands

- **Mobile:** `./bin/release-mobile <version>`
- **Wear OS:** `./bin/release-wear <version>`

## Side Effects

Each script performs irreversible remote and publishing steps:
1. Increments `versionCode` and sets `versionName` in `mobile/app/build.gradle.kts` or `wear/app/build.gradle.kts`.
2. Commits the version bump and pushes to `origin`.
3. Creates and pushes git tag `m<version>` or `w<version>`.
4. Runs `bundle update`, commits `Gemfile.lock` if changed, and pushes.
5. Runs Fastlane (`release_mobile` or `release_wear`) to build a release `.aab` and upload to Google Play.
