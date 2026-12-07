import React from 'react';
import { Glyph } from '../core/Glyph.jsx';
const T = (r) => ({ fontFamily: 'var(--nn-font)', fontSize: `var(--nn-${r}-size)`, lineHeight: `var(--nn-${r}-line)`, fontWeight: `var(--nn-${r}-weight)` });
/** SH-NOTIF. A system notification, not a Nonno screen. Two text actions at most. */
export function Notification({ title, text, level, actions = [], time = 'ahora', onClick }) {
  const lv = { verde: ['#DDF1E6', '#0A6B3F', 'Esperada'], amarillo: ['#FFF4D6', '#14213D', 'Aviso'], naranja: ['#FFE3CC', '#7A3300', 'Alerta'], rojo: ['#FBEAEA', '#A61B1B', 'Riesgo'] }[level];
  return (
    <div onClick={onClick} style={{ background: 'var(--nn-raised)', color: 'var(--nn-on-raised)', borderRadius: 24, padding: 16, boxShadow: 'var(--nn-elevation-raised)', display: 'flex', flexDirection: 'column', gap: 8, cursor: onClick ? 'pointer' : 'default' }}>
      <div style={{ display: 'flex', alignItems: 'center', gap: 8, fontFamily: 'var(--nn-font)', fontSize: 16, lineHeight: '20px', color: 'var(--nn-fg-secondary)' }}>
        <span style={{ width: 24, height: 24, borderRadius: '50%', background: 'var(--nn-navy)', color: 'var(--nn-cream)', display: 'inline-flex', alignItems: 'center', justifyContent: 'center' }}><Glyph name="shield" size={14} /></span>
        <span>Nonno · {time}</span>
        {lv && <span style={{ marginLeft: 'auto', background: lv[0], color: lv[1], borderRadius: 8, padding: '2px 10px', fontWeight: 700 }}>{lv[2]}</span>}
      </div>
      <div style={{ ...T('help'), fontWeight: 700, color: 'var(--nn-on-raised)' }}>{title}</div>
      {text && <div style={{ ...T('help'), color: 'var(--nn-on-raised)' }}>{text}</div>}
      {actions.length > 0 && (
        <div style={{ display: 'flex', gap: 8, marginTop: 4 }}>
          {actions.slice(0, 2).map((a, i) => (
            <button key={a.label} type="button" onClick={(e) => { e.stopPropagation(); a.onClick && a.onClick(); }}
              style={{ flex: 1, minHeight: 'var(--nn-touch)', borderRadius: 'var(--nn-radius-pill)', border: '2px solid ' + (i === 0 ? 'transparent' : 'var(--nn-outline)'), background: i === 0 ? 'var(--nn-container)' : 'transparent', color: 'var(--nn-on-raised)', fontFamily: 'var(--nn-font)', fontWeight: 700, fontSize: 18, lineHeight: '22px', cursor: 'pointer', padding: '6px 10px', whiteSpace: 'nowrap' }}>{a.label}</button>
          ))}
        </div>
      )}
    </div>
  );
}
