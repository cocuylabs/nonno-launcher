import React from 'react';
import { AppMark } from '../core/AppMark.jsx';
import { Badge } from '../feedback/Badge.jsx';
const T = (r) => ({ fontFamily: 'var(--nn-font)', fontSize: `var(--nn-${r}-size)`, lineHeight: `var(--nn-${r}-line)`, fontWeight: `var(--nn-${r}-weight)` });
/** C-ICON. Classic icon: mark 48–64, name 20 below, up to two lines, no ellipsis, no broken words. A badge (C-BADGE) sits on the mark's top right; the spoken name adds it in words. */
// clean (plan 025): the classic's «Aspecto limpio», a mark of 52 and an 18 name, like an ordinary launcher.
export function HomeIcon({ label, glyph, letter, src, tone = 'primary', size = 64, onPhoto = false, lifted = false, ghost = false, badge = 0, badgeLabel, clean = false, onClick, onPointerDown }) {
  const markSize = clean ? 52 : size;
  return (
    <button type="button" onClick={onClick} onPointerDown={onPointerDown} aria-label={badge > 0 && badgeLabel ? label + ', ' + badgeLabel : undefined}
      style={{ minHeight: 'var(--nn-touch)', width: '100%', padding: '4px 0', background: 'transparent', border: 0, display: 'flex', flexDirection: 'column', alignItems: 'center', gap: 4, cursor: 'pointer', color: 'var(--nn-fg)', opacity: ghost ? 0.25 : 1, transform: lifted ? 'scale(1.08) translateY(-4px)' : 'none', filter: lifted ? 'drop-shadow(0 8px 12px rgba(20,33,61,.28))' : 'none', transition: 'transform var(--nn-dur) var(--nn-ease)', touchAction: 'none', WebkitTapHighlightColor: 'transparent' }}>
      <span style={{ position: 'relative', display: 'inline-flex' }}>
  <AppMark glyph={glyph} letter={letter || label} src={src} size={markSize} round tone={glyph && tone !== 'quiet' && tone !== 'plain' ? tone : undefined} outlined={!glyph || tone === 'quiet' || tone === 'plain'} />
        <Badge count={badge} style={{ position: 'absolute', top: -4, right: -10 }} />
      </span>
      <span style={{ ...T('iconname'), ...(clean ? { fontSize: 'calc(18px*var(--nn-text-scale))', lineHeight: 1.2, fontWeight: 600 } : {}), textAlign: 'center', hyphens: 'none', wordBreak: 'keep-all', overflowWrap: 'normal', ...(onPhoto ? { background: 'var(--nn-bg)', borderRadius: 'var(--nn-radius-label)', padding: '2px 6px' } : {}) }}>{label}</span>
    </button>
  );
}
