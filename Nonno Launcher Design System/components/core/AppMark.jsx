import React from 'react';
import { Glyph } from './Glyph.jsx';

/** Cream plate behind a logo on a home tile (code: LogoPlate 48, Radius.icon 16, logo 32). */
export function AppMark({ glyph, letter, src, size = 48, round = false, tone, outlined = false }) {
  const tones = {
    primary: ['var(--nn-fill-primary)', 'var(--nn-on-primary)'],
    action: ['var(--nn-fill-action)', 'var(--nn-on-action)'],
    danger: ['var(--nn-fill-danger)', 'var(--nn-on-danger)'],
    warning: ['var(--nn-fill-warning)', 'var(--nn-on-warning-fill)'],
    quiet: ['var(--nn-fill-quiet)', 'var(--nn-on-quiet)'],
  };
  const [bg, ink] = tone ? tones[tone] : ['var(--nn-logo-plate)', 'var(--nn-logo-ink)'];
  const inner = Math.round(size * (round ? 36 / 64 : 32 / 48));
  return (
    <span aria-hidden="true" style={{ width: size, height: size, flex: 'none', display: 'inline-flex', alignItems: 'center', justifyContent: 'center', background: bg, color: ink, borderRadius: round ? '50%' : 'var(--nn-radius-icon)', overflow: 'hidden', boxSizing: 'border-box', border: outlined ? '2px solid var(--nn-container)' : 0 }}>
      {src ? <img src={src} alt="" style={{ width: inner, height: inner, objectFit: 'contain' }} />
        : glyph ? <Glyph name={glyph} size={inner} />
        : <span style={{ fontFamily: 'var(--nn-font)', fontWeight: 600, fontSize: Math.round(size * 0.54), lineHeight: 1 }}>{(letter || '?').slice(0, 1).toUpperCase()}</span>}
    </span>
  );
}
