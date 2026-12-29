/**
 * C-BADGE — a count on a home button (C-ICON, C-TILE). Danger fill, cream number, 30 high, ringed in the background.
 * Only what Nonno knows by itself: calls it missed as the phone app (on Teléfono), things waiting for the helper (on
 * Ayuda). Hidden at zero. The button's spoken name carries the same thing in words.
 * @startingPoint section="Inicio" subtitle="Insignia con un número sobre un botón" viewport="400x200"
 */
export interface BadgeProps {
  /** Hidden at 0; above 9 shows «9+». */
  count: number;
  style?: React.CSSProperties;
}
export declare function Badge(props: BadgeProps): JSX.Element | null;
