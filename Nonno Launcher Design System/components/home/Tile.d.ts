/**
 * C-TILE — basic home button. Proposal: three weights instead of one —
 * half (two per row, the everyday apps), wide (full row: an urgent or in-progress state),
 * row (72 high, outlined: less urgent things like Espacio del teléfono).
 * @startingPoint section="Inicio" subtitle="Botón del inicio básico en sus tres pesos" viewport="700x460"
 */
export interface TileProps {
  label: string;
  tone?: 'primary' | 'action' | 'danger' | 'warning' | 'quiet';
  size?: 'half' | 'wide' | 'row';
  glyph?: import('../core/Glyph').GlyphName;
  /** First-letter fallback; defaults to label. */
  letter?: string;
  /** Real app icon. */
  src?: string;
  /** One 20 line under the name: "Hasta las 14:30". */
  status?: React.ReactNode;
  onClick?: () => void;
}
export declare function Tile(props: TileProps): JSX.Element;
