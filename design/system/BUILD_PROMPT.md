# Prompt for a build agent

You are implementing the redesigned UX of **Nonno Launcher**, an open-source Android home screen (Kotlin + Jetpack Compose) for an older person. A trusted family member configures it on the same phone behind a PIN. There is no server.

## Sources, read in this order
1. `readme.md` (this design system): product context, red rules, content and visual foundations, iconography, component index.
2. `../nonno-ux-brief.pdf`: the current structure. It defines the C- (pieces), S- (screens) and SH- (shells) ids and the red behaviour rules.
3. `ui_kits/nonno-app/notes.js`: for every S-, which piece stays, changes, merges or is new, its states, and the ideas flagged as touching a red rule.
4. `ui_kits/nonno-app/*.jsx` and `components/**`: reference compositions and props (`*.d.ts`, `*.prompt.md`). Treat them as the visual spec, not production code.
5. `tokens/*.css`: the exact values.
6. The repo `nonno-launcher/`: `ui/theme/*`, `ui/NonnoComponents.kt`, `ui/NonnoScreen.kt`, `home/*`, `res/values*/strings.xml`.

## What to build
- Keep `ui/theme` matching `tokens/` exactly. Colors: Tonal profundo, six main colors (`NonnoPalette`, Petróleo by default) plus the fixed cream, navy, action `#09623A`, danger and warning, in light and dark. Type roles: clock 84 semibold tabular (fits the width), weekday 26/30 semibold in the main color, date 22/28, title 32/38 bold, label 26/30 semibold, button 24/28 bold, body 22/30, help 20/28, icon name 20/24 medium, code 48/56 bold tabular; titles and rows grow less than body text with the font scale. Spacing 4·8·12·16·24·32·48. Radii: tile 28, card 24, quiet row 20, field 12, icon 16, label 8. Stroke 2 (selected 4). Touch 56, key 72, icon 64, quiet row 72, tile min 132, medallion 48.
- Rebuild or extend the composables for every C- piece, using the component APIs in this system:
  - Tile: three weights, half / wide / row.
  - Note: a bold first-sentence title and a large size; the «!» circle on warn.
  - Chip: states as words.
  - SwitchRow: shows its state word.
  - Section: «! Mira esto» plus a danger outline.
  - PinMask: 56 boxes.
  - Code: a dashed «paper» frame, 2×4 or 2×3.
  - Dock: a visible tray at rest, dashed while dragging.
  - BackButton: with a chevron.
  - Sheet: one piece for the page menu and the dialog.
- Recompose every S- exactly as described in `notes.js` and shown in the UI kit:
  - Start with S-HOME-BASIC, S-HOME-CLASSIC and S-EDU.
  - Then S-PIN, S-HELP, S-OPTIONS, S-TILES, S-ALLOWED, S-NEWAPP, S-STORAGE, S-FAMILY, S-SOS, S-SEND, S-PAIR, S-SILENCE, S-DELIVERY, S-NOTIF-CALL, S-NOTIF-APP and S-OVERLAY.
- Icons:
  - Nonno's own marks come from `res/drawable`.
  - System apps use their real icon from PackageManager. The Material Icons stand-ins are only for mocks.
  - When there is no icon, fall back to the first letter.

## Red rules: never break them
- Nonno warns; it never rejects a call. Silencing is opt-in and starts off. A saved contact or an emergency number is never silenced. Without contacts permission, nobody is silenced.
- Hidden numbers never reach the filter. Never claim Nonno covers them.
- If Teléfono is not on the home, nobody can dial from Nonno, and the UI says so. Do not add a substitute dialer.
- If Ayuda is hidden, C-HELPDOOR stays on the home. The home has no Volver, and system Back does not leave Nonno.
- There is no default PIN, and 0000 opens nothing. The PIN screen never wipes data. Recovery is an 8-digit code shown once.
- Nothing leaves the phone until the person taps Enviar in WhatsApp or Messages. No SMS permission.
- The notice for Play, Facebook, browser, Files and Settings never blocks and never asks for the PIN. It shows every time.
- No gestures in Basic mode. The Classic drag stays: a long press lifts the icon and does not open the app.
- Every screen has a visible exit, and the main action stays pinned in SH-FORM.
- Text ≥ 20 sp, targets ≥ 56 dp, contrast AA, and color is never the only signal. Everything must work at 200 % font, with TalkBack, in light and dark, and with Nonno's own scale (1 / 1.25 / 1.5 / 1.75).
- App names are never ellipsized or broken mid-word. Button labels stay on one line.
- Do not invent a server, an account, analytics, a memory cleaner, an antivirus, an emergency dialer or a suspicious-numbers list.
- Never write «protege», «bloquea todas las estafas» or «100 %».

## Flagged ideas: build them behind a flag, default off, until confirmed
- S-HOME-BASIC: the grouped «quiet rows» for Entrega / Espacio / Ayuda. They limit free reordering.
- S-DELIVERY: pick a duration, then confirm (one tap more than today).

## Copy
- Spanish es-419 uses **tú**; pt-BR uses *você*. English is the source. Put every string in `strings.xml` in all three languages.
- Keep existing strings unless `notes.js` or the UI kit changes them. Copy new strings verbatim from the UI kit.
- Short declarative sentences that state the consequence. State the limits. No emoji.
- The slogan «Nonno dice que no.» does not change.

## Done means
- Every S- state listed in `notes.js` is reachable and screenshot-tested in light, in dark, and at 200 % font.
- TalkBack labels exist for the mask, the dots, the code blocks and the switches.
- `./gradlew test lint` passes.
- A short changelog maps each S- to its pieces: stays, changes, merges, new.
