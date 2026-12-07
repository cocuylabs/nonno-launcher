import React from 'react';
const T = (r) => ({ fontFamily: 'var(--nn-font)', fontSize: `var(--nn-${r}-size)`, lineHeight: `var(--nn-${r}-line)`, fontWeight: `var(--nn-${r}-weight)` });
/** C-HEADER. 32 bold. Centered on the PIN, left everywhere else. */
export function ScreenHeader({ children, align = 'start', eyebrow }) {
  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: 4, textAlign: align === 'center' ? 'center' : 'left' }}>
      {eyebrow && <div style={{ ...T('help'), color: 'var(--nn-fg-secondary)' }}>{eyebrow}</div>}
      <h1 style={{ ...T('title'), margin: 0, color: 'var(--nn-fg)', textWrap: 'balance', hyphens: 'none' }}>{children}</h1>
    </div>
  );
}
