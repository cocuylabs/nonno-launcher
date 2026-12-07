import React from 'react';
import { AppMark } from '../core/AppMark.jsx';
const T = (r) => ({ fontFamily: 'var(--nn-font)', fontSize: `var(--nn-${r}-size)`, lineHeight: `var(--nn-${r}-line)`, fontWeight: `var(--nn-${r}-weight)` });
function usePress() {
  const [p, setP] = React.useState(false);
  return [p, { onPointerDown: () => setP(true), onPointerUp: () => setP(false), onPointerLeave: () => setP(false), onPointerCancel: () => setP(false) }];
}
/** C-TILE. Basic home button: logo, name 24 bold. Names never break mid-word. */
export function Tile({ label, tone = 'primary', size = 'half', glyph, letter, src, status, onClick }) {
  const [pressed, press] = usePress();
  const c = {
    primary: ['var(--nn-fill-primary)', 'var(--nn-on-primary)', 'transparent'],
    action: ['var(--nn-fill-action)', 'var(--nn-on-action)', 'transparent'],
    danger: ['var(--nn-fill-danger)', 'var(--nn-on-danger)', 'transparent'],
    warning: ['var(--nn-fill-warning)', 'var(--nn-on-warning-fill)', 'transparent'],
    quiet: ['var(--nn-bg)', 'var(--nn-fg)', 'var(--nn-outline)'],
  }[tone];
  const row = size !== 'half';
  const compact = size === 'row';
  return (
    <button type="button" onClick={onClick} {...press}
      style={{ gridColumn: row ? '1 / -1' : undefined, minHeight: compact ? 72 : 'var(--nn-tile-min)', width: '100%', borderRadius: 'var(--nn-radius-card)', background: c[0], color: c[1], border: '2px solid ' + c[2], padding: compact ? '8px 16px' : row ? '12px 16px' : '12px 8px', display: 'flex', flexDirection: row ? 'row' : 'column', alignItems: 'center', justifyContent: row ? 'flex-start' : 'center', gap: row ? 16 : 8, cursor: 'pointer', textAlign: row ? 'left' : 'center', boxShadow: pressed ? 'inset 0 0 0 999px rgba(20,33,61,.16)' : 'none', transition: 'box-shadow var(--nn-dur-fast) var(--nn-ease)', WebkitTapHighlightColor: 'transparent' }}>
      <AppMark glyph={glyph} letter={letter || label} src={src} size={compact ? 40 : 48} />
      <span style={{ display: 'flex', flexDirection: 'column', gap: 2, minWidth: 0 }}>
        <span style={{ ...T('button'), hyphens: 'none', overflowWrap: 'normal', wordBreak: 'keep-all', textWrap: 'balance' }}>{label}</span>
        {status && <span style={{ ...T('help'), fontWeight: 600 }}>{status}</span>}
      </span>
    </button>
  );
}
