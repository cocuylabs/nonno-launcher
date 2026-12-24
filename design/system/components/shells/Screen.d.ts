/**
 * Screen shell. SH-SCREEN (no footer), SH-FORM (footer: the main action stays fixed even with the keyboard or 200 % text), SH-LIST (the list scrolls, not a stray button).
 * @startingPoint section="Pantallas" subtitle="Cascarón con Volver fijo y acción fija abajo" viewport="360x780"
 */
export interface ScreenProps {
  /** Omit only on the home. Every other screen has a visible exit. */
  onBack?: () => void;
  backLabel?: string;
  /** SH-FORM: primary action pinned at the bottom. */
  footer?: React.ReactNode;
  children?: React.ReactNode;
  gap?: number;
  /** bg = cream or night (person screens). page = the settings page: cream container behind cream cards (night in dark). */
  ground?: 'bg' | 'page';
}
export declare function Screen(props: ScreenProps): JSX.Element;
