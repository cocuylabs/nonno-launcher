SH-SCREEN / SH-FORM / SH-LIST shell: fixed «Volver» on top, scrolling column (24 margins, 16 gaps), optional footer that pins the main action.
```jsx
<Screen onBack={back} footer={<Button>Abrir Play Store</Button>}>
  <ScreenHeader>Play Store</ScreenHeader>
  <Note tone="warn" size="large" title="…">…</Note>
</Screen>
```
