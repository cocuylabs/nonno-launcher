import React from 'react';
import { Glyph } from '../core/Glyph.jsx';
/**
 * C-DOTS. Active dot is wider. Each dot is a 56 target and names its screen. A page with a mark of its own
 * (plan 025: «Hoy», first on the left) shows that mark in place of its dot, so the person sees it is there.
 */
export function PageDots({ count = 1, active = 0, onSelect, marks = {} }) {
  if (count < 2) return null;
  return (
    <div style={{ display: 'flex', justifyContent: 'center' }}>
      {Array.from({ length: count }).map((_, i) => (
        <button key={i} type="button" aria-label={marks[i] ? marks[i].label : `Pantalla ${i + 1} de ${count}`} aria-current={i === active ? 'page' : undefined} onClick={() => onSelect && onSelect(i)}
          style={{ width: 'var(--nn-touch)', height: 'var(--nn-touch)', background: 'transparent', border: 0, display: 'inline-flex', alignItems: 'center', justifyContent: 'center', cursor: 'pointer', color: 'var(--nn-fg)' }}>
          {marks[i]
            ? <span style={{ width: 32, height: 32, borderRadius: 16, display: 'inline-flex', alignItems: 'center', justifyContent: 'center', background: i === active ? 'var(--nn-fg)' : 'transparent', color: i === active ? 'var(--nn-bg)' : 'var(--nn-fg)', border: '2px solid var(--nn-fg)', boxSizing: 'border-box' }}><Glyph name={marks[i].glyph} size={18} /></span>
            : <span style={{ width: i === active ? 32 : 12, height: 12, borderRadius: 6, background: i === active ? 'var(--nn-fg)' : 'transparent', border: '2px solid var(--nn-fg)', boxSizing: 'border-box', transition: 'width var(--nn-dur) var(--nn-ease)' }} />}
        </button>
      ))}
    </div>
  );
}
