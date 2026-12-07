C-ROW: list row with name, detail, status chips and either a trailing control or a wrap of ≥56 text buttons.
```jsx
<ListRow title="Cámara" detail="Pantalla 1" actions={[{label:'Subir'},{label:'Bajar'},{label:'Ocultar'}]} />
<ListRow mark={<AppMark letter="W" />} title="WhatsApp" detail="Vino de Google Play" status={<Chip state="on">En el inicio</Chip>} />
```
