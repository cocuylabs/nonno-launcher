import React from 'react';
import { Glyph } from '../core/Glyph.jsx';
const T = (r) => ({ fontFamily: 'var(--nn-font)', fontSize: `var(--nn-${r}-size)`, lineHeight: `var(--nn-${r}-line)`, fontWeight: `var(--nn-${r}-weight)` });
/** C-HELPDOOR. Shown at the end of the home only when the Ayuda tile is hidden. It is the way to settings. */
export function HelpDoor({ onClick, label = 'Ayuda' }) {
  return (
    <button type="button" onClick={onClick}
      style={{ width: '100%', minHeight: 'var(--nn-touch)', borderRadius: 'var(--nn-radius-card)', border: '2px solid var(--nn-outline)', background: 'var(--nn-bg)', color: 'var(--nn-fg)', display: 'flex', alignItems: 'center', justifyContent: 'center', gap: 10, cursor: 'pointer', padding: '8px 16px' }}>
      <Glyph name="help" size={28} />
      <span style={{ ...T('button'), whiteSpace: 'nowrap' }}>{label}</span>
    </button>
  );
}
