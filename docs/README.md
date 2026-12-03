# Docs

The living plan is a Page in Grok Bot (name, competitors, features, architecture, Google Play policy, pricing, US context). Export decisions here as they settle.

## Decisions so far
- Name: Nonno Launcher. Package: `xyz.cocuylabs.nonno`. Slogan: "Nonno says no."
- Open source (GPL-3.0-or-later), paid official build on Google Play (target US$2 net per sale; see pricing in the plan).
- MVP without a backend. Family helper pairs in person via QR; alerts through WhatsApp/SMS prefilled messages. Live remote assistance is phase 2.
- Calls: never reject by default; screening only warns or, if the family enables it, silences. Hidden numbers do not reach `CallScreeningService`.
- Logo: shield variant of the second "n" for now.
- Fonts: Atkinson Hyperlegible Next. Palette: cream `#FFFCF5`, navy `#14213D`, primary `#0B4F6C`, action `#0A6B3F`, danger `#A61B1B`, warning `#FFD166`.
