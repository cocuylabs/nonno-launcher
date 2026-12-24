import React from 'react';
/** C-CLOCK in Tonal profundo. Thin big time (84/88 semibold, tabular), the weekday in the main color, the date in secondary, centered. On a photo it sits on a cream plate. */
export function Clock({ time = '10:42', weekday = 'Jueves', date = '24 de diciembre', onPhoto = false, size = 'large', status }) {
  const big = size === 'large';
  const inner = (
    <div style={{ display: 'flex', flexDirection: 'column', alignItems: 'center', textAlign: 'center', padding: onPhoto ? 0 : '8px 8px 4px' }}>
      <span style={{ fontFamily: 'var(--nn-font)', fontWeight: 'var(--nn-clock-weight)', fontSize: big ? 'var(--nn-clock-size)' : 'calc(56px*var(--nn-text-scale))', lineHeight: big ? 'var(--nn-clock-line)' : 'calc(64px*var(--nn-text-scale))', color: 'var(--nn-fg)', fontVariantNumeric: 'tabular-nums', letterSpacing: 'var(--nn-clock-tracking)' }}>{time}</span>
      <span style={{ fontFamily: 'var(--nn-font)', fontWeight: 'var(--nn-weekday-weight)', fontSize: 'var(--nn-weekday-size)', lineHeight: 'var(--nn-weekday-line)', color: 'var(--nn-accent)' }}>{weekday}</span>
      <span style={{ fontFamily: 'var(--nn-font)', fontWeight: 'var(--nn-date-weight)', fontSize: 'var(--nn-date-size)', lineHeight: 'var(--nn-date-line)', color: 'var(--nn-fg-secondary)' }}>{date}</span>
      {status}
    </div>
  );
  if (!onPhoto) return inner;
  return <div style={{ alignSelf: 'center', background: 'var(--nn-bg)', borderRadius: 'var(--nn-radius-card)', padding: '8px 16px' }}>{inner}</div>;
}
