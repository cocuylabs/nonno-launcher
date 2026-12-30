const NNf = window.NonnoLauncherDesignSystem_71753f;
const F = { ...NNf };
const Label = ({ children }) => <div style={{ font: '700 var(--nn-help-size)/var(--nn-help-line) var(--nn-font)', color: 'var(--nn-fg)', marginTop: 8 }}>{children}</div>;

function PinScreen({ v, setV, back, replace, go }) {
  const [pin, setPin] = React.useState('');
  const [code, setCode] = React.useState('');
  React.useEffect(() => { setPin(''); }, [v]);
  const add = (d) => setPin((p) => (p + d).slice(0, 4));
  const del = () => setPin((p) => p.slice(0, -1));
  if (v === 'recovery') {
    return (
      <F.Screen onBack={back} footer={<F.Button onClick={() => replace('S-HELP')}>Ya lo anoté</F.Button>}>
        <F.ScreenHeader align="center">Anota este código</F.ScreenHeader>
        <F.Body align="center">Si olvidas el PIN, este código permite elegir otro. Se muestra una sola vez.</F.Body>
        <F.Code label="Código de recuperación" value="48210937" />
        <F.Help align="center">Escríbelo en papel y guárdalo con tu familiar. No le saques foto.</F.Help>
      </F.Screen>
    );
  }
  if (v === 'forgot') {
    return (
      <F.Screen onBack={() => setV('enter')} footer={<F.Button onClick={() => setV('choose')}>Continuar</F.Button>}>
        <F.ScreenHeader align="center">Escribe el código de recuperación</F.ScreenHeader>
        <F.Body align="center">Son los 8 dígitos que anotaste al elegir el PIN.</F.Body>
        <F.Field code value={code} onChange={setCode} label="Código de 8 dígitos" />
        <F.Note tone="info" limit="Esta pantalla no borra nada.">Si también lo perdiste: abre Ajustes de Android, luego Aplicaciones, Nonno, Almacenamiento, y borra el almacenamiento. Eso elimina los datos de Nonno en este teléfono.</F.Note>
      </F.Screen>
    );
  }
  const t = {
    choose: ['Elige un PIN', 'Elígelo con tu familiar. Lo necesitas para abrir Ayuda.'],
    confirm: ['Escribe el PIN otra vez', 'Escribe el mismo PIN una vez más.'],
    mismatch: ['Elige un PIN', 'Esos PIN no coinciden. Empieza de nuevo.'],
    enter: ['Ingresa tu PIN', 'Solo tú y tu familiar de confianza lo conocen.'],
    wrong: ['Ingresa tu PIN', 'Ese PIN no es correcto. Espera 30 segundos y vuelve a probar.'],
  }[v];
  const err = v === 'mismatch' || v === 'wrong';
  const next = () => {
    if (pin.length < 4) return;
    if (v === 'choose' || v === 'mismatch') return setV('confirm');
    if (v === 'confirm') return setV('recovery');
    if (pin === '0000') return setV('wrong');
    replace('S-HELP');
  };
  const entering = v === 'enter' || v === 'wrong';
  return (
    <F.Screen onBack={back} footer={<F.Button disabled={pin.length < 4} onClick={next}>Continuar</F.Button>}>
      <F.ScreenHeader align="center">{t[0]}</F.ScreenHeader>
      {err ? <F.Help tone="danger" align="center">{t[1]}</F.Help> : <F.Body align="center">{t[1]}</F.Body>}
      {(v === 'choose' || v === 'mismatch') && <F.Note tone="warn">No hay PIN de fábrica. Este PIN vive solo en este teléfono.</F.Note>}
      <F.PinMask filled={pin.length} error={err && pin.length === 0} />
      <F.Keypad onDigit={add} onDelete={del} />
      {entering && <F.Button variant="secondary" onClick={() => setV('forgot')}>Olvidé mi PIN</F.Button>}
    </F.Screen>
  );
}

function HelpScreen({ v, back, go, say }) {
  return (
    <F.Screen onBack={back}>
      <F.ScreenHeader>Ayuda y ajustes</F.ScreenHeader>
      <F.Button onClick={() => go('S-OPTIONS', 'closed')}>Opciones</F.Button>
      <Label>Este teléfono</Label>
      <div>
        <F.ValueRow title="Nonno como inicio" value={v === 'missing' ? 'Ahora el inicio es otra app' : 'Nonno es el inicio'} status={<F.Chip state={v === 'missing' ? 'missing' : 'on'} />} onClick={() => say('Abre el ajuste de inicio del teléfono.')} />
        {v === 'noset' && <F.Help tone="danger">Este teléfono no tiene ese ajuste. Búscalo en Ajustes, Apps, Apps predeterminadas.</F.Help>}
        <F.ValueRow title="Revisar llamadas" value={v === 'old' ? 'Esta versión de Android no lo permite' : 'Nonno revisa y avisa'} status={<F.Chip state={v === 'old' ? 'unavailable' : 'on'} />} onClick={v === 'old' ? undefined : () => say('Pide el rol de filtro de llamadas.')} />
        <F.ValueRow title="Avisos" value="Para avisar de llamadas y apps nuevas" status={<F.Chip state="on" />} onClick={() => say('Pide el permiso de notificaciones.')} />
      </div>
      <F.Note tone="warn" title="Nonno nunca rechaza una llamada.">Avisa cuando una parece riesgosa. Las llamadas que ocultan el número no llegan a Nonno y suenan igual.</F.Note>
      <Label>Para el familiar</Label>
      <F.Button variant="secondary" onClick={() => go('S-PIN', 'choose')}>Cambiar el PIN</F.Button>
      <F.Help>Versión 0.1.0 (foss)</F.Help>
    </F.Screen>
  );
}

function OptionsScreen({ v, setV, back, go, say, palette, setPalette }) {
  const [mode, setMode] = React.useState('basic');
  const [lock, setLock] = React.useState(true);
  const [size, setSize] = React.useState('normal');
  const [theme, setTheme] = React.useState('system');
  const PALS = [['petroleo', 'Petróleo'], ['marino', 'Marino'], ['indigo', 'Índigo'], ['ciruela', 'Ciruela'], ['cacao', 'Cacao'], ['grafito', 'Grafito']];
  const swatch = (k) => (
    <span data-palette={k} aria-hidden="true" style={{ display: 'flex', alignItems: 'center', gap: 6, padding: 6, borderRadius: 16, background: 'var(--nn-tone)', border: '2px solid var(--nn-tone-edge)' }}>
      <span style={{ width: 24, height: 24, borderRadius: 999, background: 'var(--nn-medal)' }} />
      <span style={{ width: 28, height: 6, borderRadius: 3, background: 'var(--nn-on-tone)' }} />
    </span>
  );
  const [silence, setSilence] = React.useState(false);
  const [cleanLook, setCleanLook] = React.useState(false);
  const [todayPage, setTodayPage] = React.useState(false);
  const [ftc, setFtc] = React.useState(true);
  const [askAfter, setAskAfter] = React.useState(true);
  const [bankPause, setBankPause] = React.useState(true);
  const [dlv, setDlv] = React.useState('home');
  const tog = (k) => () => setV(v === k ? 'closed' : k);
  return (
    <F.Screen onBack={back} gap={12} ground="page">
      <F.ScreenHeader>Opciones</F.ScreenHeader>
      <div style={{ background: 'var(--nn-note-warn-bg)', border: '2px solid var(--nn-edge)', borderRadius: 24, padding: '8px 16px' }}>
        <F.Help tone="default"><b>Para revisar</b></F.Help>
        <F.ValueRow title="TikTok espera" value="No está en el inicio" onClick={() => go('S-NEWAPP', 'card')} />
        <F.ValueRow title="Falta Contactos" value="Sin él no se silencia a nadie" onClick={() => setV('status')} />
        {v === 'calls-blocked' && <F.ValueRow title="La pantalla de llamada no se abrió sola" value="Se contestó desde la notificación" onClick={() => setV('calls-blocked')} />}
      </div>
      <F.Section title="Inicio y apariencia" summary={'Básico · texto normal · ' + (PALS.find(([k]) => k === palette) || PALS[0])[1]} open={v === 'home'} onToggle={tog('home')}>
        <F.Choice value={mode} onChange={setMode} options={[{ value: 'basic', label: 'Básico', hint: 'Botones grandes' }, { value: 'classic', label: 'Clásico', hint: 'Íconos y páginas' }]} />
        <F.ValueRow title="Botones del inicio" value="9 botones · Ayuda visible" onClick={() => go('S-TILES')} />
        <F.SwitchRow title="Bloquear íconos del clásico" help="Encendido, los íconos se quedan donde están." checked={lock} onChange={setLock} />
        {/* Plan 025: only with the classic home. */}
        {mode === 'classic' && <F.SwitchRow title="Aspecto limpio" help="Íconos y letra de tamaño normal, sin bandeja, como un inicio común. Lo que protege no cambia." checked={cleanLook} onChange={setCleanLook} />}
        {mode === 'classic' && <F.SwitchRow title="Página Hoy" help="Una página a la izquierda, a un deslizar a la derecha: noticias, fotos de la familia, la tarjeta de la semana y los remedios del día." checked={todayPage} onChange={setTodayPage} />}
        <F.ValueRow title="Noticias" value="Brave · bloquea anuncios" onClick={() => say('Elige la app de noticias entre las permitidas.')} />
        <Label>Tamaño del texto</Label>
        <F.Choice value={size} onChange={setSize} options={[{ value: 'normal', label: 'Normal' }, { value: 'l', label: 'Grande' }, { value: 'xl', label: 'Más grande' }, { value: 'xxl', label: 'El más grande' }]} />
        <Label>Tema</Label>
        <F.Choice value={theme} onChange={setTheme} options={[{ value: 'system', label: 'Del teléfono' }, { value: 'light', label: 'Claro' }, { value: 'dark', label: 'Oscuro' }]} />
        <Label>Color</Label>
        <F.Help>Por ejemplo, los botones del inicio. Teléfono sigue verde y Necesito ayuda sigue roja.</F.Help>
        <F.Choice name="Color" value={palette} onChange={setPalette} options={PALS.map(([k, l]) => ({ value: k, label: l, drawing: swatch(k) }))} />
        <F.ValueRow title="Foto del inicio" value="Sin foto. Se queda en este teléfono." onClick={() => say('Abre el selector de fotos.')} />
      </F.Section>
      <F.Section title="Apps" summary="1 app nueva esperando" needsLook open={v === 'apps'} onToggle={tog('apps')}>
        {/* Plan 026: the way in, first and in words. Play opens straight away: the helper already passed the PIN. */}
        <F.Button onClick={() => go('S-NEWAPP', 'installed')}>Instalar una app</F.Button>
        <F.Help>Se abre Google Play. Lo que instales espera a que lo permitas.</F.Help>
        <F.ValueRow title="Apps recomendadas" value="1 app, con por qué" onClick={() => go('S-NEWAPP', 'recommended')} />
        <F.ValueRow title="Apps nuevas" value="TikTok" status={<F.Chip state="waiting" />} onClick={() => go('S-NEWAPP', 'card')} />
        <F.ValueRow title="Apps del inicio" value="12 permitidas" onClick={() => go('S-ALLOWED')} />
        {/* Plan 008: only from Nonno, and it never blocks. */}
        <F.ValueRow title="Apps del banco" value="Mi Banco" onClick={() => go('S-ALLOWED')} />
        <F.SwitchRow title="Pausa al abrir el banco durante una llamada" help="Si hay una llamada con un número que no está guardado, abrir el banco desde Nonno espera 15 segundos y avisa. Abierto desde otro lado, Nonno no lo frena." checked={bankPause} onChange={setBankPause} />
        <F.Help>Play, Facebook, el navegador, Archivos y Ajustes muestran un aviso cada vez que se abren desde Nonno.</F.Help>
        <F.ValueRow title="Apps desconocidas" value="Abre el ajuste del teléfono" onClick={() => say('Abre el ajuste de orígenes desconocidos.')} />
      </F.Section>
      <F.Section title="Llamadas" summary={silence ? 'Las llamadas de riesgo pueden quedar en silencio' : 'Las llamadas de riesgo siguen sonando'} open={v === 'calls' || v === 'calls-blocked' || v === 'calls-us'} onToggle={tog('calls')}>
        <F.SwitchRow title="Silenciar riesgo" help="Las llamadas naranja y rojas suenan sin sonido. No se rechazan." checked={silence} onChange={setSilence} />
        <F.Note tone="warn">Puede callar a un médico o a un repartidor. Los contactos, los que siempre suenan y las emergencias siguen sonando.</F.Note>
        <F.ValueRow title="Números para silenciar" value="2 números" onClick={() => go('S-SILENCE', 'list')} />
        <F.ValueRow title="Siempre suenan" value="1 número" onClick={() => go('S-SILENCE', 'list')} />
        <F.ValueRow title="Llamadas quietas" value="3 esta semana" onClick={() => go('S-SILENCE', 'list')} />
        {/* Plan 008, with Nonno as the phone app. */}
        <F.SwitchRow title="Preguntar al colgar con un desconocido" help="Después de más de un minuto con un número que no está guardado: «¿Te pidieron claves, códigos, dinero o tarjetas de regalo?»." checked={askAfter} onChange={setAskAfter} />
        {v === 'calls-us' && <F.SwitchRow title="Números reportados en EE. UU." help="Avisa cuando llama un número que otras personas reportaron a la FTC por llamadas no deseadas. Solo avisa: la llamada suena igual. La lista viene con Nonno y se renueva con cada versión." checked={ftc} onChange={setFtc} />}
        {v === 'calls-blocked' && <>
          <Label>Nonno como app de teléfono</Label>
          <F.Help tone="default">Nonno es la app de teléfono de este teléfono.</F.Help>
          {/* Any brand: the last call rang without Nonno's screen (CallScreenWatch). On a Xiaomi missing its two MIUI
              permissions, «En los Xiaomi, un paso más» shows here instead, with «Abrir los permisos de Nonno». */}
          <F.Note tone="warn" title="La pantalla de llamada no se abrió sola">En la última llamada, este teléfono no dejó que Nonno abriera su pantalla; se pudo contestar desde la notificación. Algunas marcas piden un permiso propio en los ajustes de la app, como «Mostrar en pantalla de bloqueo», «Ventanas emergentes en segundo plano» o «Inicio automático». Si no se arregla, vuelve al teléfono del sistema.</F.Note>
          <F.Button onClick={() => say('Abre los ajustes de Nonno en Android (en un Xiaomi, sus permisos de MIUI).')}>Abrir los ajustes de Nonno</F.Button>
          <F.Button variant="secondary" onClick={() => say('Abre las apps predeterminadas de Android.')}>Volver al teléfono del sistema</F.Button>
        </>}
      </F.Section>
      <F.Section title="Entrega" summary="Cualquiera la abre" open={v === 'delivery'} onToggle={tog('delivery')}>
        <F.Choice columns={1} value={dlv} onChange={setDlv} options={[{ value: 'home', label: 'Cualquiera la abre' }, { value: 'pin', label: 'Pedir el PIN' }, { value: 'off', label: 'Apagada' }]} />
        <F.Help>Apagada oculta el botón y no acepta enlaces.</F.Help>
      </F.Section>
      <F.Section title="Familia y PIN" summary="Hay un familiar emparejado" open={v === 'family'} onToggle={tog('family')}>
        <F.Help tone="default">Familiar: +56 9 5555 0123</F.Help>
        <F.Button variant="secondary" onClick={() => go('S-PAIR', 'show')}>Ver emparejamiento</F.Button>
        <F.Button variant="secondary" onClick={() => go('S-PAIR', 'check')}>Comprobar código</F.Button>
        <F.Button variant="secondary" onClick={() => go('S-PIN', 'choose')}>Cambiar el PIN</F.Button>
        <F.Button variant="danger" onClick={() => go('S-PAIR', 'unpair')}>Desemparejar</F.Button>
      </F.Section>
      <F.Section title="Permisos y estado" summary="Falta: Contactos" needsLook open={v === 'status'} onToggle={tog('status')}>
        <F.ValueRow title="Avisos" status={<F.Chip state="on" />} onClick={() => say('Abre el permiso.')} />
        <F.ValueRow title="Ubicación" value="Solo al pedir ayuda" status={<F.Chip state="on" />} onClick={() => say('Abre el permiso.')} />
        <F.ValueRow title="Contactos" value="Para no silenciar a nadie guardado" status={<F.Chip state="missing" />} onClick={() => say('Pide el permiso de contactos.')} />
        <F.ValueRow title="Filtro de llamadas" status={<F.Chip state="on" />} onClick={() => say('Abre el rol.')} />
        <F.ValueRow title="Nonno como inicio" status={<F.Chip state="on" />} onClick={() => say('Abre el ajuste.')} />
        <F.ValueRow title="App de teléfono" value="Teléfono" onClick={() => say('Abre el ajuste.')} />
        <F.ValueRow title="Avisos legales" onClick={() => say('Abre los avisos legales.')} />
      </F.Section>
    </F.Screen>
  );
}

const TILE_LIST = ['Teléfono', 'Mensajes', 'Cámara', 'Fotos', 'Familia', 'Necesito ayuda', 'Espero una entrega', 'Espacio del teléfono', 'Ayuda'];
function TilesScreen({ v, back, say }) {
  const [tab, setTab] = React.useState(v === 'classic' ? 'classic' : 'order');
  React.useEffect(() => setTab(v === 'classic' ? 'classic' : 'order'), [v]);
  const hidden = v === 'hidden' ? ['Teléfono'] : [];
  const shown = TILE_LIST.filter((t) => !hidden.includes(t));
  const fixed = ['Teléfono', 'Mensajes', 'Necesito ayuda', 'Ayuda'];
  return (
    <F.Screen onBack={back} gap={12}>
      <F.ScreenHeader>Botones del inicio</F.ScreenHeader>
      <F.Choice value={tab} onChange={setTab} options={[{ value: 'order', label: 'Orden' }, { value: 'classic', label: 'Página y fijas' }]} />
      {hidden.length > 0 && <F.Note tone="warn" title="Teléfono está fuera del inicio.">Desde Nonno no se puede marcar. Las llamadas que entran siguen sonando.</F.Note>}
      <div>
        {shown.map((t, i) => tab === 'order'
          ? <F.ListRow key={t} title={t} actions={[{ label: 'Subir', disabled: i === 0 }, { label: 'Bajar', disabled: i === shown.length - 1 }, { label: 'Ocultar', onClick: () => say(t + ' sale del inicio. No se desinstala.') }]} />
          : <F.ListRow key={t} title={t} detail={fixed.includes(t) ? 'Fija, en todas las pantallas' : 'Pantalla 1'} actions={fixed.includes(t) ? [{ label: 'Quitar de fijas' }] : [{ label: 'Fijar' }, { label: 'Mover a pantalla 2' }]} />)}
      </div>
      <F.ScreenHeader>Fuera del inicio</F.ScreenHeader>
      {hidden.length ? hidden.map((t) => <F.ListRow key={t} title={t} actions={[{ label: 'Mostrar' }]} />) : <F.Help>Todos los botones están en el inicio.</F.Help>}
      <F.ScreenHeader>Agregar una app</F.ScreenHeader>
      <F.ListRow title="Facebook" status={<F.Chip state="neutral">Muestra un aviso al abrirse</F.Chip>} actions={[{ label: 'Agregar' }]} />
      <F.ListRow title="Calculadora" actions={[{ label: 'Agregar' }]} divider={false} />
    </F.Screen>
  );
}

const ALLOWED = [
  ['Teléfono', 'De fábrica', 'factory'], ['Mensajes', 'De fábrica', 'factory'], ['WhatsApp', 'Vino de Google Play', 'on'], ['Play Store', 'Vino con el teléfono', 'on', true], ['TikTok', 'Vino de Google Play', 'wait'], ['Calculadora', 'Vino con el teléfono', 'off'],
];
function AllowedScreen({ v, back, say }) {
  const [q, setQ] = React.useState(v === 'empty' ? 'zzz' : '');
  const [on, setOn] = React.useState({ WhatsApp: true, 'Play Store': true });
  React.useEffect(() => setQ(v === 'empty' ? 'zzz' : ''), [v]);
  const rows = ALLOWED.filter((r) => r[0].toLowerCase().includes(q.toLowerCase()));
  return (
    <F.Screen onBack={back} gap={12}>
      <F.ScreenHeader>Apps del inicio</F.ScreenHeader>
      <F.Body>Encendida, la app puede verse en el inicio. Encender no la abre.</F.Body>
      <F.Field label="Buscar por nombre" inputMode="search" value={q} onChange={setQ} />
      {rows.length === 0 && <F.Help>Ninguna app tiene ese nombre.</F.Help>}
      {rows.map(([n, origin, st, careful]) => {
        const checked = st === 'factory' || !!on[n];
        const chip = st === 'factory' ? <F.Chip state="neutral">De fábrica</F.Chip> : st === 'wait' && !on[n] ? <F.Chip state="waiting">Esperando</F.Chip> : checked ? <F.Chip state="on">En el inicio</F.Chip> : <F.Chip state="unavailable">Fuera del inicio</F.Chip>;
        return (
          <div key={n} style={{ borderBottom: '2px solid var(--nn-container)', paddingBottom: 8, display: 'flex', flexDirection: 'column', gap: 6 }}>
            <F.SwitchRow title={n} help={origin} checked={checked} disabled={st === 'factory'} onChange={(x) => setOn((o) => ({ ...o, [n]: x }))} />
            <div style={{ display: 'flex', flexWrap: 'wrap', gap: 6, alignItems: 'center' }}>
              {chip}{careful && <F.Chip state="neutral">Muestra un aviso</F.Chip>}
              {st !== 'factory' && <button onClick={() => say('Abre el desinstalador del teléfono, que pregunta.')} style={{ marginLeft: 'auto', minHeight: 56, padding: '8px 16px', borderRadius: 999, border: '2px solid var(--nn-text-danger)', background: 'transparent', color: 'var(--nn-text-danger)', font: '700 var(--nn-help-size)/1 var(--nn-font)', cursor: 'pointer' }}>Quitar</button>}
            </div>
          </div>
        );
      })}
      <F.Help>Nonno no ve todas las apps del teléfono, a propósito. Quitar abre la pantalla del teléfono, que pregunta antes de borrar.</F.Help>
    </F.Screen>
  );
}

function NewAppScreen({ v, setV, back, go, say }) {
  const [code, setCode] = React.useState(v === 'wrong' || v === 'locked' ? '123456' : '');
  const [news, setNews] = React.useState(true);
  if (v === 'list') {
    return (
      <F.Screen onBack={back}>
        <F.ScreenHeader>Apps nuevas</F.ScreenHeader>
        <F.Body>Estas apps no están en el inicio. Revísalas de una en una.</F.Body>
        {['TikTok', 'Juego de cartas', 'Radio FM'].map((n) => <F.Button key={n} onClick={() => setV('card')}>{n}</F.Button>)}
      </F.Screen>
    );
  }
  if (v === 'recommended') {
    // Plan 027: why, in facts with a source, whose app it is, no affiliation, and the decision is the helper's.
    return (
      <F.Screen onBack={back}>
        <F.ScreenHeader>Apps recomendadas</F.ScreenHeader>
        <div style={{ display: 'flex', alignItems: 'center', gap: 16 }}>
          <F.AppMark letter="Brave" size={64} outlined />
          <div><F.Body><b>Brave</b></F.Body><F.Help>Para leer noticias e internet</F.Help></div>
        </div>
        <F.Note tone="info" title="Por qué la recomienda Nonno">Bloquea de fábrica los anuncios y rastreadores de terceros, y por esos anuncios entran muchas estafas. No bloquea los anuncios del propio sitio.</F.Note>
        <F.Help>Brave es de Brave Software. Nonno no está afiliado ni recibe nada por recomendarla, y no controla lo que la app hace. Instalarla es tu decisión.</F.Help>
        <F.Button onClick={() => say('Abre la ficha de Brave en Google Play. Al volver, su ficha espera tu PIN.')}>Instalar desde Google Play</F.Button>
      </F.Screen>
    );
  }
  if (v === 'allowed') {
    // After «Permitir», never the next app's card in the same place: a second tap allowed another app on a Xiaomi.
    return (
      <F.Screen onBack={back} footer={<F.Button onClick={back}>Listo</F.Button>}>
        <F.ScreenHeader>Brave quedó permitida</F.ScreenHeader>
        <F.Body>Ya está en el inicio.</F.Body>
        <F.Note tone="info">Hay otras apps nuevas esperando. Revísalas de una en una.</F.Note>
        <F.Button variant="secondary" onClick={() => setV('list')}>Ver las otras apps</F.Button>
      </F.Screen>
    );
  }
  if (v === 'installed') {
    // Plan 026: back from «Instalar una app», the new app's card opens by itself. The PIN still asks (rule 9, JC).
    return (
      <F.Screen onBack={back} footer={<F.Button onClick={() => (code.length >= 4 ? (say('Brave queda en el inicio' + (news ? ' y se usa para Noticias.' : '.')), back()) : setV('wrong'))}>Permitir y ponerla en el inicio</F.Button>}>
        <div style={{ display: 'flex', alignItems: 'center', gap: 16 }}>
          <F.AppMark letter="Brave" size={64} outlined />
          <div><F.ScreenHeader>Instalaste Brave</F.ScreenHeader><F.Help>Vino de Google Play</F.Help></div>
        </div>
        <F.Note tone="info" limit="Nonno no puede cerrarla ni impedir que se abra.">Espera a que la permitas. Mientras, no está en el inicio.</F.Note>
        <F.SwitchRow title="Usarla para Noticias" help="La tarjeta «Noticias» de «Hoy» abre esta app." checked={news} onChange={setNews} />
        <F.Field code label="PIN o código del familiar" value={code} onChange={setCode} help="El mismo PIN de los Ajustes." />
      </F.Screen>
    );
  }
  if (v === 'none') return <F.Screen onBack={back}><F.ScreenHeader>Apps nuevas</F.ScreenHeader><F.Body>No hay apps nuevas en espera.</F.Body><F.Help>Cuando se instale una, aparece aquí y en una notificación.</F.Help></F.Screen>;
  const err = v === 'wrong' ? 'Ese código no es correcto.' : v === 'locked' ? 'Demasiados intentos. Espera un minuto y vuelve a probar.' : null;
  return (
    <F.Screen onBack={back} footer={<F.Button disabled={v === 'nopin' || v === 'locked'} onClick={() => (code.length >= 4 ? (say('TikTok queda permitida en el inicio.'), back()) : setV('wrong'))}>Permitir esta app</F.Button>}>
      <div style={{ display: 'flex', alignItems: 'center', gap: 16 }}>
        <F.AppMark letter="TikTok" size={64} outlined />
        <div><F.ScreenHeader>TikTok</F.ScreenHeader><F.Help>Vino de Google Play</F.Help></div>
      </div>
      <F.Note tone="info" limit="Nonno no puede cerrarla ni impedir que se abra.">No está en el inicio. Puede abrirse sola desde otra app o una notificación.</F.Note>
      <F.Button variant="danger" onClick={() => say('Abre el desinstalador del teléfono.')}>Quitar esta app</F.Button>
      <F.Button variant="secondary" onClick={() => go('S-SEND', 'family')}>Avisar a mi familiar</F.Button>
      {v === 'nopin'
        ? <F.Note tone="warn">Primero hay que elegir un PIN en Ayuda. El código de recuperación no sirve aquí.</F.Note>
        : <F.Field code label="PIN o código del familiar" value={code} onChange={setCode} error={err} help="El PIN, o el código de 6 dígitos del teléfono del familiar." />}
    </F.Screen>
  );
}

function PairScreen({ v, setV, back, say }) {
  const [num, setNum] = React.useState('');
  const [c, setC] = React.useState('');
  const step = (n) => <F.Help>Paso {n} de 3</F.Help>;
  if (v === 'consent') return (
    <F.Screen onBack={back} footer={<F.Button onClick={() => setV('number')}>Estoy de acuerdo</F.Button>}>
      {step(1)}<F.ScreenHeader>Avisos con tu familiar</F.ScreenHeader>
      <F.Body>Tu familiar podrá crear códigos de aprobación para este teléfono.</F.Body>
      <F.Note tone="warn">Nonno no envía mensajes solo. Tú pulsas Enviar en WhatsApp o en Mensajes. Nada se sube a un servidor.</F.Note>
    </F.Screen>);
  if (v === 'number') return (
    <F.Screen onBack={() => setV('consent')} footer={<F.Button onClick={() => setV('show')}>Continuar</F.Button>}>
      {step(2)}<F.ScreenHeader>Número de tu familiar</F.ScreenHeader>
      <F.Field label="Con el código de país" inputMode="tel" value={num} onChange={setNum} placeholder="+56 9 5555 0123" help="Un número de 10 dígitos se guarda como de Estados Unidos." />
    </F.Screen>);
  if (v === 'show') return (
    <F.Screen onBack={back} footer={<F.Button onClick={back}>Ya tiene el código</F.Button>}>
      {step(3)}<F.ScreenHeader>Muéstrale esto a tu familiar</F.ScreenHeader>
      <F.QrBlock secret="K7QM2XWD" />
      <F.Help>Lo escribe en Nonno en su teléfono. También puede mirar el cuadrado.</F.Help>
    </F.Screen>);
  if (v === 'enter') return (
    <F.Screen onBack={back} footer={<F.Button onClick={() => say('Teléfono emparejado como familiar.')}>Emparejar este teléfono</F.Button>}>
      <F.ScreenHeader>Escribe el código de emparejamiento</F.ScreenHeader>
      <F.Field code value={c} onChange={setC} label="Código del otro teléfono" error={c.length === 8 && c.toUpperCase() !== 'K7QM2XWD' ? 'Ese código no coincide. Revisa cada letra.' : null} />
    </F.Screen>);
  if (v === 'approval') return (
    <F.Screen onBack={back}>
      <F.ScreenHeader>Código de aprobación</F.ScreenHeader>
      <F.Body>Léelo en voz alta, o escríbelo en el otro teléfono.</F.Body>
      <F.Code value="582913" groupSize={3} />
      <F.Help tone="default">Sirve 9 minutos más. Nonno no lo envía.</F.Help>
      <F.Button variant="secondary" onClick={() => say('Nuevo código. El anterior también vale.')}>Crear otro código</F.Button>
    </F.Screen>);
  if (v === 'check') {
    const done = c.length === 6;
    return (
      <F.Screen onBack={back}>
        <F.ScreenHeader>Comprobar un código</F.ScreenHeader>
        <F.Field code label="Código de 6 dígitos del familiar" value={c} onChange={setC} />
        {done && (c === '582913' ? <F.Note tone="info" title="Ese código es válido.">Lo creó el teléfono de tu familiar.</F.Note> : <F.Note tone="danger" title="Ese código no es válido.">Pídele que cree otro.</F.Note>)}
      </F.Screen>);
  }
  return (
    <F.Screen onBack={back} footer={<F.Button variant="danger" onClick={() => say('Se quitó el emparejamiento.')}>Desemparejar</F.Button>}>
      <F.ScreenHeader>¿Quitar el emparejamiento?</F.ScreenHeader>
      <F.Body>Los códigos de aprobación de este emparejamiento dejarán de servir.</F.Body>
      <F.Note tone="warn">Familia y Necesito ayuda ya no tendrán a quién escribir hasta emparejar de nuevo.</F.Note>
    </F.Screen>);
}

function SilenceScreen({ v, setV, back, say }) {
  const [d, setD] = React.useState('30');
  const [act, setAct] = React.useState('silence');
  const [note, setNote] = React.useState('');
  const until = { '7': 'el 11 de diciembre', '30': 'el 3 de enero', '90': 'el 4 de marzo', 'x': 'que lo quites' }[d];
  const big = (n) => <div style={{ font: '700 var(--nn-title-size)/var(--nn-title-line) var(--nn-font)', fontVariantNumeric: 'tabular-nums', padding: '8px 0' }}>{n}</div>;
  const reject = act === 'reject';
  const summary = reject
    ? (d === 'x' ? 'Este número se rechaza hasta que lo quites de la lista. No sonará ni quedará en perdidas.' : `Este número se rechaza hasta ${until}. No sonará ni quedará en perdidas.`)
    : `Este número sonará en silencio hasta ${until}. Queda en las perdidas.`;
  if (v === 'confirm' || v === 'contact') return (
    <F.Screen onBack={() => setV('list')} footer={<F.Button onClick={() => { say(reject ? 'Número rechazado.' : 'Número silenciado.'); setV('list'); }}>Guardar</F.Button>}>
      <F.ScreenHeader>¿Silenciar o rechazar este número?</F.ScreenHeader>
      {big(v === 'contact' ? '+56 2 2345 6789' : '+56 9 4444 1200')}
      {v === 'contact' && <F.Note tone="warn">Está en tu agenda como Marta (farmacia).</F.Note>}
      <F.Choice value={act} onChange={setAct} options={[{ value: 'silence', label: 'Silenciar' }, { value: 'reject', label: 'Rechazar' }]} />
      {reject && <F.Note tone="warn">No sonará y no quedará en perdidas, así que la persona no podrá devolver la llamada. Si es un error, quítalo de esta lista.</F.Note>}
      <F.Choice value={d} onChange={setD} options={[{ value: '7', label: '7 días' }, { value: '30', label: '30 días' }, { value: '90', label: '90 días' }, { value: 'x', label: 'Para siempre' }]} />
      <F.Field label="Nota (opcional): por qué, o quién es" value={note} onChange={setNote} placeholder="Llama todos los días diciendo que es del banco" />
      <F.Body strong>{summary}</F.Body>
      <F.Help>Los números de emergencia, tu familiar emparejado y los que siempre suenan siguen sonando.</F.Help>
    </F.Screen>);
  if (v === 'emergency') return <F.Screen onBack={() => setV('list')}><F.ScreenHeader>¿Silenciar o rechazar este número?</F.ScreenHeader>{big('131')}<F.Body>Es un número de emergencia. Siempre suena.</F.Body></F.Screen>;
  if (v === 'helper') return <F.Screen onBack={() => setV('list')}><F.ScreenHeader>¿Silenciar o rechazar este número?</F.ScreenHeader>{big('+56 9 5555 0123')}<F.Body>Es tu familiar emparejado. Siempre suena.</F.Body></F.Screen>;
  if (v === 'nocontacts') return <F.Screen onBack={() => setV('list')} footer={<F.Button onClick={() => say('Pide el permiso de contactos.')}>Permitir contactos</F.Button>}><F.ScreenHeader>Antes, los contactos</F.ScreenHeader><F.Body>Nonno necesita ver los contactos primero, para decirte si este número es alguien que guardaste.</F.Body></F.Screen>;
  return (
    <F.Screen onBack={back} gap={12}>
      <F.ScreenHeader>Números para silenciar o rechazar</F.ScreenHeader>
      <F.Help>Una silenciada suena sin sonido y queda en perdidas. Una rechazada no suena y no queda en perdidas.</F.Help>
      <F.ListRow title="+56 9 4444 1200" status={<F.Chip state="neutral">Rechazado</F.Chip>} detail="Llama todos los días diciendo que es del banco · desde el 2 de dic. · para siempre · detenidas: 3 · última: 23 de dic." actions={[{ label: 'Volver a aceptar' }]} />
      <F.ListRow title="+56 2 2987 0000" status={<F.Chip state="neutral">Silenciado</F.Chip>} detail="Desde el 28 de nov. · hasta el 28 de dic. · detenidas: 1" actions={[{ label: 'Volver a aceptar' }]} />
      <F.Button variant="secondary" onClick={() => setV('confirm')}>Agregar un número</F.Button>
      <F.ScreenHeader>Siempre suenan</F.ScreenHeader>
      <F.ListRow title="+56 2 2600 1000" detail="Clínica" actions={[{ label: 'Quitar' }]} />
      <F.ScreenHeader>Llamadas silenciadas y rechazadas</F.ScreenHeader>
      <F.Help>Solo el número, el día, el nivel y qué se hizo. Nada sale del teléfono.</F.Help>
      <F.ListRow title="+56 9 4444 1200" detail="23 de diciembre" status={<><F.Chip state="neutral">Rechazada</F.Chip><F.Chip state="neutral">Riesgo</F.Chip></>} />
      <F.ListRow title="+56 2 2987 0000" detail="1 de diciembre" status={<F.Chip state="neutral">Alerta</F.Chip>} divider={false} />
    </F.Screen>);
}

window.NONNO_SCREENS = Object.assign(window.NONNO_SCREENS || {}, {
  'S-PIN': PinScreen, 'S-HELP': HelpScreen, 'S-OPTIONS': OptionsScreen, 'S-TILES': TilesScreen, 'S-ALLOWED': AllowedScreen, 'S-NEWAPP': NewAppScreen, 'S-PAIR': PairScreen, 'S-SILENCE': SilenceScreen,
});
