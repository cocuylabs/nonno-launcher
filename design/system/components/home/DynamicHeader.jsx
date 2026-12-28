import React from 'react';
import { Clock } from './Clock.jsx';
const T = (r) => ({ fontFamily: 'var(--nn-font)', fontSize: `var(--nn-${r}-size)`, lineHeight: `var(--nn-${r}-line)`, fontWeight: `var(--nn-${r}-weight)` });
/**
 * C-HEADER, the Dynamic Header: the top of both homes, one fixed height. Without a notice it is C-CLOCK. With one, the notice
 * takes the same place and the time shrinks to a short line, so the grid under it never moves. The clock is laid out
 * hidden in the same cell, together with the tallest notice the home can show (reserve), so the Dynamic Header has one
 * height with or without a notice and the text is never cut.
 * timeAt: 'top' puts «10:42 · Jueves» above the notice; 'side' puts the time at the left of it.
 */
export function DynamicHeader({ time = '10:42', weekday = 'Jueves', date = '24 de diciembre', size = 'large', onPhoto = false, notice, timeAt = 'top', reserve = { title: 'Tu teléfono está en silencio.', action: 'Activar el sonido' } }) {
  const cell = { gridArea: '1 / 1' };
  const clock = <Clock time={time} weekday={weekday} date={date} size={size} onPhoto={onPhoto} />;
  const hidden = { ...cell, visibility: 'hidden' };
  const withNotice = (n) => {
    const card = (
      <div role="note" style={{ flex: 1, minWidth: 0, background: 'var(--nn-note-warn-bg)', color: 'var(--nn-note-warn-fg)', border: '2px solid var(--nn-edge)', borderRadius: 'var(--nn-radius-card)', padding: 12, display: 'flex', flexDirection: 'column', gap: 8, boxSizing: 'border-box' }}>
        <div style={{ display: 'flex', gap: 12, alignItems: 'flex-start' }}>
          <span aria-hidden="true" style={{ width: 'var(--nn-mark)', height: 'var(--nn-mark)', flex: 'none', borderRadius: '50%', background: 'var(--nn-note-warn-mark)', color: 'var(--nn-navy)', display: 'inline-flex', alignItems: 'center', justifyContent: 'center', fontFamily: 'var(--nn-font)', fontWeight: 800, fontSize: 20, lineHeight: 1 }}>!</span>
          <p style={{ ...T('button'), margin: 0, textWrap: 'pretty', hyphens: 'none' }}>{n.title}</p>
        </div>
        {n.action && (
          <button type="button" onClick={n.onAction}
            style={{ ...T('button'), alignSelf: 'stretch', minHeight: 'var(--nn-touch)', padding: '8px 20px', borderRadius: 'var(--nn-radius-pill)', border: 0, background: 'var(--nn-fill-primary)', color: 'var(--nn-on-primary)', cursor: 'pointer', hyphens: 'none', wordBreak: 'keep-all' }}>{n.action}</button>
        )}
      </div>
    );
    const shortTime = (
      <span style={{ ...T('button'), color: 'var(--nn-fg)', fontVariantNumeric: 'tabular-nums', whiteSpace: 'nowrap' }}>
        {time}<span style={{ color: 'var(--nn-accent)', fontWeight: 'var(--nn-weekday-weight)' }}> · {weekday}</span>
      </span>
    );
    const sideTime = (
      <div style={{ flex: 'none', display: 'flex', flexDirection: 'column', alignItems: 'center', justifyContent: 'center', minWidth: 84 }}>
        <span style={{ fontFamily: 'var(--nn-font)', fontWeight: 'var(--nn-clock-weight)', fontSize: 'calc(40px*var(--nn-text-scale))', lineHeight: 1.05, letterSpacing: 'var(--nn-clock-tracking)', color: 'var(--nn-fg)', fontVariantNumeric: 'tabular-nums', whiteSpace: 'nowrap' }}>{time}</span>
        <span style={{ fontFamily: 'var(--nn-font)', fontWeight: 'var(--nn-weekday-weight)', fontSize: 'var(--nn-date-size)', lineHeight: 'var(--nn-date-line)', color: 'var(--nn-accent)' }}>{weekday}</span>
      </div>
    );
    return timeAt === 'side'
      ? <div style={{ display: 'flex', gap: 12, alignItems: 'stretch' }}>{sideTime}{card}</div>
      : <div style={{ display: 'flex', flexDirection: 'column', alignItems: 'center', gap: 4 }}>{shortTime}{card}</div>;
  };
  return (
    <div style={{ display: 'grid', alignItems: 'start' }}>
      <div style={notice ? hidden : cell} aria-hidden={notice ? 'true' : undefined}>{clock}</div>
      <div style={hidden} aria-hidden="true">{withNotice(reserve)}</div>
      {notice && <div style={cell}>{withNotice(notice)}</div>}
    </div>
  );
}
