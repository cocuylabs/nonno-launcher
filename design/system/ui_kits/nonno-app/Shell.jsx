const { useState, useEffect } = React;
const kitTag = { queda: ['Se queda', '#E7E2D6', '#14213D'], cambia: ['Cambia', '#E7F3F8', '#0B4F6C'], funde: ['Se funde', '#FFF4D6', '#5A4300'], nueva: ['Nueva', '#DDF1E6', '#09623A'] };

const KIT_PALETTES = [['petroleo', 'Petróleo', '#0B4F6C'], ['marino', 'Marino', '#1F3A6B'], ['indigo', 'Índigo', '#3B3B8F'], ['ciruela', 'Ciruela', '#5E2A5C'], ['cacao', 'Cacao', '#6A3B22'], ['grafito', 'Grafito', '#33404F']];

function KitPhone({ theme, palette, scale, children, onHome, onBack, toast }) {
  return (
    <div style={{ width: 384, flex: 'none', background: '#0B1220', borderRadius: 44, padding: 12, boxShadow: '0 24px 60px rgba(20,33,61,.28)' }}>
      <div data-theme={theme} data-palette={palette} data-nn style={{ '--nn-text-scale': scale, width: 360, height: 800, borderRadius: 32, overflow: 'hidden', display: 'flex', flexDirection: 'column', background: 'var(--nn-bg)', position: 'relative' }}>
        <div style={{ height: 28, flex: 'none', display: 'flex', alignItems: 'center', justifyContent: 'space-between', padding: '0 20px', font: '600 14px/1 var(--nn-font)', color: 'var(--nn-fg)', background: 'var(--nn-bg)' }}>
          <span>10:42</span><span style={{ opacity: .7 }}>4G · 82 %</span>
        </div>
        <div style={{ flex: 1, minHeight: 0, position: 'relative' }}>{children}</div>
        <div style={{ height: 36, flex: 'none', display: 'flex', alignItems: 'center', justifyContent: 'center', gap: 56, background: 'var(--nn-bg)', borderTop: '1px solid var(--nn-container)' }}>
          <button onClick={onBack} title="Atrás del sistema" style={kitNavBtn}>◁ Atrás</button>
          <button onClick={onHome} title="Inicio del teléfono" style={kitNavBtn}>○ Inicio</button>
        </div>
        {toast && <div style={{ position: 'absolute', left: 24, right: 24, bottom: 52, background: '#14213D', color: '#FFFCF5', borderRadius: 16, padding: '12px 16px', font: '500 16px/22px var(--nn-font)', zIndex: 90, textAlign: 'center' }}>{toast}</div>}
      </div>
    </div>
  );
}
const kitNavBtn = { background: 'transparent', border: 0, color: 'var(--nn-fg-secondary)', font: '600 13px/1 var(--nn-font)', cursor: 'pointer', padding: '8px 10px' };

function KitNotes({ id, v, setV, open, setOpen }) {
  const n = window.NONNO_NOTES[id];
  if (!n) return null;
  const h = { font: '700 12px/16px var(--nn-font)', letterSpacing: '.08em', textTransform: 'uppercase', color: '#43506B', margin: '16px 0 6px' };
  return (
    <div style={{ flex: '1 1 280px', maxWidth: 460, font: '400 13px/19px var(--nn-font)', color: '#14213D' }}>
      <div style={{ font: '600 13px/16px var(--nn-font)', color: '#43506B' }}>{id} · {n.shell}</div>
      <h2 style={{ font: '700 20px/26px var(--nn-font)', margin: '2px 0 6px' }}>{n.title}</h2>
      <div style={{ display: 'grid', gridTemplateColumns: 'auto 1fr', gap: '4px 12px' }}>
        <b>Quién</b><span>{n.who}</span><b>Acción</b><span>{n.main}</span>
      </div>
      <div style={h}>Estados</div>
      <div style={{ display: 'flex', flexWrap: 'wrap', gap: 6 }}>
        {n.variants.map(([k, l]) => (
          <button key={k} onClick={() => setV(k)} style={{ font: '600 12px/16px var(--nn-font)', padding: '5px 10px', borderRadius: 999, cursor: 'pointer', border: '2px solid ' + (v === k ? '#0B4F6C' : '#C9C2B2'), background: v === k ? '#0B4F6C' : '#FFFCF5', color: v === k ? '#FFFCF5' : '#14213D' }}>{l}</button>
        ))}
      </div>
      <button onClick={() => setOpen(!open)} style={{ marginTop: 16, display: 'flex', alignItems: 'center', gap: 6, font: '700 12px/16px var(--nn-font)', padding: '6px 12px', borderRadius: 8, cursor: 'pointer', border: '2px solid #14213D', background: open ? '#14213D' : 'transparent', color: open ? '#FFFCF5' : '#14213D' }}>{open ? 'Ocultar notas' : 'Ver notas'} · piezas, reglas{n.flags.length ? ' · ' + n.flags.length + ' por confirmar' : ''}</button>
      {open && <>
      <div style={h}>Piezas, de arriba abajo</div>
      <div style={{ display: 'flex', flexDirection: 'column', gap: 8 }}>
        {n.pieces.map(([c, tag, t], i) => (
          <div key={i} style={{ display: 'grid', gridTemplateColumns: '72px 1fr', gap: 8, alignItems: 'start' }}>
            <span style={{ font: '700 11px/14px var(--nn-font)', padding: '3px 6px', borderRadius: 6, background: kitTag[tag][1], color: kitTag[tag][2], textAlign: 'center' }}>{kitTag[tag][0]}</span>
            <span><b>{c}</b>{t ? ' — ' + t : ''}</span>
          </div>
        ))}
      </div>
      <div style={{ ...h, color: '#A61B1B' }}>No cambia (comportamiento del brief)</div>
      <ul style={{ margin: 0, paddingLeft: 18, color: '#A61B1B' }}>{n.rules.map((r, i) => <li key={i}>{r}</li>)}</ul>
      {n.flags.length > 0 && <>
        <div style={{ ...h, color: '#A61B1B' }}>Toca una regla roja · por confirmar</div>
        {n.flags.map((f, i) => <div key={i} style={{ border: '2px solid #A61B1B', background: '#FBEAEA', color: '#7A1414', borderRadius: 10, padding: '8px 10px', marginBottom: 8 }}><b>! </b>{f}</div>)}
      </>}
      </>}
    </div>
  );
}

function KitApp() {
  const saved = (() => { try { return JSON.parse(localStorage.getItem('nonno-kit-v2') || '{}'); } catch (e) { return {}; } })();
  const [stack, setStack] = useState(saved.stack || [['S-HOME-BASIC', 'normal']]);
  const [theme, setTheme] = useState(saved.theme || 'light');
  const [palette, setPalette] = useState(saved.palette || 'petroleo');
  const [scale, setScale] = useState(1);
  const [notes, setNotes] = useState(!!saved.notes);
  const [toast, setToast] = useState(null);
  const [app, setApp] = useState({ paired: true });
  useEffect(() => { localStorage.setItem('nonno-kit-v2', JSON.stringify({ stack, theme, palette, notes })); }, [stack, theme, palette, notes]);
  const [id, v] = stack[stack.length - 1];
  const first = (s) => window.NONNO_NOTES[s].variants[0][0];
  const say = (t) => { setToast(t); clearTimeout(window.__kt); window.__kt = setTimeout(() => setToast(null), 2200); };
  const nav = {
    v, app, setApp, say, palette, setPalette,
    setV: (nv) => setStack((s) => [...s.slice(0, -1), [id, nv]]),
    go: (s, nv) => setStack((st) => [...st, [s, nv || first(s)]]),
    replace: (s, nv) => setStack((st) => [...st.slice(0, -1), [s, nv || first(s)]]),
    back: () => setStack((st) => (st.length > 1 ? st.slice(0, -1) : st)),
    home: () => setStack([[app.mode === 'classic' ? 'S-HOME-CLASSIC' : 'S-HOME-BASIC', app.mode === 'classic' ? 'rest' : 'normal']]),
  };
  const isHome = id.startsWith('S-HOME');
  const Comp = window.NONNO_SCREENS[id];
  const jump = (s) => setStack(s.startsWith('S-HOME') ? [[s, first(s)]] : [[ 'S-HOME-BASIC', 'normal' ], [s, first(s)]]);
  return (
    <div style={{ display: 'flex', flexWrap: 'wrap', gap: 28, padding: 24, alignItems: 'start', minHeight: '100vh', boxSizing: 'border-box', background: '#EFE8D8' }}>
      <nav style={{ width: 190, flex: 'none', display: 'flex', flexDirection: 'column', gap: 4, font: '500 13px/17px var(--nn-font)', color: '#14213D' }}>
        <div style={{ display: 'flex', alignItems: 'center', gap: 10, marginBottom: 12 }}>
          <img src="../../assets/brand/nonno-icon.svg" alt="" style={{ width: 36, height: 36, borderRadius: 10 }} />
          <div><div style={{ font: '700 18px/22px var(--nn-font)' }}>Nonno</div><div style={{ fontSize: 13, color: '#43506B' }}>Recomposición de UX</div></div>
        </div>
        {window.NONNO_ORDER.map(([g, ids]) => (
          <div key={g} style={{ display: 'flex', flexDirection: 'column', gap: 2, marginBottom: 10 }}>
            <div style={{ font: '700 11px/16px var(--nn-font)', letterSpacing: '.08em', textTransform: 'uppercase', color: '#43506B', margin: '6px 0 4px' }}>{g}</div>
            {ids.map((s) => (
              <button key={s} onClick={() => jump(s)} style={{ textAlign: 'left', border: 0, borderRadius: 10, padding: '4px 8px', cursor: 'pointer', background: s === id ? '#14213D' : 'transparent', color: s === id ? '#FFFCF5' : '#14213D', font: 'inherit' }}>
                <span style={{ opacity: .65, fontSize: 11, display: 'block' }}>{s}</span>{window.NONNO_NOTES[s].title}
              </button>
            ))}
          </div>
        ))}
        <div style={{ font: '700 11px/16px var(--nn-font)', letterSpacing: '.08em', textTransform: 'uppercase', color: '#43506B', margin: '6px 0 4px' }}>Vista</div>
        <div style={{ display: 'flex', gap: 4 }}>{[['light', 'Claro'], ['dark', 'Oscuro']].map(([k, l]) => <button key={k} onClick={() => setTheme(k)} style={kitSeg(theme === k)}>{l}</button>)}</div>
        <div style={{ display: 'flex', gap: 4, marginTop: 4 }}>{[1, 1.25, 1.5, 1.75].map((k) => <button key={k} onClick={() => setScale(k)} style={kitSeg(scale === k)}>{k === 1 ? '1×' : k + '×'}</button>)}</div>
        <div style={{ fontSize: 12, color: '#43506B', marginTop: 4 }}>Tamaño de texto de Nonno</div>
        <div style={{ font: '700 11px/16px var(--nn-font)', letterSpacing: '.08em', textTransform: 'uppercase', color: '#43506B', margin: '10px 0 4px' }}>Color</div>
        <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 4 }}>{KIT_PALETTES.map(([k, l, hex]) => (
          <button key={k} onClick={() => setPalette(k)} aria-pressed={palette === k} style={{ ...kitSeg(palette === k), display: 'flex', alignItems: 'center', gap: 6, justifyContent: 'flex-start' }}>
            <span aria-hidden="true" style={{ width: 14, height: 14, borderRadius: 999, background: hex, border: '2px solid #FFFCF5', boxShadow: '0 0 0 1px #14213D', flex: 'none' }} />{l}
          </button>
        ))}</div>
        <div style={{ fontSize: 12, color: '#43506B', marginTop: 4 }}>Lo elige el familiar en Opciones → Inicio y apariencia → Color.</div>
      </nav>
      <div style={{ position: 'sticky', top: 28, flex: 'none' }}>
        <KitPhone theme={theme} palette={palette} scale={scale} toast={toast} onHome={nav.home} onBack={() => (isHome ? say('Atrás no sale de Nonno.') : nav.back())}>
          {Comp ? <Comp key={id} {...nav} /> : null}
        </KitPhone>
      </div>
      <KitNotes id={id} v={v} setV={nav.setV} open={notes} setOpen={setNotes} />
    </div>
  );
}
const kitSeg = (on) => ({ flex: 1, font: '600 13px/16px var(--nn-font)', padding: '7px 6px', borderRadius: 8, cursor: 'pointer', border: '2px solid ' + (on ? '#14213D' : '#C9C2B2'), background: on ? '#14213D' : 'transparent', color: on ? '#FFFCF5' : '#14213D' });

Object.assign(window, { KitApp });
