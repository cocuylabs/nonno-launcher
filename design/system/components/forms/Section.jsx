import React from 'react';
import { Glyph } from '../core/Glyph.jsx';
const T = (r) => ({ fontFamily: 'var(--nn-font)', fontSize: `var(--nn-${r}-size)`, lineHeight: `var(--nn-${r}-line)`, fontWeight: `var(--nn-${r}-weight)` });
/** C-SECTION. Collapsible Options group: chevron, title, one-line summary, «Mira esto» when something is pending. */
export function Section({ title, summary, needsLook = false, open = false, onToggle, children }) {
  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: 8 }}>
      <button type="button" aria-expanded={open} onClick={onToggle}
        style={{ width: '100%', minHeight: 'var(--nn-touch)', display: 'flex', alignItems: 'center', gap: 12, padding: '8px 16px', borderRadius: 'var(--nn-radius-card)', border: '2px solid ' + (needsLook ? 'var(--nn-text-danger)' : 'transparent'), background: open ? 'var(--nn-container)' : 'transparent', color: 'var(--nn-fg)', textAlign: 'left', cursor: 'pointer' }}>
        <Glyph name={open ? 'chevron-down' : 'chevron-right'} size={24} />
        <span style={{ flex: 1, minWidth: 0, display: 'flex', flexDirection: 'column', gap: 2 }}>
          <span style={{ ...T('label'), hyphens: 'none' }}>{title}</span>
          {summary && <span style={{ ...T('help'), color: 'var(--nn-fg-secondary)' }}>{summary}</span>}
          {needsLook && <span style={{ ...T('help'), color: 'var(--nn-text-danger)', fontWeight: 700 }}>! Mira esto</span>}
        </span>
      </button>
      {open && (
        <div style={{ borderRadius: 'var(--nn-radius-card)', background: 'linear-gradient(var(--nn-group-top), var(--nn-group-bottom))', padding: 16, display: 'flex', flexDirection: 'column', gap: 12 }}>{children}</div>
      )}
    </div>
  );
}
