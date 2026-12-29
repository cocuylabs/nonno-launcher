import React from 'react';
import { Glyph } from '../core/Glyph.jsx';
import { Note } from '../feedback/Note.jsx';
const T = (r) => ({ fontFamily: 'var(--nn-font)', fontSize: `var(--nn-${r}-size)`, lineHeight: `var(--nn-${r}-line)`, fontWeight: `var(--nn-${r}-weight)` });
/** C-SECTION in Tonal profundo. A settings card (cream, radius 24) on the cream-container page: title, one-line summary, chevron in the main color, «! Mira esto» when something is pending. Open, its rows live inside the same card. */
export function Section({ title, summary, needsLook = false, open = false, onToggle, children }) {
  return (
    <div style={{ flex: 'none', borderRadius: 'var(--nn-radius-card)', background: 'var(--nn-card)', border: '2px solid ' + (needsLook ? 'var(--nn-text-danger)' : 'transparent'), overflow: 'hidden' }}>
      <button type="button" aria-expanded={open} onClick={onToggle}
        style={{ width: '100%', minHeight: 'var(--nn-quiet-row)', display: 'flex', alignItems: 'center', gap: 12, padding: '12px 16px', border: 0, background: 'transparent', color: 'var(--nn-fg)', textAlign: 'left', cursor: 'pointer' }}>
        <span style={{ flex: 1, minWidth: 0, display: 'flex', flexDirection: 'column', gap: 2 }}>
          <span style={{ ...T('label'), hyphens: 'none' }}>{title}</span>
          {summary && <span style={{ ...T('help'), color: 'var(--nn-fg-secondary)' }}>{summary}</span>}
          {needsLook && <span style={{ ...T('help'), color: 'var(--nn-text-danger)', fontWeight: 700 }}>! Mira esto</span>}
        </span>
        <span style={{ color: 'var(--nn-accent)', display: 'inline-flex' }}><Glyph name={open ? 'chevron-up' : 'chevron-down'} size={24} /></span>
      </button>
      {open && (
        <div style={{ padding: '4px 16px 16px', display: 'flex', flexDirection: 'column', gap: 12, borderTop: '2px solid var(--nn-page)' }}><Note.InCard.Provider value>{children}</Note.InCard.Provider></div>
      )}
    </div>
  );
}
