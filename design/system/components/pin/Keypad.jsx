import React from 'react';
const T = (r) => ({ fontFamily: 'var(--nn-font)', fontSize: `var(--nn-${r}-size)`, lineHeight: `var(--nn-${r}-line)`, fontWeight: `var(--nn-${r}-weight)` });
/** C-KEYPAD. Keys 72 high. Rows 1-2-3, 4-5-6, 7-8-9, Borrar + 0. */
export function Keypad({ onDigit, onDelete, disabled = false }) {
  const key = (label, onClick, wide, aria) => (
    <button key={label} type="button" aria-label={aria || label} disabled={disabled} onClick={onClick}
      style={{ gridColumn: wide ? 'span 1' : undefined, height: 'var(--nn-key)', borderRadius: 'var(--nn-radius-icon)', border: '2px solid var(--nn-outline)', background: 'var(--nn-bg)', color: 'var(--nn-fg)', cursor: 'pointer', fontFamily: 'var(--nn-font)', fontWeight: 700, fontSize: /\d/.test(label) ? 'var(--nn-key-size)' : 'min(var(--nn-button-size), 26px)', fontVariantNumeric: 'tabular-nums', WebkitTapHighlightColor: 'transparent' }}
      onPointerDown={(e) => (e.currentTarget.style.background = 'var(--nn-container)')} onPointerUp={(e) => (e.currentTarget.style.background = 'var(--nn-bg)')} onPointerLeave={(e) => (e.currentTarget.style.background = 'var(--nn-bg)')}>{label}</button>
  );
  const d = (n) => key(String(n), () => onDigit && onDigit(String(n)));
  return (
    <div style={{ display: 'grid', gridTemplateColumns: 'repeat(3, minmax(0,1fr))', gap: 8 }}>
      {[1, 2, 3, 4, 5, 6, 7, 8, 9].map(d)}
      {key('Borrar', onDelete, false, 'Borrar un dígito')}
      {d(0)}
      <span />
    </div>
  );
}
