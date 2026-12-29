import React from 'react';
import { BackButton } from '../actions/BackButton.jsx';
/** SH-SCREEN / SH-FORM / SH-LIST. Fixed Volver on top, scrolling column (16 gaps, 16 margins: one padding per level, so text inside a card inside the screen keeps its width), optional fixed footer. ground="page" is the settings page: cream container behind cream cards. */
export function Screen({ onBack, backLabel, footer, children, gap = 16, ground = 'bg' }) {
  const g = ground === 'page' ? 'var(--nn-page)' : 'var(--nn-bg)';
  return (
    <div style={{ height: '100%', display: 'flex', flexDirection: 'column', background: g, color: 'var(--nn-fg)', fontFamily: 'var(--nn-font)' }}>
      {onBack && <div style={{ padding: '16px 16px 0', flex: 'none' }}><BackButton onClick={onBack} label={backLabel} /></div>}
      <div style={{ flex: 1, minHeight: 0, overflowY: 'auto', padding: '16px 16px', display: 'flex', flexDirection: 'column', gap }}>{children}</div>
      {footer && <div style={{ flex: 'none', padding: '12px 16px 16px', display: 'flex', flexDirection: 'column', gap: 12, borderTop: '2px solid var(--nn-container)', background: g }}>{footer}</div>}
    </div>
  );
}
