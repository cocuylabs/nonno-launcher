import React from 'react';
import { Glyph } from '../core/Glyph.jsx';
const T = (r) => ({ fontFamily: 'var(--nn-font)', fontSize: `var(--nn-${r}-size)`, lineHeight: `var(--nn-${r}-line)`, fontWeight: `var(--nn-${r}-weight)` });
/** C-VALUE. Row that opens a system setting (or a child screen): title, current value, chevron. */
export function ValueRow({ title, value, onClick, status }) {
  return (
    <button type="button" onClick={onClick}
      style={{ width: '100%', minHeight: 'var(--nn-touch)', display: 'flex', alignItems: 'center', gap: 12, padding: '6px 0', background: 'transparent', border: 0, color: 'var(--nn-fg)', textAlign: 'left', cursor: 'pointer' }}>
      <span style={{ flex: 1, minWidth: 0, display: 'flex', flexDirection: 'column', gap: 2 }}>
        <span style={{ ...T('label'), hyphens: 'none' }}>{title}</span>
        {value && <span style={{ ...T('help'), color: 'var(--nn-fg-secondary)' }}>{value}</span>}
      </span>
      {status}
      <Glyph name="chevron-right" size={24} />
    </button>
  );
}
