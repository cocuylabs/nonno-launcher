C-BADGE: a count on a home button, never a bare dot. Danger fill, cream number, 30 high, ringed in the background. Pass it through the button's `badge` and `badgeLabel`, not on its own:
```jsx
<HomeIcon label="Teléfono" glyph="phone" tone="action" badge={2} badgeLabel="2 llamadas perdidas" />
<Tile label="Ayuda" tone="quiet" glyph="help" size="row" badge={1} badgeLabel="1 cosa para tu familiar" />
```
Only what Nonno knows by itself: missed calls on Teléfono (as the phone app), things waiting for the helper on Ayuda. Hidden at zero.
