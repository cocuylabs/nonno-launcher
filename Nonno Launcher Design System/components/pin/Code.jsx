import React from 'react';
const T = (r) => ({ fontFamily: 'var(--nn-font)', fontSize: `var(--nn-${r}-size)`, lineHeight: `var(--nn-${r}-line)`, fontWeight: `var(--nn-${r}-weight)` });
/** C-CODE. Large code; two lines for the recovery and pairing codes. Read aloud as one block. */
export function Code({ value = '', groupSize = 4, label, framed = true }) {
  const clean = value.replace(/\s+/g, '');
  const groups = clean.match(new RegExp('.{1,' + groupSize + '}', 'g')) || [];
  return (
    <figure aria-label={(label ? label + ': ' : '') + clean.split('').join(' ')} style={{ margin: 0, padding: framed ? '20px 16px' : 0, borderRadius: 'var(--nn-radius-card)', background: framed ? 'var(--nn-raised)' : 'transparent', border: framed ? '2px dashed var(--nn-outline)' : 0, display: 'flex', flexDirection: 'column', alignItems: 'center', gap: 8 }}>
      {label && <figcaption style={{ ...T('help'), color: 'var(--nn-fg-secondary)' }}>{label}</figcaption>}
      {groups.map((g, i) => (
        <span key={i} aria-hidden="true" style={{ fontFamily: 'var(--nn-font)', fontSize: 'var(--nn-code-size)', lineHeight: 'var(--nn-code-line)', fontWeight: 700, letterSpacing: 'var(--nn-code-tracking)', fontVariantNumeric: 'tabular-nums', color: 'var(--nn-fg)', whiteSpace: 'nowrap' }}>{g}</span>
      ))}
    </figure>
  );
}
