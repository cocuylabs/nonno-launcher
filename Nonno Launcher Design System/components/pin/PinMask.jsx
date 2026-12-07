import React from 'react';
/** C-MASK. Filled and empty circles. Screen readers hear «Dígitos ingresados: n de 4». Digits are never shown. */
export function PinMask({ length = 4, filled = 0, error = false }) {
  return (
    <div role="status" aria-live="polite" aria-label={`Dígitos ingresados: ${filled} de ${length}`} style={{ display: 'flex', justifyContent: 'center', gap: 16 }}>
      {Array.from({ length }).map((_, i) => {
        const on = i < filled;
        return (
          <span key={i} aria-hidden="true" style={{ width: 56, height: 56, borderRadius: 'var(--nn-radius-field)', border: '2px solid ' + (error ? 'var(--nn-text-danger)' : on ? 'var(--nn-fg)' : 'var(--nn-outline)'), display: 'inline-flex', alignItems: 'center', justifyContent: 'center', background: on ? 'var(--nn-container)' : 'transparent' }}>
            <span style={{ width: 20, height: 20, borderRadius: '50%', background: on ? 'var(--nn-fg)' : 'transparent', border: on ? 0 : '2px dashed var(--nn-outline)' }} />
          </span>
        );
      })}
    </div>
  );
}
