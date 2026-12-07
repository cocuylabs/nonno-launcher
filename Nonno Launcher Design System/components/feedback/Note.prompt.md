C-NOTE-INFO / C-NOTE-WARN: a tinted block with an explanation, an optional «Por ejemplo, …» and a limit; warn adds the «!» circle.
```jsx
<Note tone="warn" size="large" title="Si un anuncio dice que el teléfono se va a llenar, es una estafa.">No instales nada. Pregúntale a tu familiar.</Note>
<Note example="si ocultas Cámara, sale del inicio." limit="No se desinstala." />
```
Use `info` for help to read once, `warn` for a limit that matters now. Not an error style.
