# LUMORA NEXT — Phase 01 Baseline

**Status:** Initial engineering baseline  
**Base repository:** LiquidGlassLauncher-v4  
**Base branch:** main  
**Working branch:** lumora-next/phase-01-foundation  
**Scope:** Assessment and safe foundation work; no package ID, signing identity, or user-data migration changes.

## Repository baseline

- Android application built with Kotlin, Jetpack Compose, Android Gradle Plugin 8.7.2, Kotlin 2.0.21, and JDK 17.
- Current namespace/applicationId: `com.ios27.liquidglass.launcher`.
- Current minSdk: 26; targetSdk: 35; versionName: 5.0.0-iOS27-Authentic.
- The app currently has a single `MainActivity.kt` of approximately 35 KB, alongside data, service, overlay, component, and theme source files.
- Settings are persisted through `SharedPreferences` in `LauncherPrefs`.
- No Gradle Wrapper or test source tree was present in the inspected main-branch tree.
- The existing release workflow can publish a GitHub Release when triggered on main/master or manually. This phase does not invoke that workflow.

## Confirmed risks requiring remediation

1. The app-lock PIN has a hard-coded default and is persisted as a plain string in SharedPreferences.
2. The release build currently selects the debug signing configuration. A production signing strategy must be designed separately; no signing key or credentials should be committed.
3. The weather repository defaults to fixed coordinates. Location selection and permission behavior require an explicit product decision.
4. The activity currently owns a broad set of UI and platform responsibilities; refactoring must be incremental and preserve behavior.
5. Manifest permissions and special-use foreground service declarations require a permission-by-permission justification and runtime review.

## Non-negotiable compatibility safeguards

- Do not change `applicationId`, namespace, signing identity, or data-storage keys until the installed APK identity and signing certificate have been verified.
- Do not delete or rename existing preference keys without a tested migration.
- Do not replace existing features with placeholders.
- Do not publish a release APK from this phase.
- Any security migration must include backward-compatibility handling and tests before rollout.

## Phase 01 sequence

1. Establish pull-request validation without publishing releases.
2. Add a reproducible test/build baseline and record failures.
3. Inspect app-lock flows and design a secure migration from the current PIN storage.
4. Introduce tests around settings persistence and critical launcher behavior.
5. Begin incremental separation of platform services, state, and UI only after baseline tests exist.

## Verification status

This document records static repository inspection only. No successful local build, emulator run, or physical-device test is claimed.
