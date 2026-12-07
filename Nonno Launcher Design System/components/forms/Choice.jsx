import React from 'react';
const T = (r) => ({ fontFamily: 'var(--nn-font)', fontSize: `var(--nn-${r}-size)`, lineHeight: `var(--nn-${r}-line)`, fontWeight: `var(--nn-${r}-weight)` });
/** C-CHOICE. One option among several, two per row. Selected: thicker border, tinted ground and the word «Elegido». */
export function Choice({ options = [], value, onChange, columns = 2, name }) {
  return (
    <div role="radiogroup" aria-label={name} style={{ display: 'grid', gridTemplateColumns: `repeat(${columns}, minmax(0,1fr))`, gap: 12 }}>
      {options.map((o) => {
        const sel = o.value === value;
        return (
          <button key={o.value} type="button" role="radio" aria-checked={sel} onClick={() => onChange && onChange(o.value)}
            style={{ minHeight: 'var(--nn-touch)', borderRadius: 'var(--nn-radius-card)', border: (sel ? 'var(--nn-stroke-selected)' : 'var(--nn-stroke)') + ' solid ' + (sel ? 'var(--nn-fill-primary)' : 'var(--nn-outline)'), padding: sel ? 10 : 12, background: sel ? 'var(--nn-selected)' : 'transparent', color: 'var(--nn-fg)', display: 'flex', flexDirection: 'column', alignItems: 'center', justifyContent: 'center', gap: 4, cursor: 'pointer', textAlign: 'center' }}>
            {o.drawing}
            <span style={{ ...T('body'), fontWeight: sel ? 700 : 400, hyphens: 'none' }}>{o.label}</span>
            {o.hint && <span style={{ ...T('help'), color: 'var(--nn-fg-secondary)' }}>{o.hint}</span>}
            <span style={{ ...T('help'), fontWeight: 600, color: 'var(--nn-fill-primary)', visibility: sel ? 'visible' : 'hidden' }}>Elegido</span>
          </button>
        );
      })}
    </div>
  );
}
