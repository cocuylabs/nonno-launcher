import React from 'react';
const T = (r) => ({ fontFamily: 'var(--nn-font)', fontSize: `var(--nn-${r}-size)`, lineHeight: `var(--nn-${r}-line)`, fontWeight: `var(--nn-${r}-weight)` });
/** SH-OVERLAY: C-PAGEMENU (kind="sheet") and C-DIALOG (kind="dialog") as one visual piece. Closes with a visible button. */
export function Sheet({ kind = 'sheet', title, children, actions, closeLabel = 'Cerrar', onClose, closeOnScrim = kind === 'sheet' }) {
  const panel = kind === 'sheet'
    ? { position: 'absolute', left: 0, right: 0, bottom: 0, borderRadius: '24px 24px 0 0', padding: '12px 24px 24px' }
    : { position: 'absolute', left: 24, right: 24, top: '50%', transform: 'translateY(-50%)', borderRadius: 'var(--nn-radius-card)', padding: 24 };
  return (
    <div style={{ position: 'absolute', inset: 0, zIndex: 50 }}>
      <div onClick={closeOnScrim ? onClose : undefined} style={{ position: 'absolute', inset: 0, background: 'var(--nn-scrim)' }} />
      <div role="dialog" aria-modal="true" aria-label={typeof title === 'string' ? title : undefined}
        style={{ ...panel, background: 'var(--nn-raised)', color: 'var(--nn-on-raised)', boxShadow: 'var(--nn-elevation-raised)', display: 'flex', flexDirection: 'column', gap: 16 }}>
        {kind === 'sheet' && <span aria-hidden="true" style={{ alignSelf: 'center', width: 40, height: 4, borderRadius: 2, background: 'var(--nn-outline)', opacity: 0.5 }} />}
        {title && <h2 style={{ ...T('title'), margin: 0 }}>{title}</h2>}
        {children && <div style={{ ...T('body'), display: 'flex', flexDirection: 'column', gap: 12 }}>{children}</div>}
        <div style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
          {actions}
          <button type="button" onClick={onClose} style={{ width: '100%', minHeight: 'var(--nn-touch)', borderRadius: 'var(--nn-radius-card)', border: '2px solid var(--nn-outline)', background: 'transparent', color: 'inherit', cursor: 'pointer', ...T('button') }}>{closeLabel}</button>
        </div>
      </div>
    </div>
  );
}
