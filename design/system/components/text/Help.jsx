import React from 'react';
const T = (r) => ({ fontFamily: 'var(--nn-font)', fontSize: `var(--nn-${r}-size)`, lineHeight: `var(--nn-${r}-line)`, fontWeight: `var(--nn-${r}-weight)` });
/** C-HELP. 20, secondary color. A limit, an example, or a state. */
export function Help({ children, tone = 'secondary', align = 'start' }) {
  const color = { secondary: 'var(--nn-fg-secondary)', danger: 'var(--nn-text-danger)', ok: 'var(--nn-text-ok)', default: 'var(--nn-fg)' }[tone];
  return <p style={{ ...T('help'), margin: 0, color, textAlign: align === 'center' ? 'center' : 'left', textWrap: 'pretty', hyphens: 'none' }}>{children}</p>;
}
