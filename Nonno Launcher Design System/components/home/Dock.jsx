import React from 'react';
/** C-DOCK. Fixed zone of the classic home. Stays at the bottom. */
export function Dock({ children, columns = 4, dragging = false, onPhoto = false }) {
  return (
    <div role="group" aria-label="Fijas"
      style={{ display: 'grid', gridTemplateColumns: `repeat(${columns}, minmax(0,1fr))`, gap: 8, padding: 8, borderRadius: 'var(--nn-radius-card)', background: onPhoto ? 'var(--nn-bg)' : 'var(--nn-container)', border: '2px ' + (dragging ? 'dashed var(--nn-fill-primary)' : 'solid transparent'), transition: 'border-color var(--nn-dur) var(--nn-ease)' }}>
      {children}
    </div>
  );
}
