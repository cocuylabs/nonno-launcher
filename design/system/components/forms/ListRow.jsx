import React from 'react';
const T = (r) => ({ fontFamily: 'var(--nn-font)', fontSize: `var(--nn-${r}-size)`, lineHeight: `var(--nn-${r}-line)`, fontWeight: `var(--nn-${r}-weight)` });
/** C-ROW. Name, detail, state in words, and a switch or Subir/Bajar/Ocultar/Mostrar buttons. Tonal profundo: the buttons are pills with a full-color border. */
export function ListRow({ title, detail, status, mark, trailing, actions, divider = true }) {
  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: 10, padding: '12px 0', borderBottom: divider ? '2px solid var(--nn-container)' : 0 }}>
      <div style={{ display: 'flex', flexWrap: 'wrap', alignItems: 'center', gap: 12 }}>
        {mark}
        <div style={{ flex: '1 1 calc(130px * var(--nn-text-scale))', minWidth: 0, display: 'flex', flexDirection: 'column', gap: 4 }}>
          <span style={{ ...T('label'), color: 'var(--nn-fg)', hyphens: 'none' }}>{title}</span>
          {detail && <span style={{ ...T('help'), color: 'var(--nn-fg-secondary)' }}>{detail}</span>}
          {status && <span style={{ display: 'flex', flexWrap: 'wrap', gap: 6 }}>{status}</span>}
        </div>
        {trailing && <div style={{ marginLeft: 'auto', flex: 'none' }}>{trailing}</div>}
      </div>
      {actions && actions.length > 0 && (
        <div style={{ display: 'flex', flexWrap: 'wrap', gap: 8 }}>
          {actions.map((a) => (
            <button key={a.label} type="button" onClick={a.onClick} disabled={a.disabled}
              style={{ ...T('help'), fontWeight: 700, minHeight: 'var(--nn-touch)', padding: '8px 16px', borderRadius: 'var(--nn-radius-pill)', border: '2px solid ' + (a.danger ? 'var(--nn-text-danger)' : 'var(--nn-tone-edge)'), background: 'transparent', color: a.danger ? 'var(--nn-text-danger)' : 'var(--nn-on-tone-soft)', cursor: a.disabled ? 'default' : 'pointer', opacity: a.disabled ? 0.4 : 1, textAlign: 'center', hyphens: 'none', wordBreak: 'keep-all' }}>{a.label}</button>
          ))}
        </div>
      )}
    </div>
  );
}
