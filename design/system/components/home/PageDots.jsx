import React from 'react';
import { Glyph } from '../core/Glyph.jsx';
/**
 * C-DOTS. Filled 8 dots, the active one a 24 pill. Each dot is a 56 target and names its screen. A page with a mark of its own
 * (plan 025: «Hoy», first on the left) shows that mark in place of its dot, so the person sees it is there.
 */
export function PageDots({ count = 1, active = 0, onSelect, marks = {} }) {
  if (count < 2) return null;
  return (
    <div style={{ display: 'flex', justifyContent: 'center' }}>
      {Array.from({ length: count }).map((_, i) => (
        <button key={i} type="button" aria-label={marks[i] ? marks[i].label : `Pantalla ${i + 1} de ${count}`} aria-current={i === active ? 'page' : undefined} onClick={() => onSelect && onSelect(i)}
          style={{ width: 'var(--nn-touch)', height: 'var(--nn-touch)', background: 'transparent', border: 0, display: 'inline-flex', alignItems: 'center', justifyContent: 'center', cursor: 'pointer', color: 'var(--nn-fg)' }}>
          {/* Filled and thin, like an ordinary launcher's (JC, 2026-12-29: the outlined ones looked rough). The secondary
              ink still clears 3:1 for a non-text mark; the active one is a pill in the text color. */}
          {marks[i]
            ? <span style={{ display: 'inline-flex', color: i === active ? 'var(--nn-fg)' : 'var(--nn-fg-secondary)' }}><Glyph name={marks[i].glyph} size={16} /></span>
            : <span style={{ width: i === active ? 24 : 8, height: 8, borderRadius: 4, background: i === active ? 'var(--nn-fg)' : 'var(--nn-fg-secondary)', transition: 'width var(--nn-dur) var(--nn-ease), background var(--nn-dur) var(--nn-ease)' }} />}
        </button>
      ))}
    </div>
  );
}
