import React from 'react';
/** C-CLOCK in Tonal profundo. Thin big time (84/88 semibold, tabular), the weekday in the main color, the date in secondary, centered. On a photo it sits on a cream plate. */
export function Clock({ time = '10:42', weekday = 'Jueves', date = '24 de diciembre', onPhoto = false, size = 'large', status }) {
  const big = size === 'large';
  // 30cqi keeps «10:42» inside the screen at Nonno's 1.75 and the system's 200 %: the time shrinks to the width, the day and date wrap.
  const timeSize = `min(${big ? 'var(--nn-clock-size)' : 'calc(56px*var(--nn-text-scale))'}, ${big ? 30 : 22}cqi)`;
  const inner = (
    <div style={{ display: 'flex', flexDirection: 'column', alignItems: 'center', textAlign: 'center', padding: onPhoto ? 0 : '8px 8px 4px' }}>
      <span style={{ fontFamily: 'var(--nn-font)', fontWeight: 'var(--nn-clock-weight)', fontSize: timeSize, lineHeight: 1.05, color: 'var(--nn-fg)', fontVariantNumeric: 'tabular-nums', letterSpacing: 'var(--nn-clock-tracking)', whiteSpace: 'nowrap' }}>{time}</span>
      <span style={{ fontFamily: 'var(--nn-font)', fontWeight: 'var(--nn-weekday-weight)', fontSize: 'var(--nn-weekday-size)', lineHeight: 'var(--nn-weekday-line)', color: 'var(--nn-accent)' }}>{weekday}</span>
      <span style={{ fontFamily: 'var(--nn-font)', fontWeight: 'var(--nn-date-weight)', fontSize: 'var(--nn-date-size)', lineHeight: 'var(--nn-date-line)', color: 'var(--nn-fg-secondary)' }}>{date}</span>
      {status}
    </div>
  );
  return (
    <div style={{ containerType: 'inline-size', width: '100%', display: 'flex', justifyContent: 'center' }}>
      {onPhoto ? <div style={{ background: 'var(--nn-bg)', borderRadius: 'var(--nn-radius-card)', padding: '8px 16px', maxWidth: '100%', boxSizing: 'border-box' }}>{inner}</div> : inner}
    </div>
  );
}
