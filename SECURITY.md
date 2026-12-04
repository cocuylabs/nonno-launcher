# Security policy

_Draft written by the product manager on 2026-12-04. JC confirms the contact before publishing._

Nonno Launcher is used by older adults, so a security bug can have real consequences. Thank you for reporting one responsibly.

## Reporting a vulnerability

Please **do not open a public issue** for a security problem.

- Use GitHub's private vulnerability reporting on this repository (Security tab, "Report a vulnerability"), **if it is enabled**; or
- Write to `[security contact email: JC to confirm]` with steps to reproduce, the Android version and the build (`play` or `foss`).

We aim to reply within 7 days and to fix confirmed issues in the next release. We will credit you if you want.

## What is in scope

- Getting around the PIN or its attempt limit, or reading the PIN, recovery code, or pairing secret.
- Making a call be rejected or lost because of Nonno, or hiding Phone or emergency access without the helper's PIN.
- Forging or replaying a signed link (`nonno://delivery`) or a family approval code.
- Opening apps that need the PIN (Play Store, browser, Files, Settings) without it.
- Anything that sends data off the phone. Nonno has no Internet permission, so this should never happen.

## Out of scope

- Attacks that need the phone unlocked and in hand plus the PIN.
- Limits that are documented: a launcher can hide apps but cannot block installs or close other apps; hidden numbers never reach call screening; Device Owner features are not in the MVP.
- Problems in Android, in other apps, or in a phone maker's dialer.

## Supported versions

Only the latest release receives fixes while the project is pre-1.0.

## Good to know

- The code is GPL-3.0 and public. The official paid build exists only on Google Play; `foss` builds are made by the community.
- Release builds are signed with a key that is not in this repository.
