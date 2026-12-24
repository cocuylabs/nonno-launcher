import React from 'react';
const T = (r) => ({ fontFamily: 'var(--nn-font)', fontSize: `var(--nn-${r}-size)`, lineHeight: `var(--nn-${r}-line)`, fontWeight: `var(--nn-${r}-weight)` });
/** C-CHIP. En orden / Falta / No disponible. The word is the signal; the tint only helps. */
export function Chip({ state = 'on', children }) {
  const s = {
    on: { bg: 'var(--nn-tone-soft)', fg: 'var(--nn-on-tone-soft)', border: '2px solid transparent', label: 'En orden', mark: null },
    missing: { bg: 'var(--nn-note-warn-bg)', fg: 'var(--nn-note-warn-fg)', border: '2px solid var(--nn-edge)', label: 'Falta', mark: '!' },
    unavailable: { bg: 'transparent', fg: 'var(--nn-fg-secondary)', border: '2px dashed var(--nn-outline)', label: 'No disponible', mark: null },
    waiting: { bg: 'var(--nn-note-warn-bg)', fg: 'var(--nn-note-warn-fg)', border: '2px solid var(--nn-edge)', label: 'Esperando', mark: '!' },
    neutral: { bg: 'var(--nn-page)', fg: 'var(--nn-fg)', border: '2px solid transparent', label: '', mark: null },
  }[state];
  return (
    <span style={{ ...T('help'), display: 'inline-flex', alignItems: 'center', gap: 6, padding: '2px 12px', borderRadius: 'var(--nn-radius-pill)', background: s.bg, color: s.fg, border: s.border, fontWeight: 600, maxWidth: '100%', boxSizing: 'border-box', hyphens: 'none' }}>
      {s.mark && <span aria-hidden="true" style={{ fontWeight: 800 }}>{s.mark}</span>}
      {children || s.label}
    </span>
  );
}
