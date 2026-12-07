import React from 'react';
const T = (r) => ({ fontFamily: 'var(--nn-font)', fontSize: `var(--nn-${r}-size)`, lineHeight: `var(--nn-${r}-line)`, fontWeight: `var(--nn-${r}-weight)` });
/** C-NOTE-INFO (info), C-NOTE-WARN (warn). warn carries a «!» in a circle besides the amber ground. */
export function Note({ tone = 'info', title, children, example, limit, size = 'regular' }) {
  const c = {
    info: ['var(--nn-note-info-bg)', 'var(--nn-note-info-fg)'],
    warn: ['var(--nn-note-warn-bg)', 'var(--nn-note-warn-fg)'],
    danger: ['var(--nn-note-danger-bg)', 'var(--nn-note-danger-fg)'],
  }[tone];
  const big = size === 'large';
  const line = { ...T(big ? 'body' : 'help'), margin: 0, color: c[1], textWrap: 'pretty', hyphens: 'none' };
  return (
    <div role={tone === 'info' ? undefined : 'note'} style={{ background: c[0], color: c[1], borderRadius: big ? 'var(--nn-radius-card)' : 'var(--nn-radius-field)', padding: big ? 20 : 16, display: 'flex', gap: 12, alignItems: 'flex-start' }}>
      {tone !== 'info' && (
        <span aria-hidden="true" style={{ width: 'var(--nn-mark)', height: 'var(--nn-mark)', flex: 'none', borderRadius: '50%', background: tone === 'warn' ? 'var(--nn-note-warn-mark)' : 'var(--nn-fill-danger)', border: '2px solid ' + (tone === 'warn' ? 'var(--nn-navy)' : 'transparent'), color: tone === 'warn' ? 'var(--nn-navy)' : 'var(--nn-on-danger)', display: 'inline-flex', alignItems: 'center', justifyContent: 'center', fontFamily: 'var(--nn-font)', fontWeight: 800, fontSize: 20, lineHeight: 1 }}>!</span>
      )}
      <div style={{ display: 'flex', flexDirection: 'column', gap: 8, minWidth: 0 }}>
        {title && <p style={{ ...line, fontWeight: 700 }}>{title}</p>}
        {children && <p style={line}>{children}</p>}
        {example && <p style={line}>Por ejemplo, {example}</p>}
        {limit && <p style={{ ...line, fontWeight: 600 }}>{limit}</p>}
      </div>
    </div>
  );
}
