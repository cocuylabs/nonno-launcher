import React from 'react';
/** C-DOTS. Active dot is wider. Each dot is a 56 target and names its screen. */
export function PageDots({ count = 1, active = 0, onSelect }) {
  if (count < 2) return null;
  return (
    <div style={{ display: 'flex', justifyContent: 'center' }}>
      {Array.from({ length: count }).map((_, i) => (
        <button key={i} type="button" aria-label={`Pantalla ${i + 1} de ${count}`} aria-current={i === active ? 'page' : undefined} onClick={() => onSelect && onSelect(i)}
          style={{ width: 'var(--nn-touch)', height: 'var(--nn-touch)', background: 'transparent', border: 0, display: 'inline-flex', alignItems: 'center', justifyContent: 'center', cursor: 'pointer' }}>
          <span style={{ width: i === active ? 32 : 12, height: 12, borderRadius: 6, background: i === active ? 'var(--nn-fg)' : 'transparent', border: '2px solid var(--nn-fg)', boxSizing: 'border-box', transition: 'width var(--nn-dur) var(--nn-ease)' }} />
        </button>
      ))}
    </div>
  );
}
