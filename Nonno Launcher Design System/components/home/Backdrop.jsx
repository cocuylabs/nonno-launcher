import React from 'react';
/** C-BACKDROP. Cream (or night) ground, or a local photo cropped to fill. */
export function Backdrop({ src, placeholder = false }) {
  if (src) return <img src={src} alt="" style={{ position: 'absolute', inset: 0, width: '100%', height: '100%', objectFit: 'cover' }} />;
  if (placeholder) {
    return (
      <div aria-hidden="true" style={{ position: 'absolute', inset: 0, background: 'repeating-linear-gradient(135deg, #8A9A8C 0 14px, #829385 14px 28px)', display: 'flex', alignItems: 'flex-end', justifyContent: 'flex-end', padding: 8 }}>
        <span style={{ fontFamily: 'ui-monospace, monospace', fontSize: 11, color: '#FFFCF5', background: 'rgba(15,27,46,.55)', padding: '2px 6px', borderRadius: 4 }}>foto local del familiar</span>
      </div>
    );
  }
  return <div aria-hidden="true" style={{ position: 'absolute', inset: 0, background: 'var(--nn-bg)' }} />;
}
