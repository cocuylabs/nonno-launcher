/** C-BACK — the visible exit. Sits fixed at the top of every SH-SCREEN / SH-FORM / SH-LIST. */
export interface BackButtonProps {
  onClick?: () => void;
  /** Always «Volver» unless the screen is a flow that cancels (then «Cancelar»). */
  label?: string;
}
export declare function BackButton(props: BackButtonProps): JSX.Element;
