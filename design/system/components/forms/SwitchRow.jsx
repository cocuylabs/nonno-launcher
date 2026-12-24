import React from 'react';
const T = (r) => ({ fontFamily: 'var(--nn-font)', fontSize: `var(--nn-${r}-size)`, lineHeight: `var(--nn-${r}-line)`, fontWeight: `var(--nn-${r}-weight)` });
/** C-SWITCH in Tonal profundo. Title, optional help, switch. The whole row toggles. Min 56. On: the track in the main color with a cream knob. Off: an empty track with a neutral border. The state word sits under the switch at 20. */
export function SwitchRow({ title, help, checked = false, onChange, disabled = false, stateWords = ['Apagado', 'Encendido'] }) {
  return (
    <button type="button" role="switch" aria-checked={checked} disabled={disabled} onClick={() => !disabled && onChange && onChange(!checked)}
      style={{ width: '100%', minHeight: 'var(--nn-touch)', display: 'flex', flexWrap: 'wrap', alignItems: 'center', gap: 12, padding: '6px 0', background: 'transparent', border: 0, color: 'var(--nn-fg)', textAlign: 'left', cursor: disabled ? 'default' : 'pointer', opacity: disabled ? 0.55 : 1 }}>
      <span style={{ flex: '1 1 calc(150px * var(--nn-text-scale))', minWidth: 0, display: 'flex', flexDirection: 'column', gap: 4 }}>
        <span style={{ ...T('label'), hyphens: 'none' }}>{title}</span>
        {help && <span style={{ ...T('help'), color: 'var(--nn-fg-secondary)' }}>{help}</span>}
      </span>
      <span style={{ display: 'flex', flexDirection: 'column', alignItems: 'center', gap: 2, flex: 'none', marginLeft: 'auto' }}>
        <span aria-hidden="true" style={{ width: 60, height: 34, borderRadius: 999, boxSizing: 'border-box', padding: 3, display: 'flex', alignItems: 'center', justifyContent: checked ? 'flex-end' : 'flex-start', border: '2px solid ' + (checked ? 'var(--nn-fill-primary)' : 'var(--nn-outline)'), background: checked ? 'var(--nn-fill-primary)' : 'transparent', transition: 'background var(--nn-dur) var(--nn-ease)' }}>
          <span style={{ width: 24, height: 24, borderRadius: '50%', background: checked ? 'var(--nn-on-primary)' : 'var(--nn-outline)' }} />
        </span>
        <span style={{ fontFamily: 'var(--nn-font)', fontSize: 'var(--nn-help-size)', lineHeight: 'calc(24px*var(--nn-text-scale))', fontWeight: 600, color: 'var(--nn-fg)' }}>{checked ? stateWords[1] : stateWords[0]}</span>
      </span>
    </button>
  );
}
