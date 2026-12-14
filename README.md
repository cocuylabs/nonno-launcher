<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="design/brand/svg/nonno-wordmark-cream.svg">
    <img src="design/brand/svg/nonno-wordmark-navy.svg" alt="Nonno" width="320">
  </picture>
</p>

# Nonno Launcher

> Nonno says no.

An open-source Android launcher for older adults. The family helper decides which apps show on the home screen. Nonno warns about risky calls and about ads that say the phone will fill up in minutes. It does not reject calls, and it cannot stop an install.

- **Native language:** English, with Spanish (es) and Portuguese (pt-BR) translations.
- **Status:** early development. `0.2.0` is on [Google Play](https://play.google.com/store/apps/details?id=xyz.cocuylabs.nonno) since 2026-12-14; `0.3.0` is in Google's review. Home is a two-column basic layout the helper can reorder, plus a classic list mode and an optional private background photo. Help without the PIN, "I need help" calls the paired helper in one tap, Settings as short pages, hashed PIN, call warnings (never rejected), in-person pairing, app quarantine with a plain warning for remote-control apps, a list of apps that can read the screen or notifications, a protection checklist for the helper, a delivery window, and the Play listing in en/es/pt-BR. Public repo: [github.com/cocuylabs/nonno-launcher](https://github.com/cocuylabs/nonno-launcher). No backend in the MVP: everything runs on the phone.
- **License:** GPL-3.0-or-later. The name and logo are trademarks, see [TRADEMARK.md](TRADEMARK.md). Use of the app: [TERMS.md](TERMS.md) and [PRIVACY.md](PRIVACY.md).
- **Distribution:** source is free here; the official paid build is on Google Play (a `foss` build is available to compile).

## Principles
1. Never reject a call by default. Missing a pharmacy or doctor call is worse than letting spam ring.
2. One action per screen, large text, high contrast.
3. No data leaves the phone without the person's consent.

## Build
Requires JDK 17+ and the Android SDK (or just open the folder in Android Studio).
```
./gradlew assembleFossDebug   # debug APK without store dependencies
./gradlew test lint           # unit tests and lint
```
Then enable Nonno as the home app from Android settings (or from its Help screen).

See `docs/` for the plan and `CLAUDE.md` for how to work in this repo.
