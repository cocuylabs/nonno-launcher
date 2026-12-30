# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

# Nonno Launcher

Open-source Android launcher for older adults (anti-scam, anti-malicious apps, accessibility, trusted family helper). Solo project by JC Mujica (Cocuy Labs). Parent defaults live in `~/Code/jc/CLAUDE.md`.

## Before you start

Read `docs/STATUS.md` first (what is live, in flight, and open), then `docs/SCOPE.md` (what Nonno is, the north-star metric, the non-goals, and the rules every new feature must pass) and `docs/CRITICAL.md`: 15 critical rules (user safety first, never a dead end, fail open, emergency calls always reachable) that no feature may break. When two of them clash, the lower number wins, and `CRITICAL.md` wins over `SCOPE.md`. Then `docs/ROADMAP.md` and the plan in `plans/` for the work at hand. `docs/DECISIONS.md` is the dated decision log and `docs/NEXT.md` the work log; `docs/PLAN.md` is the original plan. Do not contradict them. The docs are written in Spanish. `docs/INTEGRATION.md` is the contract every feature meets before it ships (one place on the home screen, one row in its Settings page, the same components and tokens, design in `design/system/` reviewed by JC first; CRITICAL rule 15), `docs/VOICE.md` is the copy voice (read it before touching strings), `docs/PUBLISHING.md` the release steps, `docs/UX-RECOMPOSITION.md` maps each screen to its redesign, and `docs/TEXTOS-REVISION.md` lists user-facing copy still waiting for review.

## Differences from the other projects

This is **native Android (Kotlin + Jetpack Compose)**, not Expo/Next.js: a launcher needs the HOME role and `CallScreeningService`. The usual stack defaults (Astro/Next/Supabase/Expo) do not apply. The MVP has **no backend**.

## Build & run

Gradle project at the repo root (Kotlin DSL, version catalog in `gradle/libs.versions.toml`), single module `:app`. JDK 17+, Android SDK with platform `android-37.2`. `minSdk` 26.

- Debug build: `./gradlew assemblePlayDebug` (or `assembleFossDebug`).
- Tests: `./gradlew testPlayDebugUnitTest`. Single class or method: `./gradlew testPlayDebugUnitTest --tests "xyz.cocuylabs.nonno.help.PinHasherTest"` (append `.methodName` for one test). JVM-only unit tests; `unitTests.isReturnDefaultValues = true`.
- UI guard: `scripts/ui-guard.sh`. Screenshots: `./gradlew verifyRoborazziPlayDebug` (record with `recordRoborazziPlayDebug`).
- Lint: `./gradlew lintPlayDebug`. Warnings are errors, and `app/lint.xml` makes `MissingTranslation` and `HardcodedText` errors.
- Kotlin compiler warnings are errors too (`allWarningsAsErrors`): an unused parameter or deprecated API fails the build.
- Format: `./gradlew spotlessApply` (ktlint, config in `.editorconfig`); CI runs `spotlessCheck`.
- CI (`.github/workflows/ci.yml`) runs spotlessCheck, unit tests, and lint for **both** flavors, then assembles debug and unsigned R8 release for both. Run `foss` too when a change touches flavor-specific code.
- Release (R8 on): `./gradlew assemblePlayRelease`. Signing reads git-ignored `keystore.properties` (see `keystore.properties.example`); without it the APK is unsigned.
- Package: `xyz.cocuylabs.nonno`. Flavors (dimension `distribution`): `play` (official) and `foss`. `play` is paid upfront (JC, 2026-12-28). The 7-day free trial (plan 020) is paused behind `BuildConfig.PAID_UPFRONT = true`, with no billing library; it resumes only if the plan's trigger fires. `foss` has every feature, no trial and no billing. `BuildConfig.DISTRIBUTION` tells them apart.
- Stack: Compose Material 3, Navigation 3, ViewModel + StateFlow, manual DI (`AppContainer`). No `INTERNET` permission (only `ACCESS_NETWORK_STATE`, to say there is no connection), no analytics.

## Architecture

- **Startup:** `NonnoApp` builds one `AppContainer`, then starts `AppWatch` (package-change watcher that quarantines new apps) and re-schedules delivery-window alarms. Everything that needs state reaches it through `(application as NonnoApp).container`.
- **State:** each store (`HashedPinStore`, `PairingStore`, `FamilySettings`, `QuarantineStore`, `DeliveryWindowStore`, `HomeBackground`, ...) wraps private `SharedPreferences` and exposes flows. No database. Stores must tolerate corrupt or missing values (CRITICAL rule 6).
- **UI:** a single `MainActivity` (HOME + LAUNCHER intent filters, `singleTask`) hosts `NonnoNavHost`. Routes are `@Serializable` `NavKey`s declared in `navigation/NonnoNavHost.kt`; each `entry<Key>` builds its ViewModel with `viewModelFactory { initializer { ... } }` from container fields. Home is the root: Back there does nothing, and the system Home button bumps `MainActivity.returnHome` to pop the stack back to the grid. Add a screen by adding a key and an entry there.
- **Other entry points** (all in the manifest): `NonnoCallScreeningService` (must return within 5 s and fail open via `runCatching`; the scoring itself is the pure, tested `CallRiskScorer`), `CallWarningReceiver` (notification actions), `FamilyAlertActivity`, `NewAppActivity` (new-app quarantine decision), `DeliveryLinkActivity` (`nonno://delivery` deep link), `DeliveryAlarmReceiver` (also on boot), `ChangeLinkActivity` (`nonno://change`, plan 016: a change signed with the pairing secret that the person accepts), `SharedMessageActivity` (Share → Check with Nonno), `MagnifierActivity` (plan 011, CameraX; the camera closes when the screen does), the phone app of plan 003 (`NonnoInCallService`, `CallActivity` over the lock screen, `DialerActivity`, switched off unless Nonno holds the phone role, and `CallActionReceiver`), and the alarm receivers for medicines and check-ins.
- **Screen shell:** follow `docs/INTEGRATION.md`. Every configurable feature is declared once in `ui/features/FeatureCatalog.kt` (page, position, control, home place, «Así se ve» preview); settings pages draw their rows from it, and `FeatureCatalogTest` checks for clashes and rewrites `docs/FEATURES.md` when it drifts (rerun the tests and commit the map). The top of both homes is the Dynamic Header (`ui/DynamicHeader.kt`): the clock, or one notice in its place by `HeaderSlot`, at one height so the grid never moves. Every notice has its own switch in Settings, on from the factory; the special-access notice there replaced the full screen Nonno used to show on start. Reference screenshots live in `app/src/test/screenshots/` (`./gradlew recordRoborazziPlayDebug` to update, `verifyRoborazziPlayDebug` in CI); `scripts/ui-guard.sh` rejects raw `dp`/`sp`, colors, toasts, dialogs and Material's `Button` outside `ui/`. Build screens on `ui/NonnoScreen` and the shared pieces in `ui/NonnoComponents.kt`. Sizes and gaps come from `ui/theme/Tokens.kt` (`Space`, `Radius`, `Measure`), not raw `dp`. Text scale is capped at 2× (`FontScale.kt`).
- **Feature flags:** `ui/theme/UxFlags` holds redesign ideas that change a product rule; they stay off until JC confirms them.

## Workflow

- Solo dev: no PR flow, committing straight to `main` is fine.
- Conventional commits (`feat:` / `fix:` / `chore:` / `docs:` ...). Sign off with `-s` (DCO).
- The repo is [github.com/cocuylabs/nonno-launcher](https://github.com/cocuylabs/nonno-launcher) (public, `cocuylabs` org). Do not push until JC asks for that push.
- Ship fast; tests only for tricky logic (call-risk scoring, pairing/QR, approval flow, PIN).
- Strict Kotlin (no `!!`), no hardcoded strings (English source in `values/`, plus `values-es/` and `values-pt-rBR/`).

## Product rules (do not break)

1. **Never reject a call by default.** Missing a medicine delivery or a doctor is worse than spam. Nonno warns; the helper may silence orange and red calls (opt-in, silence only), or silence or reject a number they add by hand (plan 001). Emergency numbers and the paired helper always ring.
2. Avoid `AccessibilityService` and SMS/call-log permissions (Google Play restrictions). Use `CallScreeningService`, the HOME role, the phone role when the helper turns it on (plan 003), and Android's own APIs. The call log (recents) waits for a later version of the phone app.
3. Hidden/unknown numbers never reach `CallScreeningService`; do not claim to cover them.
4. Nothing leaves the phone without consent. No analytics by default.
5. UI for seniors: one action per screen, min 20 sp body text, min 56 dp buttons, contrast WCAG AA or better, plain text labels, no hidden gestures.
6. The name "Nonno" and the logo are trademarks (`TRADEMARK.md`).

## Design

Atkinson Hyperlegible Next. Tonal profundo (plan 019): cream `#FFFCF5` background, navy `#14213D` text, secondary `#43506B`; the main color is one of six the helper picks (`NonnoPalette`, Petróleo `#0B4F6C` by default; `PaletteContrastTest` keeps every text at 7:1); action `#09623A`, danger `#A61B1B`, warning `#FFD166`, dark background `#0F1B2E`. Logo: a shield with a cut-out «n» as the third letter. Final SVGs in `design/brand/`; old raster sketches in `design/`.

`design/system/` is a JSX/HTML design kit (components, guidelines, icons) used as the visual reference. It is not compiled into the app; its `SKILL.md` covers prototyping with it. After a change to `components/` or `ui_kits/`, `scripts/build-design-bundle.mjs` rebuilds `_ds_bundle.js` (needs a local esbuild, see the script).

## Where things are

- `app/src/main/java/xyz/cocuylabs/nonno/` code: `home/` (basic and classic home layouts, tiles, the family photos and their carousel), `help/` (PIN gate + help), `family/` (pairing, Options, SOS, messages, silenced numbers), `callscreening/` (`NonnoCallScreeningService` + pure `CallRiskScorer`), `apps/` (launching real apps, quarantine, careful-app notice, storage), `delivery/` (delivery window), `navigation/`, `ui/` (screen shell, components, `theme/`), `clock/`.
- `app/src/main/res/` strings in `values/` (English source), `values-es/`, `values-pt-rBR/`; font in `font/`.
- `app/src/test/` unit tests, one package per feature.
- `.github/workflows/ci.yml` CI, `.github/dependabot.yml`.
- `docs/` — start with `STATUS.md`, `SCOPE.md` and `CRITICAL.md`; index in `docs/README.md`. `plans/` one file per roadmap delivery, indexed in `plans/README.md`. `design/` logo sketches. `store-listing/` Google Play texts per locale (`en-US`, `es-419`, `pt-BR`).
- `third_party/` licenses of bundled assets (Atkinson Hyperlegible Next, OFL).

## Current behavior (keep consistent)

- The PIN is chosen on the phone and stored as a salted hash (`HashedPinStore`). There is no default PIN.
- The family tile opens a paired helper, or explains that pairing is in Help. Call warnings are notifications. The service rings unless the helper silenced or rejected that number by hand, or opted in to silencing orange and red; a rejected call stays in the system call log, and any error rings.
- «Today» (plan 025, `home/TodayPage.kt`) is the classic home's first page, one swipe to the right with a sun in place of its dot, or a button on the basic home: News, today's medicine, the family photos and the card of the week, fit by priority (`ui/FitByPriority`, also the call screen's). News opens Brave, or else the phone's browser, after the browser warning. The classic home's «Clean look» (`LocalCleanLook`) draws marks at 52 and names at 18, without the tray.
- On a phone in the US, a call from a number reported to the FTC (3 reports or more from 2 states or more in the last month, `res/raw/ftc_numbers.txt`, rebuilt by `scripts/ftc-numbers.py`) is warned about as «Other people reported this number». It only warns: «Silence risky calls» decides without the list (`CallRiskScorer.quietLevel`). Elsewhere its switch does not show.
- A new app stays off the home screen until the helper allows it in Options. «Install an app» (plan 026, top of Settings → Apps) opens Play straight away; for half an hour after it (`InstallSession`) an app that arrives opens its card when the helper comes back, still asking for the PIN, with «Use it for News» for a browser or a news app. After «Allow», a confirmation, never the next app's card in the same place. «Recommended apps» (plan 027, `RecommendedApps`, sources in `docs/APPS-RECOMENDADAS.md`) says why for each app, whose it is and that Nonno is not affiliated, and opens its official Play listing; never «safe». A remote-control app or a copy of WhatsApp (by its name, `WhatsAppCopies`) gets a danger note, chosen in one place (`AppWarning`). Nonno cannot block the install or close other apps. The helper can reorder and hide any home button, including Phone and Help. If Help is hidden, a button stays so settings are reachable. Messages, Camera, and Photos start on the home screen. Nonno's optional buttons (`HomeTiles.OPTIONAL`: Delivery, Phone space, Favorites, Is this a scam?, Flashlight, Magnifier, Today, News) start hidden on a new install; a phone that updates keeps Delivery and Phone space where they were (`HomeTiles.keepAfterUpdate`). «I need help» starts on the home screen. Each of these, and every other tool for a specific pain, is turned on in Settings → Tools (plan 022), with «Show on the home screen» for the ones with a button.
- The delivery window is a minor tool (JC, 2026-12-28), off and hidden from the factory: 1, 2, or 4 hours, or the rest of today until local midnight. Calls still ring, and only while it is open does the call warning mention a delivery person. Open, its button stays in place and says until when; it is not a notice of the Dynamic Header. A signed `nonno://delivery` link can start it. Ending it early asks for the PIN.
- Favorites (plan 002): up to 8 people the helper picks; they call with Phone hidden and always ring. «Is this a scam?» (plan 006) is always in Help without the PIN. The card of the week is the lowest-priority notice of the Dynamic Header. Android's Share → «Check with Nonno» (`SharedMessageActivity`, plan 007) scores only the shared text, in memory. Read aloud (`ui/NonnoVoice.kt`, plan 009) is off by default; «Listen» sits under the result on the person's screens.
- Nonno as the phone app (plan 003) is off from the factory; the helper turns it on in Settings → Calls and Android asks. Telecom still rings; Nonno draws the call screen with Answer and Hang up, no swipe. The dial screen follows `DialPolicy`: with Phone hidden only the helper, favorites and emergency numbers. Emergency calls go to Android's own emergency screen. If Nonno dies mid-call, Telecom falls back to the system call screen. `LastScreened` keeps the filter's risk in memory for the call screen.
- Ignore repeated taps (plan 012, off by default) lives in the shared `ui/` pieces through `guarded()`; new clickable pieces in `ui/` wrap their clicks with it.
- Medicine reminders (plan 010) are set by the helper and stay on the phone; its notice lasts an hour. `MedicineAlarmReceiver` (also on boot and time change) uses two inexact alarms, no exact-alarm permission.
- Brand: the third letter of «Nonno» is a solid shield with a cut-out «n»; the shield alone is the launcher icon (navy field, cream shield, monochrome layer) and the notification icon (`ic_stat_nonno`). Final assets and usage rules live in `design/brand/` (copy them as is, never redraw). The wordmark (`nonno_wordmark`, tinted with `onBackground`) sits at the foot of Help and is never used as an icon.
