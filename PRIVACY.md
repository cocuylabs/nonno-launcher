# Privacy policy — Nonno Launcher

Effective date: 14 December 2026 (version 0.3.0). Previous version: 14 December 2026 (0.2.0). Published at https://cocuylabs.xyz/nonno/privacy-policy/ (also in [Spanish](https://cocuylabs.xyz/es/nonno/privacy-policy/) and [Portuguese](https://cocuylabs.xyz/pt/nonno/privacy-policy/)). This file is the source.

**Short version:** Nonno Launcher does not collect, send, sell, or share your data. The app has no Internet permission and no servers. Everything it knows stays on this phone, and Cocuy Labs never receives it.

## Who is responsible

Nonno Launcher is made by Cocuy Labs. Contact: hello@cocuylabs.xyz. Because the app sends nothing to us, Cocuy Labs does not hold any personal data from inside the app.

## What Nonno stores on the phone

All of this is kept in Nonno's private storage on the phone, where other apps cannot read it.

- **Settings the family helper chooses:** home mode, allowed and hidden apps, button order, text size, theme, call-warning and silence options, and delivery-window options.
- **The PIN, as a salted hash.** The PIN is never stored in plain text. A recovery code is shown once and only its hash is kept. Nonno also counts wrong tries, to make guessing slower.
- **The paired family member's phone number**, and a random secret created when you pair in person. Nothing is sent to anyone when you pair.
- **Recent incoming call numbers** with their time (at most 100; numbers older than one hour are dropped when the next call comes in): to notice the same number calling again and again, or many numbers that start the same way.
- **Numbers you marked as "It is a delivery"**, for 24 hours, so their next call is not warned about.
- **The family photos**, up to 10 if the helper picks them: reduced copies stay in Nonno's private storage, and the home screen shows a different one each day. Only if the helper turns it on, Nonno also sets the photo on the home screen as the phone's lock-screen wallpaper (wallpaper permission, no dialog); turning that off or removing the last photo puts back the phone's factory lock screen. The photos never leave the phone.
- **Backup file:** only if the helper saves one. It holds Nonno's settings (home screen, allowed apps, numbers, favorites, reminders, the secret word), encrypted with a code only the helper sees. It never holds the PIN, the recovery code or the pairing, and it is saved only where the helper chooses.
- **Daily check-in and weekly summary:** if the helper turns them on, Nonno prepares «I am fine. (Nonno)» or a summary with counts only (calls from unsaved numbers, calls with signs of a scam, silenced or rejected calls, new apps). It never includes a phone number, and nothing is sent until the person taps Send in WhatsApp or Messages. The weekly counts stay on the phone.
- **Secret word:** the family's secret word, if the helper sets one. It stays on the phone and never goes in notifications, the phone status or messages.
- **Medicine reminders:** the names, times and days the helper sets, and which reminders were marked «I took it» today and yesterday. They stay on the phone and are never sent.
- **Shared messages:** when the person shares a message with Nonno (Share → Check with Nonno), Nonno reads that text on the phone to look for signs of a scam. It is not saved and does not leave the phone unless the person taps Send to my helper.
- **Favorites:** the names and numbers the helper picks for the Favorites screen (at most 8). Picking from contacts reads only the one chosen entry.
- **Silenced, rejected and always-ring numbers** the helper chose, with an optional short note the helper writes for each one (why, or who it is; at most 80 characters), how many calls each one stopped and when the last one came, and a log of the last calls Nonno silenced or rejected (number, date, warning level, what was done; at most 100). You can remove entries.
- **A reduced copy of the home photo** you pick. Turning the photo off deletes it.
- **Which apps are installed and which ones the helper allowed**, so a new app can wait for approval.
- **The phone's two-letter country code**, read from the SIM (see below).
- **Safety notes:** the apps the helper marked as trusted, which special-access notices were already shown, and the ticks on the helper's protection checklist.

None of this is included in Android backups or device-to-device transfers, and none of it leaves the phone.

## What Nonno reads, and why

- **Incoming call numbers** (call-screening role, which you turn on): to show a warning and, only if the helper turned it on, to silence a suspicious call, or to silence or reject a number the helper put on the list by hand. The check runs on the phone. A call is never rejected unless the helper added that number and chose to reject it; emergency numbers and the paired helper always ring. Calls that hide their number are not seen by any screening app.
- **Contacts** (optional permission): only to check whether a number is saved, so a saved contact is never silenced by the risky-call option or warned about, and to tell the helper that a number they are adding is a saved contact. Contacts are not copied or sent anywhere.
- **Approximate location** (optional permission): only after you tap "I need help", or turn on "Include where I am" before sending the phone status, to add a map link to that one message. You press Send yourself. If you say no, the message still works without a map.
- **Phone calls** (optional permission): only so that "I need help" can call your paired helper with one tap. Nonno calls no other number by itself and does not read your call history. If you say no, the phone app opens with the helper's number and you press Call.
- **Notifications** (optional permission): to show call warnings, new-app notices, and delivery-window reminders.
- **The list of installed apps that can be opened:** to build the home screen and notice new apps.
- **Whether the phone has a connection** (network-state permission, no dialog): only to say on the home screen that there is no Wi-Fi and no mobile data. Nonno does not see which network it is or what goes through it, and still has no Internet permission.
- **Calls on Nonno's phone screen** (only if the helper makes Nonno the phone app, and Android asks first): the number and, with the contacts permission, the saved name, to show who is calling. Nonno does not read the call history in this version and keeps nothing of the call; the filter's warning for that call stays in memory for a few minutes, so the call screen can show it. A ringing call can fill the locked screen (full-screen notification permission), with Answer and Hang up; nothing else of the phone opens.
- **The camera** (optional permission): only on the Magnifier screen, to show small print bigger. The image is never saved or sent; a frozen image lives only on that screen and is gone when you leave it.
- **The phone's country** (from the SIM card, or from the mobile network if there is no SIM; no permission needed): to tell a local call from an international one, to recognize local emergency numbers, and to read a phone number typed without a country code.
- **Which apps have special access** (no permission needed): Android's own lists of apps with an accessibility service turned on, with notification access, or set as device administrator. Nonno reads only the app names, to warn you and your helper when an app that did not come with the phone can read the screen or notifications. Nonno does not see what those apps read.

Nonno does **not** read your messages, WhatsApp, Facebook, SMS, or call history, and does not use accessibility services.

## Messages you send

When Nonno helps write a message to your family (help request, "I don't know them", a delivery-window link, a phone-status report), it opens your own messaging app with the text filled in. The phone-status report lists the Nonno and Android versions, whether Nonno is the home app, whether call checks and notifications are on, the free storage, and the names of apps with special access. It has no phone numbers, and a map link only if you turned on "Include where I am". You press Send. Nonno cannot send it for you. WhatsApp or your SMS app then handles that message under its own privacy terms.

## Buying the app

Nonno is bought through Google Play. Google handles the payment under its own privacy policy. Cocuy Labs receives the sales reports that Google Play gives every developer, not anything from inside the app.

## Sharing and sale

Nonno shares nothing with Cocuy Labs or anyone else, because it has no way to send data off the phone. There is no analytics, advertising, or crash-reporting service. We do not sell or share personal information.

## Your rights and choices

Wherever you live, you can see, change, or delete what Nonno saved, directly on the phone. The helper can remove silenced numbers, the photo, and the pairing inside the app. Clearing Nonno's storage in Android settings, or uninstalling it, deletes everything. Because Cocuy Labs holds no data from the app, there is nothing for us to export or delete, but you can write to hello@cocuylabs.xyz with any question.

## Security

Everything stays in Nonno's private storage. The PIN and recovery code are stored only as salted hashes, and Help, Options, and the pairing settings are behind the PIN.

## Children

Nonno is made for older adults and their families and is not directed at children.

## Changes

If a future version needs to send data (for example, an optional backup), this policy will change first and the app will ask for consent before anything is sent. The full history of this policy is public at https://github.com/cocuylabs/nonno-launcher.

## Contact

Cocuy Labs — hello@cocuylabs.xyz. Source code: https://github.com/cocuylabs/nonno-launcher
