C-NOTE-INFO / C-NOTE-WARN and the home band: a tinted block with an explanation, an optional «Por ejemplo, …» and a limit; warn and the band add the amber «!» circle and a neutral border.
```jsx
<Note tone="warn" size="large" title="Si un anuncio dice que el teléfono se va a llenar, es una estafa.">No instales nada. Pregúntale a tu familiar.</Note>
<Note example="si ocultas Cámara, sale del inicio." limit="No se desinstala." />
<Note band title="Tu teléfono está en silencio." action="Activar el sonido" onAction={unmute} />
```
Use `info` for help to read once, `warn` for a limit that matters now, `band` for the one thing on the home the person must know now (never two at once). Not an error style.
