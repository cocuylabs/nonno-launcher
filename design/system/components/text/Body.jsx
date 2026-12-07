import React from 'react';
const T = (r) => ({ fontFamily: 'var(--nn-font)', fontSize: `var(--nn-${r}-size)`, lineHeight: `var(--nn-${r}-line)`, fontWeight: `var(--nn-${r}-weight)` });
/** C-BODY. 22. Says the consequence, not the mechanism. */
export function Body({ children, align = 'start', strong = false }) {
  return <p style={{ ...T('body'), fontWeight: strong ? 700 : 400, margin: 0, color: 'var(--nn-fg)', textAlign: align === 'center' ? 'center' : 'left', textWrap: 'pretty', hyphens: 'none' }}>{children}</p>;
}
