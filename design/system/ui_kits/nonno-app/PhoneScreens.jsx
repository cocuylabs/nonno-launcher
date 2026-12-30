const NNc = window.NonnoLauncherDesignSystem_71753f;
const { Glyph, Note, Help } = NNc;

// Plan 003 redesign (JC, 2026-12-28, after the Xiaomi test): one column that fills the screen, the person in the
// middle, the actions fixed at the bottom. Contestar and Colgar are deep solid green and red with cream words in both
// themes (the night pastels read as disabled), with a thin edge so they hold on the dark background.
const T = (r) => ({ fontFamily: 'var(--nn-font)', fontSize: `var(--nn-${r}-size)`, lineHeight: `var(--nn-${r}-line)`, fontWeight: `var(--nn-${r}-weight)` });
const EDGE = '2px solid color-mix(in srgb, var(--nn-fg) 35%, transparent)';

// While it rings, Contestar and Colgar answer only to a half-second hold, with a cream bar that fills inside the
// button (CallPieces.HoldCallButton). Replaces the old swipe: a quick tap in a pocket or a bag does nothing.
const HOLD_MS = 600;
function CallButton({ kind, children, onClick, hold = false, mark = true }) {
  const answer = kind === 'answer';
  const [fill, setFill] = React.useState(0);
  const timer = React.useRef(null);
  const start = () => {
    if (!hold) return;
    const t0 = performance.now();
    const step = () => {
      const f = Math.min(1, (performance.now() - t0) / HOLD_MS);
      setFill(f);
      if (f >= 1) { setFill(0); onClick && onClick(); return; }
      timer.current = requestAnimationFrame(step);
    };
    timer.current = requestAnimationFrame(step);
  };
  const stop = () => { cancelAnimationFrame(timer.current); setFill(0); };
  return (
    <button type="button" onClick={hold ? undefined : onClick} onPointerDown={start} onPointerUp={stop} onPointerLeave={stop} onPointerCancel={stop}
      style={{ ...T('button'), position: 'relative', overflow: 'hidden', fontSize: 'calc(28px*var(--nn-text-scale))', lineHeight: 1.15, width: '100%', minHeight: 96, borderRadius: 'var(--nn-radius-card)', border: EDGE, background: answer ? 'var(--nn-action)' : 'var(--nn-danger)', color: 'var(--nn-cream)', display: 'flex', alignItems: 'center', justifyContent: 'center', gap: 14, cursor: 'pointer', padding: '12px 16px', touchAction: 'none' }}>
      {hold && <span aria-hidden="true" style={{ position: 'absolute', inset: 0, width: (fill * 100) + '%', background: 'color-mix(in srgb, var(--nn-cream) 35%, transparent)' }} />}
      <span style={{ position: 'relative', display: 'inline-flex', alignItems: 'center', gap: 14 }}>{mark && <Glyph name={answer ? 'phone' : 'call-end'} size={36} />}{children}</span>
    </button>
  );
}

function Control({ glyph, label, state, on, alert = false, onClick }) {
  // One row per control, the same in all three: the mark, what it is, and under it how it is now, said in the positive
  // («Mi voz · Se escucha»), so no one has to undo a double negative in the middle of a call.
  return (
    <button type="button" onClick={onClick} aria-pressed={on}
      style={{ width: '100%', minHeight: 'var(--nn-touch)', borderRadius: 'var(--nn-radius-card)', border: on ? '2px solid transparent' : '2px solid var(--nn-tone-edge)', background: on ? 'var(--nn-fill-primary)' : 'transparent', color: on ? 'var(--nn-on-primary)' : 'var(--nn-on-tone-soft)', display: 'flex', alignItems: 'center', gap: 14, cursor: 'pointer', padding: '10px 16px', textAlign: 'left' }}>
      <Glyph name={glyph} size={30} />
      {/* Always two lines, the same in every row: what it is, then how it is now. Rows never change shape with
          the length of a word or the size of the text. */}
      <span style={{ flex: 1, minWidth: 0, display: 'flex', flexDirection: 'column', gap: 2 }}>
        <span style={{ ...T('button'), hyphens: 'none' }}>{label}</span>
        <span style={{ ...T('help'), fontWeight: 600, color: alert && !on ? 'var(--nn-text-danger)' : 'inherit' }}>{state}</span>
      </span>
    </button>
  );
}

// Fit by priority (JC, 2026-12-29): when the middle does not fit, the call screen drops the least useful piece first,
// the initial's circle (a «?» for an unknown number), then the line under the number, then a warning's explanation (its
// title still says it). The number, the warning's title, the hold hint and the buttons never go; only if those still do
// not fit does the middle scroll, because a senior may never find what is below (JC).
function Person({ name, detail, initial, drop = 0 }) {
  return (
    <div style={{ display: 'flex', flexDirection: 'column', alignItems: 'center', gap: 10, textAlign: 'center' }}>
      {drop < 1 && <div aria-hidden="true" style={{ width: 'calc(112px*var(--nn-scale-label))', height: 'calc(112px*var(--nn-scale-label))', borderRadius: '50%', background: 'var(--nn-tone-soft)', color: 'var(--nn-on-tone-soft)', display: 'flex', alignItems: 'center', justifyContent: 'center', font: '700 calc(52px*var(--nn-scale-label))/1 var(--nn-font)' }}>{initial}</div>}
      <span style={{ ...T('title'), fontSize: 'calc(36px*var(--nn-scale-title))', lineHeight: 1.15, color: 'var(--nn-fg)', overflowWrap: 'anywhere' }}>{name}</span>
      {detail && drop < 2 && <span style={{ ...T('body'), color: 'var(--nn-fg-secondary)', fontVariantNumeric: 'tabular-nums' }}>{detail}</span>}
    </div>
  );
}

const MAX_DROP = 3;
function CallFrame({ status, children, bottom }) {
  const middle = React.useRef(null);
  const [drop, setDrop] = React.useState(0);
  // Measure, drop one piece, measure again. A new size starts over from everything.
  React.useLayoutEffect(() => {
    const el = middle.current;
    if (el && drop < MAX_DROP && el.scrollHeight > el.clientHeight + 1) setDrop(drop + 1);
  });
  React.useEffect(() => {
    const el = middle.current;
    if (!el || typeof ResizeObserver === 'undefined') return undefined;
    let last = el.clientHeight;
    const ro = new ResizeObserver(() => { if (el.clientHeight !== last) { last = el.clientHeight; setDrop(0); } });
    ro.observe(el);
    return () => ro.disconnect();
  }, []);
  return (
    <div style={{ position: 'absolute', inset: 0, background: 'var(--nn-bg)', display: 'flex', flexDirection: 'column', padding: '24px 20px 16px', gap: 16 }}>
      <span style={{ ...T('label'), textAlign: 'center', color: 'var(--nn-accent)' }}>{status}</span>
      {/* Centered while it fits; with large text it scrolls from the top instead of cutting it off. */}
      <div ref={middle} style={{ flex: 1, minHeight: 0, overflowY: 'auto', display: 'flex', flexDirection: 'column' }}>
        <div style={{ marginBlock: 'auto', display: 'flex', flexDirection: 'column', gap: 20 }}>{typeof children === 'function' ? children(drop) : children}</div>
      </div>
      <div style={{ display: 'flex', flexDirection: 'column', gap: 24 }}>{bottom}</div>
    </div>
  );
}

const KEYS = ['1', '2', '3', '4', '5', '6', '7', '8', '9', '*', '0', '#'];
function Keys({ onKey, big = false }) {
  return (
    <div style={{ display: 'grid', gridTemplateColumns: 'repeat(3, 1fr)', gap: 10 }}>
      {KEYS.map((k) => (
        <button key={k} type="button" onClick={() => onKey(k)}
          style={{ minHeight: big ? 72 : 64, borderRadius: 'var(--nn-radius-field)', border: '2px solid var(--nn-tone-edge)', background: 'var(--nn-raised)', color: 'var(--nn-fg)', font: `700 calc(${big ? 34 : 30}px*var(--nn-text-scale))/1 var(--nn-font)`, cursor: 'pointer' }}>{k}</button>
      ))}
    </div>
  );
}

function CallScreen({ v, setV, say, home }) {
  const [speaker, setSpeaker] = React.useState(false);
  const [muted, setMuted] = React.useState(false);
  const [keypad, setKeypad] = React.useState(v === 'keypad');
  React.useEffect(() => { setKeypad(v === 'keypad'); }, [v]);
  const hangUp = <CallButton kind="hangup" onClick={() => setV('ended')}>Colgar</CallButton>;
  const controls = (
    <div style={{ display: 'flex', flexDirection: 'column', gap: 10 }}>
      <Control glyph="speaker" label="Altavoz" state={speaker ? 'Encendido' : 'Apagado'} on={speaker} onClick={() => setSpeaker((x) => !x)} />
      <Control glyph={muted ? 'mic-off' : 'mic'} label="Mi voz" state={muted ? 'No se oye' : 'Se oye'} on={false} alert={muted} onClick={() => setMuted((x) => !x)} />
      <Control glyph="dialpad" label="Teclado" state={keypad ? 'Ocultar' : 'Mostrar'} on={keypad} onClick={() => setKeypad((x) => !x)} />
    </div>
  );
  if (v === 'ringing' || v === 'risk' || v === 'hidden' || v === 'reported') {
    const who = { ringing: ['Mamá', '+56 9 5555 0123', 'M'], risk: ['+44 20 7946 0958', 'Un número que no tienes guardado', '?'], hidden: ['Número oculto', null, '?'], reported: ['+1 202 555 0147', 'Un número que no tienes guardado', '?'] }[v];
    return (
      <CallFrame key={v} status="Te están llamando"
        bottom={<><Help align="center">Mantén apretado medio segundo.</Help>
          <CallButton kind="answer" hold onClick={() => setV('active')}>Contestar</CallButton>
          <CallButton kind="hangup" hold onClick={() => setV('ended')}>Colgar</CallButton></>}>
        {(drop) => <>
        <Person name={who[0]} detail={who[1]} initial={who[2]} drop={drop} />
        {v === 'risk' && <Note tone="warn" title="Esta llamada tiene señales de estafa">{drop < 3 && 'Nunca des claves ni códigos.'}</Note>}
        {/* Only on a US phone with «Números reportados en EE. UU.» on: the FTC list says who reported, never that it is a scam. */}
        {v === 'reported' && <Note tone="warn" title="Otras personas reportaron este número">{drop < 3 && 'Lo reportaron a la FTC por llamadas no deseadas. Nunca des claves ni códigos.'}</Note>}
        {v === 'hidden' && <Note tone="warn">Si pide dinero o claves, cuelga.</Note>}
        </>}
      </CallFrame>
    );
  }
  if (v === 'dialing' || v === 'active' || v === 'keypad') {
    const status = v === 'dialing' ? 'Llamando…' : 'En llamada · 3:05';
    return (
      // Only Colgar is fixed at the bottom; the controls scroll with the person at large text, so Colgar never leaves.
      <CallFrame key={v} status={status} bottom={hangUp}>
        {keypad
          ? <><span style={{ ...T('title'), textAlign: 'center', color: 'var(--nn-fg)' }}>Mamá</span><Keys onKey={(k) => say('Tono ' + k + '.')} /></>
          : <Person name="Mamá" detail="+56 9 5555 0123" initial="M" />}
        {controls}
      </CallFrame>
    );
  }
  if (v === 'failed') {
    return (
      <CallFrame key={v} status="La llamada no salió"
        bottom={<><CallButton kind="answer" onClick={() => setV('dialing')}>Volver a llamar</CallButton>
          <button type="button" onClick={home} style={{ ...T('button'), minHeight: 'var(--nn-touch)', borderRadius: 'var(--nn-radius-card)', border: '2px solid var(--nn-tone-edge)', background: 'transparent', color: 'var(--nn-on-tone-soft)', cursor: 'pointer' }}>Volver al inicio</button></>}>
        <Person name="Mamá" detail="+56 9 5555 0123" initial="M" />
        <Note tone="info">Puede ser la señal o el saldo del teléfono. Prueba otra vez en un momento.</Note>
      </CallFrame>
    );
  }
  if (v === 'ask') {
    // Plan 008: after more than a minute with an unknown number, the screen asks before it closes.
    return (
      <CallFrame key={v} status="La llamada terminó"
        bottom={<><CallButton kind="hangup" mark={false} onClick={() => setV('ask-yes')}>Sí</CallButton>
          <button type="button" onClick={home} style={{ ...T('button'), minHeight: 96, borderRadius: 'var(--nn-radius-card)', border: EDGE, background: 'transparent', color: 'var(--nn-fg)', cursor: 'pointer' }}>No</button></>}>
        {() => <>
          <Person name="+1 202 555 0147" detail="Duró 4:12" initial="?" drop={1} />
          <span style={{ ...T('title'), fontSize: 'calc(28px*var(--nn-scale-title))', lineHeight: 1.2, color: 'var(--nn-fg)', textAlign: 'center' }}>¿Te pidieron claves, códigos, dinero o tarjetas de regalo?</span>
        </>}
      </CallFrame>
    );
  }
  if (v === 'ask-yes') {
    return (
      <CallFrame key={v} status="Llama a tu familiar"
        bottom={<><CallButton kind="answer" onClick={() => say('Llama a tu familiar.')}>Llamar a mi familiar</CallButton>
          <button type="button" onClick={() => say('Abre un mensaje para el familiar.')} style={{ ...T('button'), minHeight: 'var(--nn-touch)', borderRadius: 'var(--nn-radius-card)', border: '2px solid var(--nn-tone-edge)', background: 'transparent', color: 'var(--nn-on-tone-soft)', cursor: 'pointer' }}>Escribir a mi familiar</button></>}>
        {() => <Note tone="warn" title="No es tu culpa. Avisa ahora.">Si diste una clave o un código, tu banco puede bloquearlo. Tu familiar te ayuda a llamarlo.</Note>}
      </CallFrame>
    );
  }
  return (
    <CallFrame key={v} status="La llamada terminó" bottom={<Help align="center">Se cierra sola en un momento.</Help>}>
      <Person name="Mamá" detail="Duró 3:05" initial="M" />
    </CallFrame>
  );
}

function DialerScreen({ v, back, say }) {
  const [typed, setTyped] = React.useState(v === 'typed' ? '+56 9 5555 0123' : '');
  const only = v === 'only';
  return (
    <div style={{ position: 'absolute', inset: 0, background: 'var(--nn-bg)', display: 'flex', flexDirection: 'column', padding: '16px 20px', gap: 14 }}>
      <NNc.BackButton onClick={back} />
      <span style={{ ...T('title'), color: 'var(--nn-fg)' }}>Teléfono</span>
      {only
        ? <Note tone="info">Tu familiar dejó solo los favoritos y las emergencias.</Note>
        : <>
          <div style={{ minHeight: 64, borderRadius: 'var(--nn-radius-field)', background: 'var(--nn-raised)', display: 'flex', alignItems: 'center', justifyContent: 'center', padding: '8px 12px', font: '700 calc(34px*var(--nn-text-scale))/1.1 var(--nn-font)', color: typed ? 'var(--nn-fg)' : 'var(--nn-fg-secondary)', fontVariantNumeric: 'tabular-nums', textAlign: 'center' }}>{typed || 'Marca el número'}</div>
          <Keys big onKey={(k) => setTyped((t) => t + k)} />
          <div style={{ display: 'flex', gap: 10 }}>
            <button type="button" onClick={() => setTyped((t) => t.slice(0, -1))} style={{ ...T('button'), flex: 1, minHeight: 'var(--nn-touch)', borderRadius: 'var(--nn-radius-card)', border: '2px solid var(--nn-tone-edge)', background: 'transparent', color: 'var(--nn-on-tone-soft)', cursor: 'pointer' }}>Borrar</button>
            <div style={{ flex: 2 }}><CallButton kind="answer" onClick={() => say('Llama a ' + (typed || 'nadie') + '.')}>Llamar</CallButton></div>
          </div>
        </>}
      <NNc.Button variant="secondary" glyph="family" onClick={() => say('Llama a tu familiar.')}>Llamar a mi familiar</NNc.Button>
    </div>
  );
}

window.NONNO_SCREENS = Object.assign(window.NONNO_SCREENS || {}, { 'S-CALL': CallScreen, 'S-DIALER': DialerScreen });
