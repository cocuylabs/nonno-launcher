import React from 'react';
const T = (r) => ({ fontFamily: 'var(--nn-font)', fontSize: `var(--nn-${r}-size)`, lineHeight: `var(--nn-${r}-line)`, fontWeight: `var(--nn-${r}-weight)` });
/** C-FIELD. One line, min 56, 22 or larger for a code. */
export function Field({ label, value = '', onChange, placeholder, code = false, error, help, inputMode, type = 'text', id }) {
  const [focus, setFocus] = React.useState(false);
  const fid = id || React.useId();
  const border = error ? 'var(--nn-text-danger)' : focus ? 'var(--nn-fill-primary)' : 'var(--nn-outline)';
  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: 8 }}>
      {label && <label htmlFor={fid} style={{ ...T('help'), fontWeight: 600, color: 'var(--nn-fg)' }}>{label}</label>}
      <input id={fid} type={type} value={value} placeholder={placeholder} inputMode={inputMode || (code ? 'numeric' : undefined)} aria-invalid={!!error}
        onChange={(e) => onChange && onChange(e.target.value)} onFocus={() => setFocus(true)} onBlur={() => setFocus(false)}
        style={{ ...(code ? { fontFamily: 'var(--nn-font)', fontSize: 'var(--nn-code-size)', lineHeight: 'var(--nn-code-line)', fontWeight: 700, letterSpacing: '.18em', textAlign: 'center' } : T('body')), minHeight: 'var(--nn-touch)', width: '100%', boxSizing: 'border-box', padding: '8px 16px', borderRadius: 'var(--nn-radius-field)', border: '2px solid ' + border, boxShadow: focus || error ? 'inset 0 0 0 2px ' + border : 'none', background: 'var(--nn-bg)', color: 'var(--nn-fg)', outline: 'none', fontVariantNumeric: 'tabular-nums' }} />
      {error && <p role="alert" style={{ ...T('help'), margin: 0, color: 'var(--nn-text-danger)', fontWeight: 600 }}>{error}</p>}
      {help && !error && <p style={{ ...T('help'), margin: 0, color: 'var(--nn-fg-secondary)' }}>{help}</p>}
    </div>
  );
}
