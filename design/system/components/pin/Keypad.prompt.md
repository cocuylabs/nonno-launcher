C-KEYPAD: the PIN keypad — 72 high keys, rows 1-2-3 / 4-5-6 / 7-8-9 / Borrar + 0.
```jsx
<Keypad onDigit={(d) => setPin(p => p + d)} onDelete={() => setPin(p => p.slice(0, -1))} />
```
