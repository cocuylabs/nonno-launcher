import React from 'react';
import { Glyph } from '../core/Glyph.jsx';
/**
 * C-DOTS. Filled 8 dots, the active one a 24 pill, drawn close together like an ordinary launcher's (JC, 2026-12-29:
 * outlined ones looked rough, and 56 apart looked scattered). What is touched is not the dot: the whole row splits into
 * one equal part per page, each far wider than 56, so a tap left of center goes to the page on the left. A page with a
 * mark of its own (plan 025: «Hoy», first on the left) shows that mark in place of its dot.
 */
export function PageDots({ count = 1, active = 0, onSelect, marks = {} }) {
  if (count < 2) return null;
  const pages = Array.from({ length: count });
  return (
    <div style={{ position: 'relative', height: 'var(--nn-touch)' }}>
      <div style={{ position: 'absolute', inset: 0, display: 'grid', gridTemplateColumns: `repeat(${count}, 1fr)` }}>
        {pages.map((_, i) => (
          <button key={i} type="button" aria-label={marks[i] ? marks[i].label : `Pantalla ${i + 1} de ${count}`} aria-current={i === active ? 'page' : undefined} onClick={() => onSelect && onSelect(i)}
            style={{ background: 'transparent', border: 0, cursor: 'pointer', minWidth: 'var(--nn-touch)' }} />
        ))}
      </div>
      <div aria-hidden="true" style={{ position: 'absolute', inset: 0, display: 'flex', alignItems: 'center', justifyContent: 'center', gap: 12, pointerEvents: 'none' }}>
        {pages.map((_, i) => (marks[i]
          ? <span key={i} style={{ display: 'inline-flex', color: i === active ? 'var(--nn-fg)' : 'var(--nn-fg-secondary)' }}><Glyph name={marks[i].glyph} size={16} /></span>
          : <span key={i} style={{ width: i === active ? 24 : 8, height: 8, borderRadius: 4, background: i === active ? 'var(--nn-fg)' : 'var(--nn-fg-secondary)', transition: 'width var(--nn-dur) var(--nn-ease), background var(--nn-dur) var(--nn-ease)' }} />))}
      </div>
    </div>
  );
}
