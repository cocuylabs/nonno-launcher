# Nonno Launcher

Open-source Android launcher for older adults (anti-scam, anti-malicious apps, accessibility, trusted family helper). Solo project by JC Mujica (Cocuy Labs). Parent defaults live in `~/Code/jc/CLAUDE.md`.

## Before you start

Read `docs/NEXT.md` first, then `docs/DECISIONS.md` and `docs/PLAN.md`. Those files are the source of truth from the planning chat. Do not contradict them. Also read `docs/CRITICAL.md`: 14 critical rules (user safety first, never a dead end, fail open, emergency calls always reachable) that no feature may break.

## Differences from the other projects

This is **native Android (Kotlin + Jetpack Compose)**, not Expo/Next.js: a launcher needs the HOME role and `CallScreeningService`. The usual stack defaults (Astro/Next/Supabase/Expo) do not apply. The MVP has **no backend**.

## Build & run

Gradle project at the repo root (Kotlin DSL, version catalog in `gradle/libs.versions.toml`), single module `:app`. JDK 17+, Android SDK with platform `android-37.2`.

- Debug build: `./gradlew assemblePlayDebug` (or `assembleFossDebug`).
- Tests: `./gradlew testPlayDebugUnitTest`. Lint: `./gradlew lintPlayDebug` (warnings are errors).
- Format: `./gradlew spotlessApply` (ktlint, config in `.editorconfig`); CI runs `spotlessCheck`.
- Release (R8 on): `./gradlew assemblePlayRelease`. Signing reads git-ignored `keystore.properties` (see `keystore.properties.example`); without it the APK is unsigned.
- Package: `xyz.cocuylabs.nonno`. Flavors (dimension `distribution`): `play` (official) and `foss`, same features, no paywalled functionality.
- Stack: Compose Material 3, Navigation 3, ViewModel + StateFlow, manual DI (`AppContainer`). No network permission, no analytics.

## Workflow

- Solo dev: no PR flow, committing straight to `main` is fine.
- Conventional commits (`feat:` / `fix:` / `chore:` / `docs:` ...). Sign off with `-s` (DCO).
- The repo is [github.com/cocuylabs/nonno-launcher](https://github.com/cocuylabs/nonno-launcher) (public, `cocuylabs` org). Do not push until JC asks for that push.
- Ship fast; tests only for tricky logic (call-risk scoring, pairing/QR, approval flow, PIN).
- Strict Kotlin, no hardcoded strings (English source in `values/`, plus `values-es/` and `values-pt-rBR/`).

## Product rules (do not break)

1. **Never reject a call by default.** Missing a medicine delivery or a doctor is worse than spam. Only warn; silencing needs explicit opt-in from the family helper.
2. Avoid `AccessibilityService` and SMS/call-log permissions in the MVP (Google Play restrictions). Use `CallScreeningService`, the HOME role and Android's own APIs.
3. Hidden/unknown numbers never reach `CallScreeningService`; do not claim to cover them.
4. Nothing leaves the phone without consent. No analytics by default.
5. UI for seniors: one action per screen, min 20 sp body text, min 56 dp buttons, contrast WCAG AA or better, plain text labels, no hidden gestures.
6. The name "Nonno" and the logo are trademarks (`TRADEMARK.md`).

## Design

Atkinson Hyperlegible Next. Cream `#FFFCF5` background, navy `#14213D` text, secondary `#43506B`, primary `#0B4F6C`, action `#0A6B3F`, danger `#A61B1B`, warning `#FFD166`, dark background `#0F1B2E`. Logo: shield variant of the second "n" ("no-no"). Sketches live in `design/`.

## Where things are

- `app/src/main/java/xyz/cocuylabs/nonno/` code: `home/` (launcher screen), `help/` (PIN gate + help), `callscreening/` (`NonnoCallScreeningService` + pure `CallRiskScorer`), `apps/` (launching real apps), `navigation/`, `ui/theme/`, `clock/`.
- `app/src/main/res/` strings in `values/` (English source), `values-es/`, `values-pt-rBR/`; font in `font/`.
- `app/src/test/` unit tests (risk scoring, PIN logic).
- `.github/workflows/ci.yml` CI, `.github/dependabot.yml`.
- `docs/` — start with `NEXT.md`, then `DECISIONS.md` and `PLAN.md`. `design/` logo sketches. `store-listing/` Google Play texts per locale (`en-US`, `es-419`, `pt-BR`).
- `third_party/` licenses of bundled assets (Atkinson Hyperlegible Next, OFL).

## Known placeholders (must not ship)

- The PIN is chosen on the phone and stored as a salted hash (`HashedPinStore`). There is no default PIN.
- The family tile opens a paired helper, or explains that pairing is in Help. Call warnings are notifications. The service always allows the call, and silences only after an explicit opt-in.
- A new app stays off the home screen until the helper allows it in Options. Nonno cannot block the install or close other apps. The helper can reorder and hide any home button, including Phone and Help. If Help is hidden, a button stays so settings are reachable. Messages, Camera, and Photos start on the home screen.
- The delivery window is 1, 2, or 4 hours, or the rest of today until local midnight. Calls still ring. A signed `nonno://delivery` link can start it. Ending it early asks for the PIN.
- Launcher icon is the vector shield (navy field, cream shield, plus a monochrome version). The wordmark is still a sketch in `design/`.
