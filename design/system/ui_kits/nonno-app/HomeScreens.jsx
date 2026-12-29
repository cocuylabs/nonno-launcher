const NNh = window.NonnoLauncherDesignSystem_71753f;
const { DynamicHeader, Tile, HelpDoor, Backdrop, Sheet, HomeIcon, Dock, Slot, PageDots, Button, Help } = NNh;

// The one notice of the Dynamic Header (C-HEADER), by variant. An open delivery window is not a notice: its button says until when.
const HEADER_NOTICES = {
  silent: { title: 'Tu teléfono está en silencio.', action: 'Activar el sonido', say: 'Sube el volumen del timbre.' },
  internet: { title: 'No hay internet ahora.', action: 'Ver el Wi-Fi', say: 'Abre el panel de Internet.' },
  protection: { title: 'Nonno ya no avisa de las llamadas.', action: 'Avisar a mi familiar', say: 'Abre un mensaje para el familiar.' },
  danger: { title: 'Remote Help puede dejar que alguien controle tu teléfono', action: 'Ver', to: 'S-NEWAPP' },
  risky: { title: 'No devuelvas esa llamada: tenía señales de estafa.', action: 'Entendido', say: 'El aviso se cierra.' },
  access: { title: 'Una app puede ver lo que hay en tu teléfono', action: 'Ver', say: 'Abre la explicación de la app.' },
  storage: { title: 'El teléfono está casi lleno.', action: 'Ver el espacio', to: 'S-STORAGE' },
};
const headerNotice = (v, go, say) => {
  const n = HEADER_NOTICES[String(v).replace(/-side$/, '')];
  return n && { title: n.title, action: n.action, onAction: () => (n.to ? go(n.to) : say(n.say)) };
};

function HomeBasic({ v, go, say, setV }) {
  const photo = v === 'photo', delivery = v === 'delivery', nohelp = v === 'nohelp', badges = v === 'badges';
  const sys = (n) => () => say('Abre ' + n + ' del teléfono.');
  return (
    <div style={{ position: 'absolute', inset: 0 }}>
      <Backdrop placeholder={photo} />
      <div style={{ position: 'absolute', inset: 0, display: 'flex', flexDirection: 'column', padding: '8px 16px 0', gap: 12 }}>
        <DynamicHeader onPhoto={photo} time="10:42" weekday="Jueves" date="24 de diciembre" notice={headerNotice(v, go, say)} timeAt={String(v).endsWith('-side') ? 'side' : 'top'} />
        <div style={{ flex: 1, minHeight: 0, overflowY: 'auto', display: 'flex', flexDirection: 'column', gap: 16, paddingBottom: 16 }}>
          {/* Like visibleColumns() in GridColumns.kt: two per row while the longest name fits, else one. */}
          <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fill, minmax(min(100%, max(calc((100% - 12px) / 2), calc(40px + 116px * var(--nn-text-scale)))), 1fr))', gap: 12 }}>
            <Tile label="Teléfono" glyph="phone" tone="action" badge={badges ? 2 : 0} badgeLabel="2 llamadas perdidas" onClick={badges ? () => say('Abre Teléfono: arriba dice «Te llamaron» con las 2 llamadas, y la insignia se va.') : sys('Teléfono')} />
            <Tile label="Mensajes" glyph="messages" onClick={sys('Mensajes')} />
            <Tile label="Cámara" glyph="camera" onClick={sys('Cámara')} />
            <Tile label="Fotos" glyph="photos" onClick={sys('Fotos')} />
            <Tile label="Familia" glyph="family" onClick={() => go('S-FAMILY')} />
            <Tile label="Necesito ayuda" tone="danger" glyph="sos" onClick={() => go('S-SOS')} />
            <Tile label="WhatsApp" onClick={sys('WhatsApp')} />
            <Tile label="Play Store" glyph="store" onClick={() => go('S-EDU', 'play')} />
          </div>
          <div style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
            <Tile label={delivery ? 'Entrega hasta las 14:30' : 'Espero una entrega'} tone="quiet" glyph="delivery" size="row" onClick={() => go('S-DELIVERY', delivery ? 'open' : undefined)} />
            <Tile label="Espacio del teléfono" tone="quiet" glyph="storage" size="row" onClick={() => go('S-STORAGE')} />
            {nohelp ? <HelpDoor onClick={() => go('S-PIN', 'enter')} /> : <Tile label="Ayuda" tone="quiet" glyph="help" size="row" badge={badges ? 1 : 0} badgeLabel="1 cosa para tu familiar" onClick={() => go('S-PIN', 'enter')} />}
          </div>
        </div>
      </div>
      {v === 'missing' && <Sheet kind="dialog" title="No se encontró la app" closeLabel="Aceptar" closeOnScrim={false} onClose={() => setV('normal')}>Este teléfono todavía no tiene una app para esto. Pídele ayuda a tu familiar.</Sheet>}
    </div>
  );
}

const CLASSIC_PAGES = [
  [{ l: 'Mensajes', g: 'messages' }, { l: 'Cámara', g: 'camera' }, { l: 'Fotos', g: 'photos' }, { l: 'Familia', g: 'family' }, { l: 'WhatsApp' }, { l: 'Play Store', g: 'store', edu: 'play' }, { l: 'Espacio del teléfono', g: 'storage', to: 'S-STORAGE' }, { l: 'Espero una entrega', g: 'delivery', tone: 'warning', to: 'S-DELIVERY' }],
  [{ l: 'Facebook', edu: 'facebook' }, { l: 'Calculadora', g: 'calculator' }],
];
const CLASSIC_DOCK = [{ l: 'Teléfono', g: 'phone', tone: 'action', b: 2, bl: '2 llamadas perdidas' }, { l: 'Necesito ayuda', g: 'sos', tone: 'danger', to: 'S-SOS' }, { l: 'Ayuda', g: 'help', tone: 'quiet', to: 'S-PIN', tv: 'enter', b: 1, bl: '1 cosa para tu familiar' }];

function HomeClassic({ v, go, say, setV, forceSheet }) {
  const [page, setPage] = React.useState(0);
  const photo = v === 'photo', drag = v === 'drag', hint = v === 'hint', empty = v === 'empty', badges = v === 'badges';
  const sheet = forceSheet || (v === 'menu' ? 'menu' : null);
  const pages = empty ? [CLASSIC_PAGES[0], []] : CLASSIC_PAGES;
  const p = Math.min(empty ? 1 : page, pages.length - 1);
  const open = (c) => () => {
    if (drag) return;
    if (c.edu) return go('S-EDU', c.edu);
    if (c.to) return go(c.to, c.tv);
    say('Abre ' + c.l + '.');
  };
  const hold = React.useRef(null), sx = React.useRef(null);
  const down = (e) => { sx.current = e.clientX; if (e.target === e.currentTarget) hold.current = setTimeout(() => setV('menu'), 550); };
  const up = (e) => { clearTimeout(hold.current); const dx = e.clientX - (sx.current ?? e.clientX); if (Math.abs(dx) > 50) setPage((x) => Math.max(0, Math.min(pages.length - 1, x + (dx < 0 ? 1 : -1)))); };
  const icon = (c, i, extra = {}) => <HomeIcon key={c.l + i} label={c.l} glyph={c.g} tone={c.tone || 'primary'} onPhoto={photo} badge={badges ? c.b || 0 : 0} badgeLabel={c.bl} onClick={open(c)} {...extra} />;
  return (
    <div style={{ position: 'absolute', inset: 0 }}>
      <Backdrop placeholder={photo} />
      <div style={{ position: 'absolute', inset: 0, display: 'flex', flexDirection: 'column', padding: '8px 16px 12px', gap: 8 }}>
        <DynamicHeader onPhoto={photo} size="medium" time="10:42" weekday="Jueves" date="24 de diciembre" notice={headerNotice(v, go, say)} timeAt={String(v).endsWith('-side') ? 'side' : 'top'} />
        <div onPointerDown={down} onPointerUp={up} onPointerLeave={() => clearTimeout(hold.current)}
          style={{ flex: 1, minHeight: 0, overflowY: drag ? 'hidden' : 'auto', borderRadius: 24, border: '2px ' + (drag ? 'dashed var(--nn-fill-primary)' : 'solid transparent'), padding: 6, display: 'grid', gridTemplateColumns: 'repeat(3, minmax(0,1fr))', gridAutoRows: 'min-content', gap: '12px 4px', alignContent: 'start', touchAction: 'pan-y' }}>
          {pages[p].length === 0
            ? <div style={{ gridColumn: '1 / -1', paddingTop: 48 }}><Help align="center">No hay nada en esta pantalla.</Help></div>
            : pages[p].map((c, i) => icon(c, i, drag && i === 2 ? { ghost: true } : {}))}
          {drag && <Slot height={96} label="Lugar vacío en la página" />}
        </div>
        {hint && <div style={{ alignSelf: 'center', background: 'var(--nn-note-info-bg)', color: 'var(--nn-note-info-fg)', borderRadius: 12, padding: '6px 14px', font: '600 var(--nn-help-size)/var(--nn-help-line) var(--nn-font)', textAlign: 'center' }}>Mantén pulsado un ícono para moverlo.</div>}
        <PageDots count={pages.length} active={p} onSelect={setPage} />
        <div style={{ position: 'relative' }}>
          <Dock columns={3} dragging={drag} onPhoto={photo}>
            {drag ? [icon(CLASSIC_DOCK[0], 0), icon(CLASSIC_DOCK[2], 2), <Slot key="s1" active height={96} label="Lugar vacío en fijas" />] : CLASSIC_DOCK.map((c, i) => icon(c, i))}
          </Dock>
          {drag && <div style={{ position: 'absolute', left: 222, top: -40, width: 84, pointerEvents: 'none' }}><HomeIcon label="Fotos" glyph="photos" lifted /></div>}
        </div>
      </div>
      {sheet && (
        <Sheet title="Esta pantalla" onClose={() => setV(forceSheet ? v : 'rest')}
          actions={<>{sheet !== 'last' && <Button variant="secondary" onClick={() => say('Se agregó la pantalla 3.')}>Agregar una pantalla</Button>}<Button variant="secondary" onClick={() => say('Los íconos pasan a la pantalla anterior.')}>Quitar esta pantalla</Button></>}>
          {sheet === 'last' ? 'Ya tienes el máximo de pantallas. Puedes quitar esta; sus íconos pasan a la anterior.' : 'Agrega una pantalla, o quita esta. Los íconos de la que quitas pasan a la anterior.'}
        </Sheet>
      )}
    </div>
  );
}

function OverlayScreen(props) {
  if (props.v === 'dialog') return <HomeBasic {...props} v="missing" setV={() => props.say('Se cerró el diálogo.')} />;
  return <HomeClassic {...props} v="rest" forceSheet={props.v} setV={() => props.say('Se cerró el menú.')} />;
}

window.NONNO_SCREENS = Object.assign(window.NONNO_SCREENS || {}, { 'S-HOME-BASIC': HomeBasic, 'S-HOME-CLASSIC': HomeClassic, 'S-OVERLAY': OverlayScreen });
