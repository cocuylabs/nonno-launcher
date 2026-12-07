/**
 * SH-OVERLAY. Merges C-PAGEMENU and C-DIALOG into one piece: scrim + raised panel + always a close button.
 * Parent must be position:relative (the phone screen).
 */
export interface SheetProps {
  /** sheet = bottom (page menu); dialog = centered (app missing). */
  kind?: 'sheet' | 'dialog';
  title?: React.ReactNode;
  children?: React.ReactNode;
  /** Extra buttons above the close button (e.g. Agregar una pantalla). */
  actions?: React.ReactNode;
  closeLabel?: string;
  onClose?: () => void;
  /** Page menu: tapping outside closes. Dialog: only the button. */
  closeOnScrim?: boolean;
}
export declare function Sheet(props: SheetProps): JSX.Element;
