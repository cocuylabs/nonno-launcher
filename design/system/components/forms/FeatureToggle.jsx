import React from 'react';
import { SwitchRow } from './SwitchRow.jsx';
import { Choice } from './Choice.jsx';
import { Note } from '../feedback/Note.jsx';
const T = (r) => ({ fontFamily: 'var(--nn-font)', fontSize: `var(--nn-${r}-size)`, lineHeight: `var(--nn-${r}-line)`, fontWeight: `var(--nn-${r}-weight)` });
/**
 * C-FEATURE (plan 018). One catalog feature in its settings page: the switch or the choices, the note, and «Así se ve»,
 * a live sample built from the feature's real pieces. For a switch, «Encendido» and «Apagado» under the sample compare
 * both without changing anything. TalkBack reads the sample as one element: the example in words.
 */
export function FeatureToggle({ title, note, example, kind = 'switch', checked = false, onChange, options = [], value, columns = 1, preview }) {
  const [shownOn, setShownOn] = React.useState(true);
  const frame = (
    <>
      <span style={{ ...T('help'), fontWeight: 700, color: 'var(--nn-fg)' }}>Así se ve</span>
      <div role="img" aria-label={'Así se ve. ' + (example || note || '')} style={{ border: '2px solid var(--nn-outline)', borderRadius: 'var(--nn-radius-card)', background: 'var(--nn-bg)', padding: 16 }}>
        {preview && preview(kind === 'switch' ? shownOn : value)}
      </div>
    </>
  );
  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
      {kind === 'switch' ? <SwitchRow title={title} checked={checked} onChange={onChange} /> : title && <span style={{ ...T('label'), color: 'var(--nn-fg)' }}>{title}</span>}
      {note && <Note>{note}</Note>}
      {kind === 'choice' && <Choice options={options} value={value} onChange={onChange} columns={columns} />}
      {frame}
      {kind === 'switch' && <Choice options={[{ value: 'on', label: 'Encendido' }, { value: 'off', label: 'Apagado' }]} value={shownOn ? 'on' : 'off'} onChange={(v) => setShownOn(v === 'on')} />}
    </div>
  );
}
