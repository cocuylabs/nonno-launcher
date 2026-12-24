import React from 'react';
import { Glyph } from '../core/Glyph.jsx';
const T = (r) => ({ fontFamily: 'var(--nn-font)', fontSize: `var(--nn-${r}-size)`, lineHeight: `var(--nn-${r}-line)`, fontWeight: `var(--nn-${r}-weight)` });
/** C-HELPDOOR. Shown at the end of the home only when the Ayuda tile is hidden. It is the way to settings. Drawn like a quiet row. */
export function HelpDoor({ onClick, label = 'Ayuda' }) {
  return (
    <button type="button" onClick={onClick}
      style={{ width: '100%', minHeight: 'var(--nn-quiet-row)', borderRadius: 'var(--nn-radius-row)', border: '2px solid var(--nn-edge)', background: 'var(--nn-bg)', color: 'var(--nn-fg)', display: 'flex', alignItems: 'center', gap: 16, cursor: 'pointer', padding: '8px 16px', textAlign: 'left' }}>
      <span style={{ color: 'var(--nn-accent)', display: 'inline-flex' }}><Glyph name="help" size={28} /></span>
      <span style={{ ...T('button'), fontWeight: 600, flex: 1, minWidth: 0, hyphens: 'none', wordBreak: 'keep-all' }}>{label}</span>
      <span style={{ color: 'var(--nn-fg-secondary)', display: 'inline-flex' }}><Glyph name="chevron-right" size={24} /></span>
    </button>
  );
}
