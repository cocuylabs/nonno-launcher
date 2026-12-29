const NNh = window.NonnoLauncherDesignSystem_71753f;
const { DynamicHeader, Tile, HelpDoor, Backdrop, Sheet, HomeIcon, Dock, Slot, PageDots, Button, Help, Glyph, Note } = NNh;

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
  const photo = v === 'photo', delivery = v === 'delivery', nohelp = v === 'nohelp', badges = v === 'badges', today = v === 'today';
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
            {/* Plan 025: the basic home has no pages, so «Hoy» and «Noticias» are two optional buttons. */}
            {today && <Tile label="Hoy" glyph="today" onClick={() => say('Abre «Hoy»: noticias, fotos, la tarjeta y los remedios del día.')} />}
            {today && <Tile label="Noticias" glyph="news" onClick={() => say('Abre Brave en su página de noticias. Antes, el aviso del navegador.')} />}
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

// Plan 025: «Hoy», the classic's first page on the left. What Nonno already has, with no internet: the news card opens
// the app the helper picked (Brave suggested), then the family photos, the card of the week and today's medicine.
const T = (r) => ({ fontFamily: 'var(--nn-font)', fontSize: `var(--nn-${r}-size)`, lineHeight: `var(--nn-${r}-line)`, fontWeight: `var(--nn-${r}-weight)` });
const TODAY = 'today';
// Fit by priority, like the call screen: when the page does not fit, the card of the week goes first (it is also in
// the Dynamic Header and in Help), then the photos. «Noticias» and today's medicine never go: no scrolling (JC).
function TodayPage({ say, photo }) {
  const ref = React.useRef(null);
  const [drop, setDrop] = React.useState(0);
  React.useLayoutEffect(() => {
    const box = ref.current && ref.current.parentElement;
    if (box && drop < 2 && box.scrollHeight > box.clientHeight + 1) setDrop(drop + 1);
  });
  const card = { width: '100%', boxSizing: 'border-box', borderRadius: 'var(--nn-radius-card)', border: '2px solid var(--nn-tone-edge)', background: photo ? 'var(--nn-bg)' : 'var(--nn-tone)', color: 'var(--nn-on-tone)', padding: '12px 16px', display: 'flex', alignItems: 'center', gap: 14, textAlign: 'left', cursor: 'pointer' };
  return (
    <div ref={ref} style={{ gridColumn: '1 / -1', display: 'flex', flexDirection: 'column', gap: 12 }}>
      <button type="button" onClick={() => say('Abre Brave en su página de noticias. Antes, el aviso del navegador.')} style={{ ...card, minHeight: 80 }}>
        <span style={{ width: 52, height: 52, borderRadius: 26, flex: 'none', background: 'var(--nn-medal)', color: 'var(--nn-on-medal)', display: 'inline-flex', alignItems: 'center', justifyContent: 'center' }}><Glyph name="news" size={30} /></span>
        <span style={{ flex: 1, minWidth: 0, display: 'flex', flexDirection: 'column', gap: 2 }}>
          <span style={{ ...T('button') }}>Noticias</span>
          <span style={{ ...T('help'), fontWeight: 600 }}>Abre Brave</span>
        </span>
        <Glyph name="chevron-right" size={24} />
      </button>
      <div style={{ ...card, cursor: 'default', background: 'transparent', color: 'var(--nn-fg)' }}>
        <span style={{ color: 'var(--nn-accent)', display: 'inline-flex' }}><Glyph name="medicine" size={28} /></span>
        <span style={{ flex: 1, display: 'flex', flexDirection: 'column', gap: 2 }}>
          <span style={{ ...T('button'), fontWeight: 600 }}>Pastilla de la presión</span>
          <span style={{ ...T('help'), color: 'var(--nn-fg-secondary)' }}>Hoy a las 20:00</span>
        </span>
      </div>
      {drop < 2 && <button type="button" onClick={() => say('Abre las fotos de la familia, una por una.')} style={{ position: 'relative', height: 76, borderRadius: 'var(--nn-radius-card)', overflow: 'hidden', border: 0, padding: 0, cursor: 'pointer' }}>
        <Backdrop placeholder />
        <span style={{ position: 'absolute', left: 12, bottom: 12, background: 'var(--nn-bg)', color: 'var(--nn-fg)', borderRadius: 'var(--nn-radius-label)', padding: '4px 10px', ...T('help'), fontWeight: 700 }}>Fotos de la familia</span>
      </button>}
      {drop < 1 && <Note tone="info" title="La tarjeta de la semana">Tu banco nunca te pide la clave por teléfono.</Note>}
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
  const photo = v === 'photo' || v === 'clean-photo', drag = v === 'drag', hint = v === 'hint', empty = v === 'empty', badges = v === 'badges';
  const clean = String(v).startsWith('clean');
  const withToday = v === 'today' || clean;
  const sheet = forceSheet || (v === 'menu' ? 'menu' : null);
  const pages = empty ? [CLASSIC_PAGES[0], []] : withToday ? [TODAY, ...CLASSIC_PAGES] : CLASSIC_PAGES;
  // «Hoy» opens on itself; the clean look opens on the first page of apps, with «Hoy» one swipe to the right.
  React.useEffect(() => { setPage(v === 'today' ? 0 : withToday ? 1 : 0); }, [v]);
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
  const icon = (c, i, extra = {}) => <HomeIcon key={c.l + i} label={c.l} glyph={c.g} tone={c.tone || 'primary'} onPhoto={photo} clean={clean} badge={badges ? c.b || 0 : 0} badgeLabel={c.bl} onClick={open(c)} {...extra} />;
  return (
    <div style={{ position: 'absolute', inset: 0 }}>
      <Backdrop placeholder={photo} />
      <div style={{ position: 'absolute', inset: 0, display: 'flex', flexDirection: 'column', padding: '8px 16px 12px', gap: 8 }}>
        <DynamicHeader onPhoto={photo} size="medium" time="10:42" weekday="Jueves" date="24 de diciembre" notice={headerNotice(v, go, say)} timeAt={String(v).endsWith('-side') ? 'side' : 'top'} />
        <div onPointerDown={down} onPointerUp={up} onPointerLeave={() => clearTimeout(hold.current)}
          style={{ flex: 1, minHeight: 0, overflowY: drag ? 'hidden' : 'auto', borderRadius: 24, border: '2px ' + (drag ? 'dashed var(--nn-fill-primary)' : 'solid transparent'), padding: 6, display: 'grid', gridTemplateColumns: 'repeat(3, minmax(0,1fr))', gridAutoRows: 'min-content', gap: '12px 4px', alignContent: 'start', touchAction: 'pan-y' }}>
          {pages[p] === TODAY
            ? <TodayPage say={say} photo={photo} />
            : pages[p].length === 0
            ? <div style={{ gridColumn: '1 / -1', paddingTop: 48 }}><Help align="center">No hay nada en esta pantalla.</Help></div>
            : pages[p].map((c, i) => icon(c, i, drag && i === 2 ? { ghost: true } : {}))}
          {drag && <Slot height={96} label="Lugar vacío en la página" />}
        </div>
        {hint && <div style={{ alignSelf: 'center', background: 'var(--nn-note-info-bg)', color: 'var(--nn-note-info-fg)', borderRadius: 12, padding: '6px 14px', font: '600 var(--nn-help-size)/var(--nn-help-line) var(--nn-font)', textAlign: 'center' }}>Mantén pulsado un ícono para moverlo.</div>}
        <PageDots count={pages.length} active={p} onSelect={setPage} marks={withToday ? { 0: { glyph: 'today', label: 'Hoy' } } : {}} />
        <div style={{ position: 'relative' }}>
          <Dock columns={3} dragging={drag} onPhoto={photo} clean={clean}>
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
