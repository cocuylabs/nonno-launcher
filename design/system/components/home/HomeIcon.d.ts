/** C-ICON — classic home icon. Short tap opens; a long press lifts it and does not open. */
export interface HomeIconProps {
  label: string;
  glyph?: import('../core/Glyph').GlyphName;
  letter?: string;
  src?: string;
  tone?: 'primary' | 'action' | 'danger' | 'warning' | 'quiet';
  /** 48–64. */
  size?: number;
  /** Name on a cream label so it reads over C-BACKDROP. */
  onPhoto?: boolean;
  /** Being dragged (follows the finger). */
  lifted?: boolean;
  /** The empty origin left behind while dragging. */
  ghost?: boolean;
  /** C-BADGE count on the mark; hidden at 0. */
  badge?: number;
  /** The same in words, added to the spoken name: «2 llamadas perdidas». */
  badgeLabel?: string;
  /** Plan 025, «Aspecto limpio»: mark 52, name 18. */
  clean?: boolean;
  onClick?: () => void;
  onPointerDown?: (e: React.PointerEvent) => void;
}
export declare function HomeIcon(props: HomeIconProps): JSX.Element;
