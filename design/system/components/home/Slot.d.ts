/** C-SLOT — visible only while dragging. */
export interface SlotProps {
  /** Match the icon cell height of the row. */
  height?: number;
  /** The finger is over it. */
  active?: boolean;
  label?: string;
}
export declare function Slot(props: SlotProps): JSX.Element;
