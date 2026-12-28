/** C-HEADER, the Dynamic Header: one fixed height at the top of both homes, the clock or one notice. */
export interface DynamicHeaderNotice {
  /** One line or two: the notice and why, together («Tu teléfono está en silencio: no vas a escuchar las llamadas.»). */
  title: string;
  /** The button that fixes it. */
  action?: string;
  onAction?: () => void;
}
export interface DynamicHeaderProps {
  time?: string;
  weekday?: string;
  date?: string;
  /** large on the Basic home, medium on the Classic one (as C-CLOCK). */
  size?: 'large' | 'medium';
  onPhoto?: boolean;
  /** The one notice of highest priority (BannerSlot order). None shows the clock. */
  notice?: DynamicHeaderNotice;
  /** Where the time goes while a notice is shown. */
  timeAt?: 'top' | 'side';
  /** The tallest notice this home can show, laid out hidden so the height never changes. */
  reserve?: DynamicHeaderNotice;
}
export declare function DynamicHeader(props: DynamicHeaderProps): JSX.Element;
