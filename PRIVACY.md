# Privacy policy — Nonno Launcher

_Draft written by the product manager on 2026-12-04. Not legal advice. JC reviews and approves before it is published or linked from Google Play._

**Short version:** Nonno Launcher does not collect, send, or sell your data. The app has no Internet permission and no servers. Everything it knows stays on this phone.

## What Nonno stores on the phone

- **Settings the family helper chooses:** home mode, allowed apps, tile order, text size, theme, delivery-window options, and similar.
- **The PIN, as a hash.** The PIN is never stored in plain text. A recovery code is shown once and only its hash is kept.
- **A paired family member's name and phone number**, and a random secret created when you pair in person. Nothing is sent to anyone when you pair.
- **A list of silenced numbers** the helper chose, and a local log of the last calls Nonno silenced (number, date, level; at most 100). You can remove entries.
- **A reduced copy of the home photo** you pick, in Nonno's private folder. Turning the photo off deletes it.
- **Which apps were already installed**, so a new app can wait for the helper's approval.

None of this is included in Android backups (`allowBackup` is off), and none of it leaves the phone.

## What Nonno reads, and why

- **Incoming call numbers** (call-screening role): to show a warning and, only if the helper turned it on, to silence a suspicious call. The score is calculated on the phone. A call is never rejected by default. Hidden numbers are not seen by any screening app.
- **Contacts** (optional permission): only to avoid silencing a saved contact. Names are not copied or sent anywhere.
- **Approximate location** (optional permission): only after you tap "I need help", to add a map link to a message. You press Send yourself.
- **Notifications** (optional permission): to show the call warning and delivery-window reminders.
- **The list of launchable apps:** to build the home screen and the allowed-apps list.
- **The phone's country** (from the SIM card, or from the mobile network if there is no SIM; no permission needed): to tell a local call from an international one, to recognize local emergency numbers, and to read a phone number typed without a country code. Only the two-letter country code is kept, on the phone.

Nonno does **not** read your messages, WhatsApp, Facebook, SMS, or your call history, and does not use accessibility services.

## Messages you send

When Nonno helps write a message to your family (help request, "I don't know this number", a delivery-window link), it opens your own messaging app with the text filled in. You press Send. Nonno cannot send it for you. WhatsApp or your SMS app then handle that message under their own privacy terms.

## Sharing and sale

Nonno shares nothing with the developers or anyone else, because it has no way to send data off the phone. There is no analytics, advertising, or crash-reporting service.

## Children

Nonno is made for older adults and their families and is not directed at children.

## Your control

Uninstalling Nonno or clearing its storage in Android settings deletes everything it saved. Inside the app, the helper can remove silenced numbers, the photo, and the pairing.

## Changes

If a future version needs to send data (for example, an optional backup), this policy will change first and the app will ask for consent. The history is in this repository.

## Contact

Cocuy Labs — `[contact email: JC to confirm]`. Open source: https://github.com/cocuylabs/nonno-launcher
