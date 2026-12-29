import React from 'react';
import { AppMark } from '../core/AppMark.jsx';
import { Glyph } from '../core/Glyph.jsx';
import { Badge } from '../feedback/Badge.jsx';
const T = (r) => ({ fontFamily: 'var(--nn-font)', fontSize: `var(--nn-${r}-size)`, lineHeight: `var(--nn-${r}-line)`, fontWeight: `var(--nn-${r}-weight)` });
function usePress() {
  const [p, setP] = React.useState(false);
  return [p, { onPointerDown: () => setP(true), onPointerUp: () => setP(false), onPointerLeave: () => setP(false), onPointerCancel: () => setP(false) }];
}
/**
 * C-TILE in Tonal profundo. Everyday buttons are a real color block (the main color at 34 % on cream), the medallion and the name centered,
 * the name in a dark ink of the same color and a 2 dp border in the full color. Teléfono and Necesito ayuda stay solid. Names never break mid-word.
 */
export function Tile({ label, tone = 'primary', size = 'half', glyph, letter, src, status, badge = 0, badgeLabel, onClick }) {
  const spoken = badge > 0 && badgeLabel ? label + ', ' + badgeLabel : undefined;
  const [pressed, press] = usePress();
  const quiet = tone === 'quiet';
  const look = {
    primary: { bg: 'var(--nn-tone)', fg: 'var(--nn-on-tone)', edge: 'var(--nn-tone-edge)', mark: 'medal' },
    action: { bg: 'var(--nn-fill-action)', fg: 'var(--nn-on-action)', edge: 'var(--nn-fill-action)', mark: 'on-action' },
    danger: { bg: 'var(--nn-fill-danger)', fg: 'var(--nn-on-danger)', edge: 'var(--nn-fill-danger)', mark: 'on-danger' },
    warning: { bg: 'var(--nn-note-warn-bg)', fg: 'var(--nn-note-warn-fg)', edge: 'var(--nn-edge)', mark: 'warning' },
    quiet: { bg: 'var(--nn-bg)', fg: 'var(--nn-fg)', edge: 'var(--nn-edge)', mark: null },
  }[tone];
  const row = size !== 'half';
  const compact = size === 'row' || quiet;
  const pressLayer = pressed ? 'inset 0 0 0 999px rgba(20,33,61,.16)' : 'none';
  if (compact) {
    return (
      <button type="button" onClick={onClick} {...press} aria-label={spoken}
        style={{ gridColumn: '1 / -1', width: '100%', minHeight: 'var(--nn-quiet-row)', borderRadius: 'var(--nn-radius-row)', background: look.bg, color: look.fg, border: '2px solid ' + look.edge, padding: '8px 16px', display: 'flex', alignItems: 'center', gap: 16, cursor: 'pointer', textAlign: 'left', boxShadow: pressLayer, transition: 'box-shadow var(--nn-dur-fast) var(--nn-ease)', WebkitTapHighlightColor: 'transparent' }}>
        {quiet ? <span style={{ color: 'var(--nn-accent)', display: 'inline-flex' }}><Glyph name={glyph || 'help'} size={28} /></span>
          : <AppMark glyph={glyph} letter={letter || label} src={src} size={40} round tone={look.mark} />}
        <span style={{ flex: 1, minWidth: 0, display: 'flex', flexDirection: 'column', gap: 2 }}>
          <span style={{ ...T('button'), fontWeight: 600, hyphens: 'none', overflowWrap: 'normal', wordBreak: 'keep-all' }}>{label}</span>
          {status && <span style={{ ...T('help'), color: 'var(--nn-fg-secondary)' }}>{status}</span>}
        </span>
        <Badge count={badge} />
        <span style={{ color: 'var(--nn-fg-secondary)', display: 'inline-flex' }}><Glyph name="chevron-right" size={24} /></span>
      </button>
    );
  }
  return (
    <button type="button" onClick={onClick} {...press} aria-label={spoken}
      style={{ gridColumn: row ? '1 / -1' : undefined, minHeight: row ? 96 : 'var(--nn-tile-min)', width: '100%', borderRadius: 'var(--nn-radius-tile)', background: look.bg, color: look.fg, border: '2px solid ' + look.edge, padding: 16, display: 'flex', flexDirection: row ? 'row' : 'column', alignItems: 'center', justifyContent: row ? 'flex-start' : 'center', gap: row ? 16 : 12, cursor: 'pointer', textAlign: row ? 'left' : 'center', boxShadow: pressLayer, transition: 'box-shadow var(--nn-dur-fast) var(--nn-ease)', WebkitTapHighlightColor: 'transparent' }}>
      <span style={{ position: 'relative', display: 'inline-flex' }}>
        <AppMark glyph={glyph} letter={letter || label} src={src} size={48} round tone={look.mark} />
        <Badge count={badge} style={{ position: 'absolute', top: -8, right: -14 }} />
      </span>
      <span style={{ display: 'flex', flexDirection: 'column', gap: 2, minWidth: 0 }}>
        <span style={{ ...T('button'), hyphens: 'none', overflowWrap: 'normal', wordBreak: 'keep-all', textWrap: 'balance' }}>{label}</span>
        {status && <span style={{ ...T('help'), fontWeight: 600 }}>{status}</span>}
      </span>
    </button>
  );
}
