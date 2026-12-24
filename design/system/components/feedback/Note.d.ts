/**
 * C-NOTE-INFO (tone="info", on the soft tone of the main color), C-NOTE-WARN (tone="warn", amber tint with a neutral border) and the home band (band). Color is never the only signal: warn has the «!» mark and the words say it.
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
  /** The home band: one at a time above the grid (below the clock in Classic), amber tint, neutral border, «!» mark. INTEGRATION.md §1. */
  band?: boolean;
  /** One button in the main color that fixes the problem («Activar el sonido»). A problem the person cannot fix says whom to call instead. */
  action?: React.ReactNode;
  onAction?: () => void;
}
export declare function Note(props: NoteProps): JSX.Element;
