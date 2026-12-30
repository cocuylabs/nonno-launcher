const NNp = window.NonnoLauncherDesignSystem_71753f;
const P = { ...NNp };

function EduScreen({ v, back, home, say }) {
  // Plan 008: the bank's pause, the same screen with its own words, while a call with an unknown number goes on. It
  // never blocks: «Volver al inicio» at once, «Abrir el banco» after 15 seconds.
  const [left, setLeft] = React.useState(15);
  React.useEffect(() => { if (v !== 'bank') return undefined; setLeft(15); const t = setInterval(() => setLeft((x) => Math.max(0, x - 1)), 1000); return () => clearInterval(t); }, [v]);
  if (v === 'bank') {
    return (
      <P.Screen onBack={back} footer={<>
        <P.Button variant="secondary" onClick={home}>Volver al inicio</P.Button>
        {left === 0 ? <P.Button onClick={() => say('Abre la app del banco.')}>Abrir Mi Banco</P.Button> : <P.Help align="center">Puedes abrirla en {left} segundos.</P.Help>}
      </>}>
        <div style={{ height: 8 }} />
        <P.ScreenHeader eyebrow="Vas a abrir">Mi Banco</P.ScreenHeader>
        <P.Note tone="warn" size="large" title="Estás en una llamada con un número que no tienes guardado.">Tu banco nunca te pide abrir la app durante una llamada. Si alguien te lo pide, cuelga.</P.Note>
      </P.Screen>
    );
  }
  const names = { play: 'Play Store', facebook: 'Facebook', browser: 'Navegador', files: 'Archivos', settings: 'Ajustes', missing: 'Play Store' };
  const name = names[v] || 'Play Store';
  const missing = v === 'missing';
  return (
    <P.Screen onBack={back} footer={missing ? <P.Button variant="secondary" onClick={home}>Volver al inicio</P.Button> : <P.Button onClick={() => say('Abre ' + name + '.')}>Abrir {name}</P.Button>}>
      <div style={{ height: 8 }} />
      <P.ScreenHeader eyebrow="Vas a abrir">{name}</P.ScreenHeader>
      <P.Note tone="warn" size="large" title="Si un anuncio dice que el teléfono se va a llenar en minutos, es una estafa.">No instales nada. Pregúntale a tu familiar.</P.Note>
      {missing && <P.Note tone="danger">Este teléfono no tiene esa app.</P.Note>}
    </P.Screen>
  );
}

function StorageScreen({ v, back, say }) {
  const low = v === 'low';
  const free = low ? 2 : 12, total = 64;
  return (
    <P.Screen onBack={back} footer={<P.Button onClick={() => say('Abre Almacenamiento en Ajustes.')}>Ver el espacio en Ajustes</P.Button>}>
      <P.ScreenHeader>Espacio del teléfono</P.ScreenHeader>
      <div style={{ display: 'flex', flexDirection: 'column', gap: 8, padding: '8px 0' }}>
        <span style={{ font: '700 var(--nn-code-size)/var(--nn-code-line) var(--nn-font)', color: 'var(--nn-fg)' }}>{free} GB libres</span>
        <span style={{ font: '600 var(--nn-date-size)/var(--nn-date-line) var(--nn-font)', color: 'var(--nn-fg-secondary)' }}>de {total} GB</span>
        <div aria-hidden="true" style={{ height: 16, borderRadius: 8, background: 'var(--nn-container)', overflow: 'hidden', marginTop: 8 }}>
          <div style={{ width: ((total - free) / total * 100) + '%', height: '100%', background: low ? 'var(--nn-fill-warning)' : 'var(--nn-fill-primary)' }} />
        </div>
        {low && <P.Help tone="default">Queda poco. Las fotos y los videos son lo que más ocupa.</P.Help>}
      </div>
      <P.Body>Nonno no borra archivos ni cierra apps. El teléfono limpia solo su memoria de trabajo.</P.Body>
      <P.Note tone="warn" title="Si un anuncio dice que el teléfono se va a llenar en minutos, es una estafa.">No instales nada. Pregúntale a tu familiar.</P.Note>
    </P.Screen>
  );
}

function FamilyScreen({ v, back, go }) {
  if (v === 'unpaired') {
    return (
      <P.Screen onBack={back}>
        <P.ScreenHeader>Familia</P.ScreenHeader>
        <P.Body strong>Todavía no hay un familiar emparejado.</P.Body>
        <P.Body>Pídele a quien te ayuda con el teléfono que abra Ayuda contigo. Lo hacen juntos, en el mismo lugar.</P.Body>
      </P.Screen>
    );
  }
  return (
    <P.Screen onBack={back} footer={<P.Button onClick={() => go('S-SEND', 'family')}>Escribir a mi familiar</P.Button>}>
      <P.ScreenHeader>Familia</P.ScreenHeader>
      <div style={{ background: 'var(--nn-container)', borderRadius: 24, padding: 20, display: 'flex', alignItems: 'center', gap: 16 }}>
        <P.AppMark glyph="family" size={56} />
        <div style={{ display: 'flex', flexDirection: 'column', gap: 2 }}>
          <P.Help>Tu familiar</P.Help>
          <span style={{ font: '600 var(--nn-label-size)/var(--nn-label-line) var(--nn-font)', fontVariantNumeric: 'tabular-nums' }}>+56 9 5555 0123</span>
        </div>
      </div>
      <P.Body>El mensaje se abre ya escrito. Tú lo envías.</P.Body>
    </P.Screen>
  );
}

function SosScreen({ v, back, go }) {
  if (v === 'unpaired') {
    return (
      <P.Screen onBack={back}>
        <P.ScreenHeader>Necesito ayuda</P.ScreenHeader>
        <P.Body strong>Todavía no hay un familiar emparejado.</P.Body>
        <P.Body>Pídele a quien te ayuda con el teléfono que lo empareje en Ayuda. Mientras tanto, usa Teléfono para llamar.</P.Body>
        <P.Help>Esto no llama a emergencias.</P.Help>
      </P.Screen>
    );
  }
  return (
    <P.Screen onBack={back} footer={<P.Button variant="danger" onClick={() => go('S-SEND', 'sos')}>Escribir mensaje de ayuda</P.Button>}>
      <P.ScreenHeader>Necesito ayuda</P.ScreenHeader>
      <P.Body>Esto prepara un mensaje para tu familiar. Tú lo envías.</P.Body>
      <P.Note tone="warn">Si lo permites, el mensaje lleva un mapa aproximado de dónde estás.</P.Note>
      <P.Help>Esto no llama a emergencias.</P.Help>
    </P.Screen>
  );
}

function SendScreen({ v, back, say }) {
  const msg = { family: 'Llámame cuando puedas.', sos: 'Necesito ayuda. Estoy aquí: maps.google.com/?q=-33.45,-70.66', call: 'Recibí una llamada de un número que no conozco. Por favor llámame.', noapp: 'Llámame cuando puedas.' }[v];
  return (
    <P.Screen onBack={back}>
      <P.ScreenHeader>Elige cómo enviarlo</P.ScreenHeader>
      <div style={{ border: '2px solid var(--nn-outline)', borderRadius: 24, padding: 16, display: 'flex', flexDirection: 'column', gap: 8, background: 'var(--nn-raised)' }}>
        <P.Help>Para: tu familiar · +56 9 5555 0123</P.Help>
        <span style={{ font: '400 var(--nn-body-size)/var(--nn-body-line) var(--nn-font)', color: 'var(--nn-fg)', overflowWrap: 'anywhere' }}>«{msg}»</span>
        <P.Help>Esto se va a enviar</P.Help>
      </div>
      {v === 'noapp'
        ? <P.Note tone="danger">Este teléfono no tiene WhatsApp ni Mensajes. Pídele ayuda a tu familiar.</P.Note>
        : <>
          <P.Button onClick={() => say('Abre WhatsApp con el mensaje escrito.')}>WhatsApp</P.Button>
          <P.Button variant="secondary" onClick={() => say('Abre Mensajes con el texto escrito.')}>Mensaje de texto</P.Button>
          <P.Help>Tú pulsas Enviar en la otra app. Nonno no lo envía por ti.</P.Help>
        </>}
    </P.Screen>
  );
}

function DeliveryScreen({ v, setV, back, go, say }) {
  const [d, setD] = React.useState('2h');
  if (v === 'open') {
    return (
      <P.Screen onBack={back} footer={<P.Button variant="secondary" onClick={() => go('S-PIN', 'enter')}>Terminarla ahora</P.Button>}>
        <P.ScreenHeader>Ventana de entrega</P.ScreenHeader>
        <div style={{ display: 'flex', flexDirection: 'column', gap: 4 }}>
          <P.Help>Abierta hasta las</P.Help>
          <span style={{ font: '700 var(--nn-code-size)/var(--nn-code-line) var(--nn-font)' }}>14:30</span>
        </div>
        <P.Body>Las llamadas siguen sonando.</P.Body>
        <P.Note tone="warn">Un repartidor nunca pide claves ni códigos.</P.Note>
        <P.Help>Terminarla antes pide el PIN.</P.Help>
      </P.Screen>
    );
  }
  if (v === 'off') return <P.Screen onBack={back}><P.ScreenHeader>La ventana de entrega está apagada</P.ScreenHeader><P.Body>Tu familiar la apagó en Opciones. Las llamadas suenan como siempre.</P.Body></P.Screen>;
  if (v === 'nopin') return <P.Screen onBack={back}><P.ScreenHeader>Espero una entrega</P.ScreenHeader><P.Body>Para abrirla hace falta el PIN, y todavía no hay uno.</P.Body><P.Help>Pídele a tu familiar que elija un PIN en Ayuda.</P.Help></P.Screen>;
  if (v === 'link') return <P.Screen onBack={back} footer={<P.Button onClick={back}>Listo</P.Button>}><P.ScreenHeader>Ventana de entrega</P.ScreenHeader><P.Body strong>La ventana de entrega está abierta hasta las 14:30.</P.Body><P.Body>Tu familiar la envió. Las llamadas siguen sonando.</P.Body></P.Screen>;
  const helper = v === 'helper';
  const opts1 = [{ value: '1h', label: '1 hora', hint: 'Hasta las 11:42' }, { value: '2h', label: '2 horas', hint: 'Hasta las 12:42' }, { value: '4h', label: '4 horas', hint: 'Hasta las 14:42' }];
  return (
    <P.Screen onBack={back} footer={<P.Button onClick={() => (helper ? say('Abre Compartir con el enlace nonno://delivery.') : setV('open'))}>{helper ? 'Enviar la ventana' : 'Abrir la ventana'}</P.Button>}>
      <P.ScreenHeader eyebrow={helper ? 'Para el teléfono de tu familiar' : undefined}>¿Por cuánto tiempo?</P.ScreenHeader>
      <P.Note tone="warn">El teléfono sigue sonando. Un repartidor nunca pide claves ni códigos.</P.Note>
      <P.Help tone="default">Un rato</P.Help>
      <P.Choice value={d} onChange={setD} options={opts1} />
      <P.Help tone="default">Todo el día</P.Help>
      <P.Choice columns={1} value={d} onChange={setD} options={[{ value: 'day', label: 'Hasta la noche', hint: 'Hasta las 23:59' }]} />
      {helper && <P.Help>Esto escribe un mensaje con un enlace. Tú pulsas Enviar. Solo funciona en el teléfono emparejado.</P.Help>}
    </P.Screen>
  );
}

function NotifStage({ children }) {
  return (
    <div style={{ position: 'absolute', inset: 0 }}>
      <div style={{ position: 'absolute', inset: 0, opacity: .35, pointerEvents: 'none' }}><window.NONNO_SCREENS.S_HOME_PREVIEW /></div>
      <div style={{ position: 'absolute', inset: 0, background: 'var(--nn-scrim)' }} />
      <div style={{ position: 'absolute', left: 12, right: 12, top: 12, display: 'flex', flexDirection: 'column', gap: 12 }}>{children}</div>
    </div>
  );
}

function NotifCall({ v, go, say }) {
  const t = {
    verde: ['Llamada esperada', 'Tu entrega sigue abierta hasta las 14:30. Un repartidor nunca pide claves ni códigos.'],
    amarillo: ['Número que no tienes guardado', 'Puede ser un repartidor. Nunca des claves ni códigos.'],
    naranja: ['Esta llamada tiene señales de estafa', 'Nunca des claves ni códigos.'],
    rojo: ['Esto parece una estafa', 'Nunca des claves, códigos ni dinero.'],
  }[v];
  return (
    <NotifStage>
      <P.Notification level={v} title={t[0]} text={t[1]} actions={[{ label: 'Es un repartidor', onClick: () => say('Ese número pesa menos durante la ventana.') }, { label: 'No lo conozco', onClick: () => go('S-SEND', 'call') }]} />
      <div style={{ background: 'var(--nn-raised)', borderRadius: 24, padding: 16, font: '400 18px/24px var(--nn-font)', color: 'var(--nn-on-raised)', opacity: .9 }}>La llamada sigue sonando en la pantalla del teléfono.</div>
    </NotifStage>
  );
}

function NotifApp({ v, go }) {
  return (
    <NotifStage>
      {v === 'many'
        ? <P.Notification title="Se instalaron 3 apps nuevas" text="No están en el inicio. Toca para revisarlas." onClick={() => go('S-NEWAPP', 'list')} />
        : <P.Notification title="TikTok no está en el inicio" text="Se instaló hoy. Toca para decidir." onClick={() => go('S-NEWAPP', 'card')} />}
    </NotifStage>
  );
}

window.NONNO_SCREENS = Object.assign(window.NONNO_SCREENS || {}, {
  'S-EDU': EduScreen, 'S-STORAGE': StorageScreen, 'S-FAMILY': FamilyScreen, 'S-SOS': SosScreen, 'S-SEND': SendScreen, 'S-DELIVERY': DeliveryScreen, 'S-NOTIF-CALL': NotifCall, 'S-NOTIF-APP': NotifApp,
  S_HOME_PREVIEW: () => React.createElement(window.NONNO_SCREENS['S-HOME-BASIC'], { v: 'normal', go() {}, say() {}, setV() {} }),
});
