# Nonno Launcher

Open-source Android launcher for older adults (anti-scam, anti-malicious apps, accessibility, trusted family helper). Solo project by JC Mujica (Cocuy Labs). Parent defaults live in `~/Code/jc/CLAUDE.md`.

## Differences from the other projects
This is **native Android (Kotlin + Jetpack Compose)**, not Expo/Next.js: a launcher needs the HOME role and `CallScreeningService`. The usual stack defaults (Astro/Next/Supabase/Expo) do not apply. The MVP has **no backend**.

## Build & run
- Open `app/` in Android Studio or use Gradle: `./gradlew assembleDebug`, `./gradlew test`, `./gradlew lint`.
- Package: `xyz.cocuylabs.nonno`. Variants: `play` (official) and `foss`, same features, no paywalled functionality.

## Workflow
- Solo dev: no PR flow, committing straight to `main` is fine.
- Conventional commits (`feat:` / `fix:` / `chore:` ...). Sign off with `-s` (DCO).
- Ship fast; tests only for tricky logic (call-risk scoring, pairing/QR, approval flow).
- Strict Kotlin, no hardcoded strings (English source in `values/`, plus `values-es/` and `values-pt-rBR/`).

## Product rules (do not break)
1. **Never reject a call by default.** Missing a medicine delivery or a doctor is worse than spam. Only warn; silencing needs explicit opt-in from the family helper.
2. Avoid `AccessibilityService` and SMS/call-log permissions in the MVP (Google Play restrictions). Use `CallScreeningService`, the HOME role and Android's own APIs.
3. Hidden/unknown numbers never reach `CallScreeningService`; do not claim to cover them.
4. Nothing leaves the phone without consent. No analytics by default.
5. UI for seniors: one action per screen, min 20 sp body text, min 56 dp buttons, contrast WCAG AA or better, plain text labels, no hidden gestures.
6. The name "Nonno" and the logo are trademarks (`TRADEMARK.md`).

## Design
Atkinson Hyperlegible Next. Cream `#FFFCF5` background, navy `#14213D` text, primary `#0B4F6C`, action `#0A6B3F`, danger `#A61B1B`, warning `#FFD166`. Logo: shield variant of the second "n" ("no-no").

## Where things are
- `app/` Android project (to be created).
- `docs/` decisions and plan exports.
- `design/` logo sketches and brand assets.
- `store-listing/` Google Play texts per locale (`en-US`, `es-419`, `pt-BR`).
