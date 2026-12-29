/**
 * C-TILE — basic home button in Tonal profundo. Three weights:
 * half (two per row, min 132, radius 28: the everyday apps as a color block with a 48 medallion and the name, centered),
 * wide (full row: an in-progress state such as the open delivery, drawn like the home band),
 * row (72 high, radius 20, neutral border, no fill: quiet things like Espacio del teléfono; the mark goes in the main color with a chevron).
 * primary = the tone of the family's main color; action (Teléfono) and danger (Necesito ayuda) stay solid with a cream medallion.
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
  /** C-BADGE count on the mark; hidden at 0. */
  badge?: number;
  /** The same in words, added to the spoken name: «2 llamadas perdidas». */
  badgeLabel?: string;
  onClick?: () => void;
}
export declare function Tile(props: TileProps): JSX.Element;
