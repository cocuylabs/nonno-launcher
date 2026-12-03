# Nonno Launcher

> Nonno says no.

An open-source Android launcher for older adults. The family helper decides which apps show on the home screen. Nonno warns about risky calls and about ads that say the phone will fill up in minutes. It does not reject calls, and it cannot stop an install.

- **Native language:** English, with Spanish (es) and Portuguese (pt-BR) translations.
- **Status:** home screen, hashed PIN, call warnings, in-person pairing, app quarantine, and a delivery window. No backend in the MVP: everything runs on the phone.
- **License:** GPL-3.0-or-later. The name and logo are trademarks, see [TRADEMARK.md](TRADEMARK.md).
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
