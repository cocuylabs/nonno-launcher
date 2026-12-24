C-FEATURE: a settings row for one catalog feature — the switch or choices, the note, and «Así se ve», a framed live sample made from the feature's real components (never an image). A switch adds «Encendido» / «Apagado» under the sample to compare.
```jsx
<FeatureToggle title="Silenciar llamadas con señales de riesgo" note="Apagado por defecto. No se rechaza ninguna llamada." checked={on} onChange={setOn}
  preview={(shown) => <Note tone="warn" title="Esta llamada tiene señales de estafa">{shown ? 'Suena sin sonido.' : 'Nunca des claves ni códigos.'}</Note>} />
<FeatureToggle kind="choice" title="Color" options={colors} value={pal} onChange={setPal} columns={2} preview={(p) => <div data-palette={p}><Tile label="Familia" glyph="family" /></div>} />
```
