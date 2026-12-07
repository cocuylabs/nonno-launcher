import React from 'react';
const T = (r) => ({ fontFamily: 'var(--nn-font)', fontSize: `var(--nn-${r}-size)`, lineHeight: `var(--nn-${r}-line)`, fontWeight: `var(--nn-${r}-weight)` });
/** C-SWITCH. Title, optional help, switch. The whole row toggles. Min 56. */
export function SwitchRow({ title, help, checked = false, onChange, disabled = false, stateWords = ['Apagado', 'Encendido'] }) {
  return (
    <button type="button" role="switch" aria-checked={checked} disabled={disabled} onClick={() => !disabled && onChange && onChange(!checked)}
      style={{ width: '100%', minHeight: 'var(--nn-touch)', display: 'flex', alignItems: 'center', gap: 12, padding: '6px 0', background: 'transparent', border: 0, color: 'var(--nn-fg)', textAlign: 'left', cursor: disabled ? 'default' : 'pointer', opacity: disabled ? 0.55 : 1 }}>
      <span style={{ flex: 1, minWidth: 0, display: 'flex', flexDirection: 'column', gap: 4 }}>
        <span style={{ ...T('label'), hyphens: 'none' }}>{title}</span>
        {help && <span style={{ ...T('help'), color: 'var(--nn-fg-secondary)' }}>{help}</span>}
      </span>
      <span style={{ display: 'flex', flexDirection: 'column', alignItems: 'center', gap: 2, flex: 'none' }}>
        <span aria-hidden="true" style={{ width: 56, height: 32, borderRadius: 16, boxSizing: 'border-box', border: '2px solid ' + (checked ? 'var(--nn-fill-primary)' : 'var(--nn-outline)'), background: checked ? 'var(--nn-fill-primary)' : 'var(--nn-container)', position: 'relative', transition: 'background var(--nn-dur) var(--nn-ease)' }}>
          <span style={{ position: 'absolute', top: checked ? 2 : 6, left: checked ? 26 : 6, width: checked ? 24 : 16, height: checked ? 24 : 16, borderRadius: '50%', background: checked ? 'var(--nn-on-primary)' : 'var(--nn-outline)', transition: 'all var(--nn-dur) var(--nn-ease)' }} />
        </span>
        <span style={{ fontFamily: 'var(--nn-font)', fontSize: 16, lineHeight: '20px', fontWeight: 600, color: 'var(--nn-fg-secondary)' }}>{checked ? stateWords[1] : stateWords[0]}</span>
      </span>
    </button>
  );
}
