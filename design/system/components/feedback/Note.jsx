import React from 'react';
const T = (r) => ({ fontFamily: 'var(--nn-font)', fontSize: `var(--nn-${r}-size)`, lineHeight: `var(--nn-${r}-line)`, fontWeight: `var(--nn-${r}-weight)` });
/**
 * C-NOTE-INFO (info), C-NOTE-WARN (warn), danger, and the home band (band). Tonal profundo: info sits on the soft tone of the main color;
 * warn and the band on amber tint with a neutral border and the amber «!» mark. The band carries one button in the main color that fixes the problem.
 * One padding per level (JC, 2026-12-29): inside a card (InCard) a note pads 12, not 16, and with a title the «!» sits on the
 * title's line so the text below runs the full width. Before, screen + card + note + the mark's gutter left a third of the width.
 */
const InCard = React.createContext(false);
export function Note({ tone = 'info', title, children, example, limit, size = 'regular', band = false, action, onAction }) {
  const c = {
    info: ['var(--nn-note-info-bg)', 'var(--nn-note-info-fg)', 'transparent'],
    warn: ['var(--nn-note-warn-bg)', 'var(--nn-note-warn-fg)', 'var(--nn-edge)'],
    danger: ['var(--nn-note-danger-bg)', 'var(--nn-note-danger-fg)', 'transparent'],
  }[band ? 'warn' : tone];
  const big = size === 'large' || band;
  const line = { ...T(big ? 'body' : 'help'), margin: 0, color: c[1], textWrap: 'pretty', hyphens: 'none' };
  const mark = band || tone !== 'info';
  const warnLike = band || tone === 'warn';
  const nested = React.useContext(InCard);
  const markEl = mark && (
    <span aria-hidden="true" style={{ width: 'var(--nn-mark)', height: 'var(--nn-mark)', flex: 'none', borderRadius: '50%', background: warnLike ? 'var(--nn-note-warn-mark)' : 'var(--nn-fill-danger)', color: warnLike ? 'var(--nn-navy)' : 'var(--nn-on-danger)', display: 'inline-flex', alignItems: 'center', justifyContent: 'center', fontFamily: 'var(--nn-font)', fontWeight: 800, fontSize: 20, lineHeight: 1 }}>!</span>
  );
  const rest = (
    <>
      {children && <p style={line}>{children}</p>}
      {example && <p style={line}>Por ejemplo, {example}</p>}
      {limit && <p style={{ ...line, fontWeight: 600 }}>{limit}</p>}
    </>
  );
  return (
    <div role={tone === 'info' && !band ? undefined : 'note'} style={{ background: c[0], color: c[1], border: '2px solid ' + c[2], borderRadius: big ? 'var(--nn-radius-card)' : 'var(--nn-radius-field)', padding: nested ? 12 : big ? 16 : 14, display: 'flex', flexDirection: 'column', gap: 12 }}>
      {title ? (
        // With a title, the mark rides on its line and everything below takes the note's full width.
        <div style={{ display: 'flex', flexDirection: 'column', gap: 8, minWidth: 0 }}>
          <div style={{ display: 'flex', gap: 10, alignItems: 'flex-start' }}>
            {markEl}
            <p style={{ ...line, ...(band ? T('button') : {}), fontWeight: 700 }}>{title}</p>
          </div>
          {rest}
        </div>
      ) : (
        <div style={{ display: 'flex', gap: 12, alignItems: 'flex-start' }}>
          {markEl}
          <div style={{ display: 'flex', flexDirection: 'column', gap: 8, minWidth: 0 }}>{rest}</div>
        </div>
      )}
      {action && (
        <button type="button" onClick={onAction}
          style={{ ...T('button'), alignSelf: 'flex-start', minHeight: 'var(--nn-touch)', padding: '8px 20px', borderRadius: 'var(--nn-radius-pill)', border: 0, background: 'var(--nn-fill-primary)', color: 'var(--nn-on-primary)', cursor: 'pointer', maxWidth: '100%', textAlign: 'left', hyphens: 'none', wordBreak: 'keep-all' }}>{action}</button>
      )}
    </div>
  );
}
// Section provides it, so a note knows it sits inside a card (the bundle shares functions only).
Note.InCard = InCard;
