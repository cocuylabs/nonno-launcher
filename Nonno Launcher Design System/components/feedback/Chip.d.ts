/** C-CHIP — status pill. Never only green or red. */
export interface ChipProps {
  /** on = «En orden», missing = «Falta», unavailable = «No disponible». waiting/neutral are proposals for app rows. */
  state?: 'on' | 'missing' | 'unavailable' | 'waiting' | 'neutral';
  /** Override the default word. */
  children?: React.ReactNode;
}
export declare function Chip(props: ChipProps): JSX.Element;
