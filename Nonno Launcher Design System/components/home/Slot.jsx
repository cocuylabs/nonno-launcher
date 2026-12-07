import React from 'react';
/** C-SLOT. Empty place in the dock (or page) while dragging. Same size as the icon in that row. */
export function Slot({ height = 96, active = false, label }) {
  return (
    <div aria-label={label || 'Lugar vacío'} style={{ height, borderRadius: 'var(--nn-radius-icon)', border: '2px dashed ' + (active ? 'var(--nn-fill-primary)' : 'var(--nn-outline)'), background: active ? 'var(--nn-selected)' : 'transparent', boxSizing: 'border-box' }} />
  );
}
