import React from 'react';
import { Glyph } from '../core/Glyph.jsx';
const T = (r) => ({ fontFamily: 'var(--nn-font)', fontSize: `var(--nn-${r}-size)`, lineHeight: `var(--nn-${r}-line)`, fontWeight: `var(--nn-${r}-weight)` });
function usePress() {
  const [p, setP] = React.useState(false);
  return [p, { onPointerDown: () => setP(true), onPointerUp: () => setP(false), onPointerLeave: () => setP(false), onPointerCancel: () => setP(false) }];
}
/** C-BUTTON-PRIMARY / -SECONDARY / -DANGER in Tonal profundo. Full width, min 56, radius 24, label 24 bold on one line at normal size; at large text it wraps between words, never inside one. Primary is solid in the main color; secondary is cream with a full-color border and the name in the color's ink. */
export function Button({ variant = 'primary', children, onClick, disabled = false, glyph, sublabel, width = 'full', type = 'button' }) {
  const [pressed, press] = usePress();
  const v = {
    primary: { background: 'var(--nn-fill-primary)', color: 'var(--nn-on-primary)', border: '2px solid transparent' },
    secondary: { background: 'transparent', color: 'var(--nn-on-tone-soft)', border: '2px solid var(--nn-tone-edge)' },
    danger: { background: 'var(--nn-fill-danger)', color: 'var(--nn-on-danger)', border: '2px solid transparent' },
    action: { background: 'var(--nn-fill-action)', color: 'var(--nn-on-action)', border: '2px solid transparent' },
  }[variant];
  return (
    <button type={type} onClick={disabled ? undefined : onClick} disabled={disabled} {...press}
      style={{ ...v, width: width === 'full' ? '100%' : 'auto', minHeight: 'var(--nn-touch)', borderRadius: 'var(--nn-radius-card)', padding: '8px 16px', display: 'flex', flexDirection: 'column', alignItems: 'center', justifyContent: 'center', gap: 2, cursor: disabled ? 'default' : 'pointer', opacity: disabled ? 0.45 : 1, boxShadow: pressed && !disabled ? 'inset 0 0 0 999px rgba(20,33,61,.14)' : 'none', transition: 'box-shadow var(--nn-dur-fast) var(--nn-ease)', WebkitTapHighlightColor: 'transparent' }}>
      <span style={{ ...T('button'), display: 'flex', alignItems: 'center', justifyContent: 'center', gap: 10, textAlign: 'center', textWrap: 'balance', hyphens: 'none', wordBreak: 'keep-all', overflowWrap: 'normal' }}>
        {glyph && <Glyph name={glyph} size={28} />}{children}
      </span>
      {sublabel && <span style={{ ...T('help'), fontWeight: 400, opacity: 0.92, textAlign: 'center' }}>{sublabel}</span>}
    </button>
  );
}
