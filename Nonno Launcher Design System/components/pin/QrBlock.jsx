import React from 'react';
import { Code } from './Code.jsx';
/** C-QR. 240 square QR with the same secret written below in big letters. No camera needed. */
export function QrBlock({ secret = '', qrSrc }) {
  return (
    <div style={{ display: 'flex', flexDirection: 'column', alignItems: 'center', gap: 16 }}>
      <div role="img" aria-label="Cuadrado del emparejamiento. Las letras también están escritas abajo."
        style={{ width: 'var(--nn-qr)', height: 'var(--nn-qr)', boxSizing: 'border-box', borderRadius: 'var(--nn-radius-field)', background: '#FFFFFF', border: '2px solid var(--nn-outline)', display: 'flex', alignItems: 'center', justifyContent: 'center', padding: 16 }}>
        {qrSrc ? <img src={qrSrc} alt="" style={{ width: '100%', height: '100%', imageRendering: 'pixelated' }} />
          : <span style={{ fontFamily: 'var(--nn-font)', fontSize: 18, color: '#43506B', textAlign: 'center' }}>Código QR<br />240 × 240</span>}
      </div>
      <Code value={secret} groupSize={4} framed={false} />
    </div>
  );
}
