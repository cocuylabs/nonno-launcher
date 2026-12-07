import React from 'react';
/** C-CLOCK. Big time; weekday on one line and the date on another. On a photo it sits on a cream pill. */
export function Clock({ time = '10:42', weekday = 'Jueves', date = '4 de diciembre', onPhoto = false, size = 'large', status }) {
  const big = size === 'large';
  const inner = (
    <div style={{ display: 'flex', flexDirection: 'column', alignItems: 'center', textAlign: 'center' }}>
      <span style={{ fontFamily: 'var(--nn-font)', fontWeight: 700, fontSize: big ? 'var(--nn-clock-size)' : 'calc(56px*var(--nn-text-scale))', lineHeight: big ? 'var(--nn-clock-line)' : 'calc(64px*var(--nn-text-scale))', color: 'var(--nn-fg)', fontVariantNumeric: 'tabular-nums', letterSpacing: '-.01em' }}>{time}</span>
      <span style={{ fontFamily: 'var(--nn-font)', fontWeight: 'var(--nn-date-weight)', fontSize: 'var(--nn-date-size)', lineHeight: 'var(--nn-date-line)', color: 'var(--nn-fg-secondary)' }}>{weekday}</span>
      <span style={{ fontFamily: 'var(--nn-font)', fontWeight: 'var(--nn-date-weight)', fontSize: 'var(--nn-date-size)', lineHeight: 'var(--nn-date-line)', color: 'var(--nn-fg-secondary)' }}>{date}</span>
      {status}
    </div>
  );
  if (!onPhoto) return inner;
  return <div style={{ background: 'var(--nn-bg)', borderRadius: 'var(--nn-radius-card)', padding: '8px 12px' }}>{inner}</div>;
}
