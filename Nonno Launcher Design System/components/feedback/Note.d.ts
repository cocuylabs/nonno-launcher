/**
 * C-NOTE-INFO (tone="info") and C-NOTE-WARN (tone="warn"). Color is never the only signal: warn has the «!» mark and the words say it.
 * @startingPoint section="Avisos" subtitle="Aviso con marca «!» y nota de ayuda" viewport="700x420"
 */
export interface NoteProps {
  tone?: 'info' | 'warn' | 'danger';
  /** Proposal: one bold sentence first — the lesson. The S-EDU pattern for every aviso. */
  title?: React.ReactNode;
  children?: React.ReactNode;
  /** Rendered as «Por ejemplo, …». Info notes only. */
  example?: React.ReactNode;
  /** The limit of what Nonno does, last and semibold. */
  limit?: React.ReactNode;
  /** 'large' = body size (22) for person-facing avisos like S-EDU. */
  size?: 'regular' | 'large';
}
export declare function Note(props: NoteProps): JSX.Element;
