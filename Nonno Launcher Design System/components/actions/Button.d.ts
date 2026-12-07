import type { GlyphName } from '../core/Glyph';
/**
 * C-BUTTON-PRIMARY (primary), C-BUTTON-SECONDARY (secondary), C-BUTTON-DANGER (danger).
 * One primary per screen for the older person. Label always on one line.
 * @startingPoint section="Acciones" subtitle="Botón ancho de Nonno: principal, secundario, peligro" viewport="700x420"
 */
export interface ButtonProps {
  variant?: 'primary' | 'secondary' | 'danger' | 'action';
  children: React.ReactNode;
  onClick?: () => void;
  disabled?: boolean;
  glyph?: GlyphName;
  /** One short 20 line under the label (e.g. "Termina a las 14:30"). Proposal. */
  sublabel?: React.ReactNode;
  width?: 'full' | 'auto';
  type?: 'button' | 'submit';
}
export declare function Button(props: ButtonProps): JSX.Element;
