import React from 'react';
import { Glyph } from '../core/Glyph.jsx';
const T = (r) => ({ fontFamily: 'var(--nn-font)', fontSize: `var(--nn-${r}-size)`, lineHeight: `var(--nn-${r}-line)`, fontWeight: `var(--nn-${r}-weight)` });
function usePress() {
  const [p, setP] = React.useState(false);
  return [p, { onPointerDown: () => setP(true), onPointerUp: () => setP(false), onPointerLeave: () => setP(false), onPointerCancel: () => setP(false) }];
}
/** C-BACK. Outlined, min 56, «Volver» on one line. Always visible; the home has none. */
export function BackButton({ onClick, label = 'Volver' }) {
  const [pressed, press] = usePress();
  return (
    <button type="button" onClick={onClick} {...press}
      style={{ alignSelf: 'flex-start', minHeight: 'var(--nn-touch)', padding: '8px 20px 8px 12px', borderRadius: 'var(--nn-radius-pill)', border: '2px solid var(--nn-outline)', background: pressed ? 'var(--nn-container)' : 'transparent', color: 'var(--nn-fg)', display: 'inline-flex', alignItems: 'center', gap: 6, cursor: 'pointer', WebkitTapHighlightColor: 'transparent' }}>
      <Glyph name="chevron-left" size={24} />
      <span style={{ ...T('button'), whiteSpace: 'nowrap' }}>{label}</span>
    </button>
  );
}
