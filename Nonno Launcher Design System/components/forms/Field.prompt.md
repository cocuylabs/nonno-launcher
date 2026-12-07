C-FIELD: one-line input, min 56, 22 text (code mode: 48 bold centered digits); errors are written below.
```jsx
<Field label="Buscar por nombre" inputMode="search" value={q} onChange={setQ} />
<Field label="PIN o código del familiar" code value={c} onChange={setC} error={wrong && 'Ese código no es correcto.'} />
```
