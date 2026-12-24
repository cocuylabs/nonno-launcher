C-CHOICE: radio cards two per row; the chosen one gets a 4 dp border in the main color, the soft tone behind and the word «Elegido». A `drawing` can show a sample, as in the Color row.
```jsx
<Choice value={mode} onChange={setMode} options={[{ value: 'basic', label: 'Básico' }, { value: 'classic', label: 'Clásico' }]} />
<Choice value={pal} onChange={setPal} options={[{ value: 'petroleo', label: 'Petróleo', drawing: <span data-palette="petroleo">…</span> }]} />
```
